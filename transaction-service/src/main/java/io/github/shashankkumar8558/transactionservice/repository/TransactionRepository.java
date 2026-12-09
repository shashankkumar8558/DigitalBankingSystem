package io.github.shashankkumar8558.transactionservice.repository;

import io.github.shashankkumar8558.transactionservice.entity.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TransactionRepository extends JpaRepository<Transaction, String> {

}
