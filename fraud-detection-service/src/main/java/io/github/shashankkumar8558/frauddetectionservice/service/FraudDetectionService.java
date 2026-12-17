package io.github.shashankkumar8558.frauddetectionservice.service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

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
    if (check.isResult()) {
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

    FraudCheckResult result = new FraudCheckResult();

    return result;
  }
}
