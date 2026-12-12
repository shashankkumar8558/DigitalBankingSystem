package io.github.shashankkumar8558.transactionservice.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "account-service", url = "${account.service.url}")
public interface AccountServiceClient {

  @PutMapping("/api/v1/accounts/{accountNumber}/deduct")
  public String deductBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount);

  @PutMapping("/api/v1/accounts/{accountNumber}/credit")
  public String creditBalance(@PathVariable String accountNumber, @RequestParam BigDecimal amount);
}
