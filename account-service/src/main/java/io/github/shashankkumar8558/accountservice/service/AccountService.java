package io.github.shashankkumar8558.accountservice.service;

import javax.management.RuntimeErrorException;

import org.springframework.stereotype.Service;

import io.github.shashankkumar8558.accountservice.dto.AccountResponse;
import io.github.shashankkumar8558.accountservice.dto.CreateAccountRequest;
import io.github.shashankkumar8558.accountservice.entity.Account;
import io.github.shashankkumar8558.accountservice.entity.AccountStatus;
import io.github.shashankkumar8558.accountservice.entity.AccountType;
import io.github.shashankkumar8558.accountservice.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
@RequiredArgsConstructor
public class AccountService {

  private final AccountRepository accountRepository;

  public AccountResponse createAccount(CreateAccountRequest request) {

    log.info("Creating account for this: {}", request);

    if (accountRepository.isAccountExist(request.getEmail())) {
      throw new RuntimeException("Account Already Exists for Email" + request.getEmail());
    }

    Account account = new Account();

    account.setAccountNumber(null);// need to generate account number
    account.setAccountHolderName(request.getAccountHolderName());
    account.setEmail(request.getEmail());
    account.setPhone(request.getPhone());
    account.setAccountType(request.getAccountType());
    account.setStatus(AccountStatus.ACTIVE);
    account.setBalance(request.getInitialDeposit());
    account.setDailyTransactionLimit(); // depends upon the account type
    account.setCreateAt(null);

  }
}
