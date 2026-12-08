package io.github.shashankkumar8558.accountservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.shashankkumar8558.accountservice.entity.Account;

import java.math.BigDecimal;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

  boolean existsByEmail(String email);

  boolean existsByAccountNumber(String accountNumber);

  Optional<Account> findByAccountNumber(String accountNumber);

  BigDecimal getBalanceByAccountNumber(String accountNumber);

  String getAccountStatusByAccountNumber(String accountNumber);
}
