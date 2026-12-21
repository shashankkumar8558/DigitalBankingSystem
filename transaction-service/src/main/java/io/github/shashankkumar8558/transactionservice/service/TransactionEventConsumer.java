package io.github.shashankkumar8558.transactionservice.service;

import org.springframework.kafka.annotation.KafkaListener;

import java.util.Map;

public class TransactionEventConsumer {

  // This method will get called after the fraud-detection-service publishes the
  // event in case of suspicious transaction

  // verification required --> generate OTP
  @KafkaListener(topics = "verification.required", groupId = "fraud-detection-group")
  public void consumeVerificationRequired(Map<String, String> payload) {

    try {
      String transactionId = 
    } catch (Exception e) {
      // TODO: handle exception
    }
  }
}
