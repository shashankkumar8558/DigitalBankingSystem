package io.github.shashankkumar8558.transactionservice.entity;

// PENDING --> PROCESSING --> COMPLETED (when everything is normal and there is no detection of fraud / zero suspiciousness)
//                        --> PENDING_VERIFICATION  --> COMPLETED (no fraud detected)
//                                                  --> FLAGGED (saga refund process initiated)  
//                        --> FAILED
//                        --> FLAGGED
public enum TransactionStatus {
  PENDING,
  PROCESSING,
  COMPLETED,
  PENDING_VERIFICATION,
  FAILED,
  FLAGGED
}
