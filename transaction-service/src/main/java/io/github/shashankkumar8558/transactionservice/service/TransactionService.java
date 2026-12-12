package io.github.shashankkumar8558.transactionservice.service;

import org.springframework.stereotype.Service;

import io.github.shashankkumar8558.transactionservice.dto.TransactionResponse;
import io.github.shashankkumar8558.transactionservice.dto.TransferRequest;
import io.github.shashankkumar8558.transactionservice.entity.Transaction;
import io.github.shashankkumar8558.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

  private final TransactionRepository transactionRepository;

  // KAFKA TOPICS

  private static final String TRANSACTION_INITIATED_TOPIC = "transaction.initiated";
  private static final String TRANSACTION_COMPLETED_TOPIC = "transaction.completed";
  private static final String TRANSACTION_REFUNDED_TOPIC = "transaction.refunded";

  // SAGA step-1
  // Initiate transfer from sender to receiver
  // deduct money from sender via feign ... and add that amount to receiver
  // account
  // in between this transfer we will do verification and on the response of the
  // verification we will decide that which SAGA step to perform next..

  // save transaction status as PROCESSING and
  // PUBLISH that event to kafka for FRAUD verification

  public TransactionResponse transfer(TransferRequest request) {

    Transaction transaction = new Transaction();

    transaction.setSenderAccountNumber(request.getSenderAccountNumber());
    transaction.setReceiverAccountNumber(request.getReceiverAccountNumber());
    transaction.setAmount(request.getAmount());
    transaction.setType();// to do
    transaction.setStatus();// to do
    transaction.setDescription(request.getDescription());

    transactionRepository.save(transaction);

    return mappingToResponseFromEntity(transaction);
  }

  // need mapping so that it takes entity and return DTO
  public TransactionResponse mappingToResponseFromEntity(Transaction transaction) {

    TransactionResponse response = new TransactionResponse();

    response.setId(transaction.getId());
    response.setReceiverAccountNumber(transaction.getReceiverAccountNumber());
    response.setSenderAccountNumber(transaction.getSenderAccountNumber());
    response.setAmount(transaction.getAmount());
    response.setType(transaction.getType());
    response.setStatus(transaction.getStatus());
    response.setDescription(transaction.getDescription());
    response.setFailureReason(transaction.getFailureReason());
    response.setCreatedAt(transaction.getCreatedAt());
    response.setCompletedAt(transaction.getCompletedAt());

    return response;
  }
}
