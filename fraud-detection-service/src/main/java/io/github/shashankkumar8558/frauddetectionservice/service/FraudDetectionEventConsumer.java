package io.github.shashankkumar8558.frauddetectionservice.service;

import java.util.Map;

import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudDetectionEventConsumer {

  private final FraudDetectionService fraudDetectionService;

  // Here we will consume the event that will be published by the
  // TransactionService for TOPIC = transaction.initiated as soon as transfer
  // service
  // get's executed.

  // every transaction go through this check before completing.

  @KafkaListener(topics = "transaction.initiated", groupId = "fraud-detection-group")
  public void consumeTransactionInitiated(@Payload Map<String, Object> initiatedTransaction) {
    // here the initiatedTransaction will be deserialized
    // {
    // "id" = "1234",
    // "senderAccountNumber" = "123456789",
    // "receiverAccountNumber" = "999999999",
    // "amount" = 1500.000,
    // "description" = "this is my first transaction"
    // }

    // only the value part will be received while consuming....
    log.info("Receiver transaction for fraud check : {}", initiatedTransaction.get("id"));

    try {
      fraudDetectionService.checkTransaction(initiatedTransaction);
    } catch (Exception e) {
      // TODO: handle exception
    }

  }
}
