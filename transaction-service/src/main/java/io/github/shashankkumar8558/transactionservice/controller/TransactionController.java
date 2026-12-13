package io.github.shashankkumar8558.transactionservice.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import io.github.shashankkumar8558.transactionservice.dto.TransactionResponse;
import io.github.shashankkumar8558.transactionservice.dto.TransferRequest;
import io.github.shashankkumar8558.transactionservice.service.TransactionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@RestController
@Slf4j
@RequestMapping("/api/v1/transaction")
@RequiredArgsConstructor
public class TransactionController {

  private final TransactionService transactionservice;

  // there should be endpoints for creating a transaction, getting transaction and
  // fraud detection using verification otp

  @PostMapping("/transfer")
  public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransferRequest request) {

    return ResponseEntity.status(HttpStatus.CREATED).body(transactionservice.transfer(request));
  }

  @GetMapping("/{transactionId}")
  public ResponseEntity<TransactionResponse> getTransaction(@PathVariable String transactionId) {
    return ResponseEntity.ok(transactionservice.getTransaction(transactionId));
  }

  @GetMapping("/{accountNumber}/history")
  public ResponseEntity<List<TransactionResponse>> getTransactionHistory(@PathVariable String accountNumber) {
    return ResponseEntity.ok(transactionservice.getTransactionHistory(accountNumber));
  }

  // This is the last step ... this endpoint will get hit when fraud detection is
  // done and when notification service is also done with the OTP
  // @PostMapping("/{transactionId}/verify")
  // public ResponseEntity<TransactionResponse> verifyOtp(@PathVariable String
  // transactionId, @RequestParam String otp) {
  // log.info("OTP verification for transaction -> ", transactionId);

  // return ResponseEntity.ok(transactionservice.verifyOtp(transactionId, otp));
  // }

}