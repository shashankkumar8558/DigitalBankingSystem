package io.github.shashankkumar8558.frauddetectionservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data // it adds getter and setter (which is needed when fields are private)
@AllArgsConstructor
@NoArgsConstructor
public class FraudCheckResult {
  private boolean result;

  private String reason;
}
