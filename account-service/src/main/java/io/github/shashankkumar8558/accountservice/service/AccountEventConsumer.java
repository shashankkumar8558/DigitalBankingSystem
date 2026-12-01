package io.github.shashankkumar8558.accountservice.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
public class AccountEventConsumer {

  private final AccountService accountService;

  // This method will run when the Transaction is done and no fraud is detected
  // and then the reciever will recieve the amount to it's detected.

  // it consumes transaction.completed event from kafka
  @KafkaListener(topics = "transaction.completed")
  public void consumeTransactionCompleted(@Payload Map<String, Object> payload) {

    try {

      String recieverAccount = (String) payload.get("recieverAccountNumber");
      BigDecimal amount = new BigDecimal(payload.get("amount").toString());

      log.info("Crediting Amount {} Account {}", amount, recieverAccount);

      accountService.creditBalance(recieverAccount, amount);

    } catch (Exception e) {
      // TODO: handle exception
      log.error("Error Crediting account.", e.getMessage());
    }
  }

  // Consume fraud.detected event from kafka
  // As soon as fraud transaction is detected we need to block that account
  @KafkaListener(topics = "fraud.detected")
  public void consumeFraudDetected(@Payload Map<String, Object> payload) {

    try {

      String accountNumberToBlock = (String) payload.get("accountNumber");
      log.info("Fraud Detected !", accountNumberToBlock);

      accountService.blockedAccount(accountNumberToBlock);
    } catch (Exception e) {
      // TODO: handle exception
      log.error("Unable to block this fraud Account !", e.getMessage());
    }
  }
}
