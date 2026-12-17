package io.github.shashankkumar8558.frauddetectionservice.service;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.stereotype.Service;

import io.github.shashankkumar8558.frauddetectionservice.client.AccountServiceClient;
import io.github.shashankkumar8558.frauddetectionservice.model.FraudCheckResult;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class FraudDetectionService {

  private AccountServiceClient accountServiceClient;

  public void checkTransaction(Map<String, String> initiatedTransaction) {

    String transactionId = (String) initiatedTransaction.get("id");
    String senderAccountNumber = (String) initiatedTransaction.get("senderAccountNumber");
    String receiverAccountNumber = (String) initiatedTransaction.get("receiverAccountNumber");
    BigDecimal amount = new BigDecimal(initiatedTransaction.get("amount").toString());
    String description = (String) initiatedTransaction.get("description");

    // Fetch real balance from Account-service

    BigDecimal senderAccountBalance = accountServiceClient.getBalance(senderAccountNumber);

    // Fraud transaction DETECTION....
    FraudCheckResult check = performFraudCheck(senderAccountNumber, senderAccountBalance, amount);

    // receiving the (result and reason) from performFraudCheck and storing it into
    // check type variable and i'll access it by check.result and check.reason
    if (check.result) {
      log.info("Suspicious transaction detected ! {}" + "reason : {} Requesting OTP verification", transactionId,
          check.reason);
    }
  }
}
