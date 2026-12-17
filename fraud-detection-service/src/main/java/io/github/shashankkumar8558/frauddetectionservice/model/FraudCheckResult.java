package io.github.shashankkumar8558.frauddetectionservice.model;

import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
public class FraudCheckResult {
  private boolean result;

  private String reason;
}
