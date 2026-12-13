package io.github.shashankkumar8558.transactionservice.repository;

import io.github.shashankkumar8558.transactionservice.entity.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

  List<Transaction> findBySenderAccountNumberOrderByCreatedAtDesc(String accountNumber);

}
