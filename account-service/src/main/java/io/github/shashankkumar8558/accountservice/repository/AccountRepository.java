package io.github.shashankkumar8558.accountservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.shashankkumar8558.accountservice.dto.AccountResponse;
import io.github.shashankkumar8558.accountservice.entity.Account;
import java.util.Optional;

public interface AccountRepository extends JpaRepository<Account, String> {

  boolean isAccountExist(String email);

  boolean isAccountNumberExist(String accountNumber);

  Optional<AccountResponse> findByAccountNumber(String accountNumber);
}
