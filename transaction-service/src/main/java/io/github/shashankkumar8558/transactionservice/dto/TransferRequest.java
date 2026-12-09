package io.github.shashankkumar8558.transactionservice.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TransferRequest {

  @NotBlank(message = "Sender account number cannot be blank")
  private String senderAccountNumber;

  @NotBlank(message = "Receiver account number cannot be blank")
  private String receiverAccountNumber;

  @NotBlank(message = "Need some money to send !")
  @Positive(message = "Amount needs to be positive.")
  private BigDecimal amount;

  private String description;

}
