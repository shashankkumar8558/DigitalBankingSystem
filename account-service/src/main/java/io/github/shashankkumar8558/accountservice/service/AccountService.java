package io.github.shashankkumar8558.accountservice.service;

import java.math.BigDecimal;
import java.security.SecureRandom;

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

  private static SecureRandom secureRandom;

  public AccountResponse createAccount(CreateAccountRequest request) {

    log.info("Creating account for this: {}", request);

    if (accountRepository.isAccountExist(request.getEmail())) {
      throw new RuntimeException("Account Already Exists for Email" + request.getEmail());
    }

    Account account = new Account();

    account.setAccountNumber(generateAccountNumber());// need to generate account number of 12 digit
    account.setAccountHolderName(request.getAccountHolderName());
    account.setEmail(request.getEmail());
    account.setPhone(request.getPhone());
    account.setAccountType(request.getAccountType());
    account.setStatus(AccountStatus.ACTIVE);
    account.setBalance(request.getInitialDeposit());
    account.setDailyTransactionLimit(
        request.getAccountType() == AccountType.SAVING ? new BigDecimal("100000") : new BigDecimal("500000")); // depends
                                                                                                               // upon
                                                                                                               // the
                                                                                                               // account
                                                                                                               // type
                                                                                                               // (savings
    // -> 100000, current/FD -> 500000sa)

    Account savedAccount = accountRepository.save(account);

    log.info("Account created: {}", savedAccount.getAccountNumber());

    return mapToResponse(savedAccount);
  }

  private String generateAccountNumber() {

    String accountNumber;

    do {
      // generate new number
      long number = secureRandom.nextLong(1000000000000L);

      accountNumber = String.format("%012d", number);
    } while (accountRepository.isAccountNumberExist(accountNumber)); // until accountNumber is present in DB

    return accountNumber;
  }

  private AccountResponse mapToResponse(Account savedAccount) {

    AccountResponse response = new AccountResponse();
    try {
      response.setId(savedAccount.getId());
      response.setAccountHolderName(savedAccount.getAccountHolderName());
      response.setAccountNumber(savedAccount.getAccountNumber());
      response.setAccountType(savedAccount.getAccountType());
      response.setBalance(savedAccount.getBalance());
      response.setEmail(savedAccount.getEmail());
      response.setPhone(savedAccount.getPhone());
      response.setDailyTransactionLimit(savedAccount.getDailyTransactionLimit());
      response.setCreateAt(savedAccount.getCreateAt());
      response.setStatus(savedAccount.getStatus());

    } catch (Exception e) {
      throw new UnsupportedOperationException("Unimplemented method 'mapToResponse'");
    }

    return response;

  }

  public AccountResponse getAccount(String accountNumber) {

    AccountResponse account = accountRepository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new RuntimeErrorException(null, "Account not found"));

    return account;
  }

}
