package io.github.shashankkumar8558.transactionservice.service;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import io.github.shashankkumar8558.transactionservice.client.AccountServiceClient;
import io.github.shashankkumar8558.transactionservice.dto.TransactionResponse;
import io.github.shashankkumar8558.transactionservice.dto.TransferRequest;
import io.github.shashankkumar8558.transactionservice.entity.Transaction;
import io.github.shashankkumar8558.transactionservice.entity.TransactionStatus;
import io.github.shashankkumar8558.transactionservice.entity.TransactionType;
import io.github.shashankkumar8558.transactionservice.event.TransactionInitiatedEvent;
import io.github.shashankkumar8558.transactionservice.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class TransactionService {

  private final TransactionRepository transactionRepository;
  private final AccountServiceClient accountServiceClient;

  private final KafkaTemplate<String, Object> kafkaTemplate; // <Topic, Data>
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

    log.info("SAGA START transfer: {} --> {} amount {}", request.getSenderAccountNumber(),
        request.getReceiverAccountNumber(), request.getAmount());

    // Deducting amount from sender's account
    accountServiceClient.deductBalance(request.getSenderAccountNumber(), request.getAmount());

    // Crediting amount in receiver's account
    // accountServiceClient.creditBalance(request.getReceiverAccountNumber(),
    // request.getAmount());

    Transaction transaction = new Transaction();

    transaction.setSenderAccountNumber(request.getSenderAccountNumber());
    transaction.setReceiverAccountNumber(request.getReceiverAccountNumber());
    transaction.setAmount(request.getAmount());
    transaction.setType(TransactionType.TRANSFER);// to do
    transaction.setStatus(TransactionStatus.PROCESSING);// to do
    transaction.setDescription(request.getDescription());
    transaction.setReferenceNumber(UUID.randomUUID().toString());

    // Transaction saved as processing...
    Transaction savedTransaction = transactionRepository.save(transaction);

    TransactionInitiatedEvent event = new TransactionInitiatedEvent(
        savedTransaction.getId(),
        savedTransaction.getSenderAccountNumber(),
        savedTransaction.getReceiverAccountNumber(),
        savedTransaction.getAmount(),
        savedTransaction.getDescription());

    // SAGA STEP-2 TransactionInitiatedEvent published in kafka

    // "1234" : {
    // "id" = "1234",
    // "senderAccountNumber" = "123456789",
    // "receiverAccountNumber" = "999999999",
    // "amount" = 1500.000,
    // "description" = "this is my first transaction"
    // }

    // this is the data that will get published and here the KEY--> "1234" is a
    // Kafka key ("1234") and it is invisible to @Payload; it's only used internally
    // by Kafka for partitioning.

    // so we will only receive value part in @Payload and that too in Deserialized
    // form.

    // kafkaTemplate.send(TOPIC, Key(for kakfa internal partitioning),
    // value(Object));---> it publishes the data in serialized manner.
    kafkaTemplate.send(TRANSACTION_INITIATED_TOPIC, savedTransaction.getId(), event);
    log.info("SAGA STEP-2 TransactionInitiatedEvent published in kafka", savedTransaction.getId());

    return mappingToResponseFromEntity(savedTransaction);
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
    response.setReferenceNumber(transaction.getReferenceNumber());

    return response;
  }

  public TransactionResponse getTransaction(String transactionId) {
    log.info("Fetching Transaction of {}", transactionId);

    return mappingToResponseFromEntity(transactionRepository.findById(transactionId)
        .orElseThrow(() -> new RuntimeException("There is no Transaction !" + transactionId)));
  }

  public List<TransactionResponse> getTransactionHistory(String accountNumber) {
    log.info("Fetching Transaction History for accountNumber : ", accountNumber);

    // ------------------------ simple way to do it -------------------------------

    // List<Transaction> transactionList =
    // transactionRepository.findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber);

    // List<TransactionResponse> historyList = new ArrayList<>();

    // for(int i = 0; i < transactionList.size(); i++){
    // historyList.add(mappingToResponseFromEntity(transactionList.get(i)));
    // }

    // return historyList;

    // ----------------------------- professional way to do it
    // --------------------------------------

    // transactionRepository.findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber)
    // --> this returns List of Transaction Entity

    // then we convert that List<Transaction> to stream , and then we are using
    // map() method for accessing Transaction inside List one-by-one and convert
    // them into TransactionResponse which is a DTO.....

    // then after doing our job at the end we convert back our stream() to List<> by
    // using .collect(Collectors.toList());

    return transactionRepository.findBySenderAccountNumberOrderByCreatedAtDesc(accountNumber).stream()
        .map(this::mappingToResponseFromEntity).collect(Collectors.toList());
  }
}
