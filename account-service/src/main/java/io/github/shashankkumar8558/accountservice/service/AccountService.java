package io.github.shashankkumar8558.accountservice.service;

import java.math.BigDecimal;
import java.security.SecureRandom;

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

  // This Method is called by the AccountController which takes request as a
  // parameter which means this request contains all the values that are filled by
  // the end-user who wants to create an account.

  // we are first confirming that this account already exists or not if it dosen't
  // then only we will create new Account by setting fields in Account Entity ..
  // else we throw new RunTimeException()..
  public AccountResponse createAccount(CreateAccountRequest request) {

    log.info("Creating account for this: {}", request);

    if (accountRepository.existsByEmail(request.getEmail())) {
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

  // This method is used for generating 12 digit unique number for the
  // AccountNumber of every Account...
  private String generateAccountNumber() {

    String accountNumber;

    do {
      // generate new number
      long number = secureRandom.nextLong(1000000000000L);

      accountNumber = String.format("%012d", number);
    } while (accountRepository.existsByAccountNumber(accountNumber)); // until accountNumber is present in DB

    return accountNumber;
  }

  // This just maps the Account which is an Entity to a DTO (Data Transfer
  // Object)....
  // It takes accountNumber as a parameter and simply sets the values of the field
  // from the Account Entity.
  private AccountResponse mapToResponse(Account savedAccount) {

    AccountResponse response = new AccountResponse();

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

    return response;

  }

  // First it finds the account by accountNumber and then if it dosen't exist it
  // (throws new RunTimeException) object else map that account Entity to
  // AccountResponse DTO.
  public AccountResponse getAccount(String accountNumber) {

    Account account = accountRepository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new RuntimeException("Account not found" + accountNumber));

    return mapToResponse(account);
  }

  // Via accountNumber it Directly gets the balance and returns it and this method
  // is called by AccountController.
  public BigDecimal getBalance(String accountNumber) {

    BigDecimal balance = accountRepository.getBalanceByAccountNumber(accountNumber);

    return balance;
  }

  // this method was called by the Kafka when fraud is detected.
  // it takes accountNumber and first checks that account exists or not and if it
  // exists then it checks the status of the Account if it's already BLOCKED then
  // it simply returns else blocks the Account...

  public void blockedAccount(String accountNumber) {

    log.info("Blocking account : ", accountNumber);

    Account account = accountRepository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new RuntimeException("Account now found" + accountNumber));

    account.setStatus(AccountStatus.BLOCKED);

    accountRepository.save(account);

    log.info("Account blocked : ", accountNumber);
  }

  // SAGA Starts Here...

  // deductBalance from sender account and it's called by Transaction Service

  // before deducting any amount from the user first we will have to confirm that
  // this user is having balance greater than the amount that we are about to
  // deduct..

  public void deductBalance(String accountNumber, BigDecimal amount) {
    log.info("Deducting balance from Account : ", accountNumber);

    Account account = accountRepository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new RuntimeException("Account Not Found !" + accountNumber));

    // checking if the Account is Active or not...
    if (account.getStatus() != AccountStatus.ACTIVE) {
      throw new RuntimeException("Account is not Active" + accountNumber);
    }

    if (account.getBalance().compareTo(amount) < 0) {
      throw new RuntimeException("Insufficient Funds " + accountNumber);
    }

    account.setBalance(account.getBalance().subtract(amount));

    accountRepository.save(account);

    log.info("Amount Deducted Successfully !", account.getBalance());
  }

  // creditBalance is called by Transaction service via kafka and this method will
  // be called
  // when the reciever will recieve the amount.

  public void creditBalance(String accountNumber, BigDecimal amount) {

    log.info("Crediting this Account : ", accountNumber);

    Account account = accountRepository.findByAccountNumber(accountNumber)
        .orElseThrow(() -> new RuntimeException("Account not found !" + accountNumber));

    account.setBalance(account.getBalance().add(amount));

    accountRepository.save(account);

    log.info("Account Got Credited, New Balance !", account.getBalance());

  }
}
