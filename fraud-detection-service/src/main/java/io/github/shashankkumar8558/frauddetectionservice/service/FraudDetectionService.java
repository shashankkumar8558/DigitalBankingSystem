package io.github.shashankkumar8558.frauddetectionservice.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import io.github.shashankkumar8558.frauddetectionservice.client.AccountServiceClient;
import io.github.shashankkumar8558.frauddetectionservice.model.FraudCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudDetectionService {

  private final AccountServiceClient accountServiceClient;
  private final KafkaTemplate<String, Object> kafkaTemplate;
  private static final String VERIFICATION_REQUIRED_TOPIC = "verification.required";
  private static final String FRAUD_CHECK_CLEAN_RESULT_TOPIC = "fraud.check.clean";
  private final RedisTemplate<String, String> redisTemplate;

  @Value("${fraud.max-transaction-perMinute}")
  private int maxTransactionPerMinute;

  @Value("${fraud.suspicious-amount-multiplier}")
  private double suspiciousAmountMultiplier;

  @Value("${fraud.max-amount-percentage}")
  private double maxAmountPercentage;

  public void checkTransaction(Map<String, Object> initiatedTransaction) {

    Map<String, Object> kafkaEvent = new HashMap<>();

    String transactionId = (String) initiatedTransaction.get("id");
    String senderAccountNumber = (String) initiatedTransaction.get("senderAccountNumber");
    // String receiverAccountNumber = (String)
    // initiatedTransaction.get("receiverAccountNumber");
    BigDecimal amount = new BigDecimal(initiatedTransaction.get("amount").toString());
    // String description = (String) initiatedTransaction.get("description");

    // Fetch real balance from Account-service

    BigDecimal senderAccountBalance = accountServiceClient.getBalance(senderAccountNumber);

    // Fraud transaction DETECTION....
    FraudCheckResult check = performFraudCheck(senderAccountNumber, senderAccountBalance, amount);

    // receiving the (result and reason) from performFraudCheck and storing it into
    // check type variable and i'll access it by check.result and check.reason
    if (check.isFraud()) {
      log.info("Suspicious transaction detected ! {}" + "reason : {} Requesting OTP verification", transactionId,
          check.getReason());
      // Now i'll have to publish the kafkaEvent

      // 1) creating the kafkaEvent to publish ...

      kafkaEvent.put("transactionId", transactionId);
      kafkaEvent.put("senderAccountNumber", senderAccountNumber);
      kafkaEvent.put("amount", amount);
      kafkaEvent.put("reason", check.getReason());

      kafkaTemplate.send(VERIFICATION_REQUIRED_TOPIC, transactionId, kafkaEvent);
      return;
    }

    // if transaction is not fraud then in that case we have to publish an
    // kafkaEvent
    // which will tell that there is no fraud and the transaction should proceed....

    kafkaEvent.put("transactionId", transactionId);
    kafkaEvent.put("isFraud", false);
    kafkaEvent.put("reason", null);

    kafkaTemplate.send(FRAUD_CHECK_CLEAN_RESULT_TOPIC, transactionId, kafkaEvent);

  }

  // Here we will check that the transaction was fraud or not
  public FraudCheckResult performFraudCheck(String senderAccountNumber, BigDecimal senderAccountBalance,
      BigDecimal amount) {

    // pattern 1 : velocity check -> if 5 transaction happend under 1 minute...
    if (isVelocityExceeded(senderAccountNumber)) {
      return new FraudCheckResult(
          true,
          "To many transaction in 60 sec" + "- Velocity limit exceeded");
    }
    // pattern 2 : avg transaction check -> if the current transaction is 3x more
    // than
    // the previous avg transaction amount of the user
    if (isAmountSuspicious(senderAccountNumber, amount)) {
      return new FraudCheckResult(
          true,
          "Unusual transaction amount" + "- exceeds 3x your average");
    }
    // pattern 3 : balance % -> if the transaction is 90% of the balance
    if (senderAccountBalance.compareTo(BigDecimal.ZERO) > 0 && isBalanceCheckFailed(senderAccountBalance, amount)) {
      return new FraudCheckResult(
          true,
          "Transaction exceeds 90% of account's balance.");
    }

    return new FraudCheckResult(false, null);
  }

  private boolean isVelocityExceeded(String accountNumber) {

    String key = "fraud velocity :" + accountNumber;
    Long count = redisTemplate.opsForValue().increment(key);

    if (count != null && count == 1) {
      redisTemplate.expire(key, 60, TimeUnit.SECONDS);
    }

    return count != null && count > maxTransactionPerMinute;
  }

  private boolean isAmountSuspicious(String senderAccountNumber, BigDecimal amount) {

    String avgKey = "fraud:avg_amount" + senderAccountNumber;
    String avgValue = redisTemplate.opsForValue().get(avgKey);

    if (avgValue == null) {
      redisTemplate.opsForValue().set(avgKey, amount.toString());
      return false;
    }

    BigDecimal avgAmount = new BigDecimal(avgValue);
    BigDecimal threshHold = avgAmount.multiply(BigDecimal.valueOf(suspiciousAmountMultiplier));

    BigDecimal newAvg = avgAmount.add(amount).divide(BigDecimal.valueOf(2), 2, RoundingMode.HALF_UP);

    redisTemplate.opsForValue().set(avgKey, newAvg.toString());

    return amount.compareTo(threshHold) > 0;
  }

  private boolean isBalanceCheckFailed(BigDecimal senderAccountBalance, BigDecimal amount) {

    BigDecimal maxAllowed = senderAccountBalance.multiply(BigDecimal.valueOf(maxAmountPercentage));

    return maxAllowed.compareTo(amount) < 0;
  }
}
