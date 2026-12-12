package io.github.shashankkumar8558.transactionservice.event;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class TransactionInitiatedEvent {

  private String transactionId;

  private String senderAccountNumber;

  private String receiverAccountNumber;

  private BigDecimal amount;

  private String description;
}
