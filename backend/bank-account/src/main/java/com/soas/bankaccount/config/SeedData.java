package com.soas.bankaccount.config;

import com.soas.bankaccount.model.BankAccount;
import com.soas.bankaccount.repository.BankAccountRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seed(BankAccountRepository repository) {
        return args -> {
            BankAccount a0 = new BankAccount("test@mail.com");
            a0.getBalances().put("EUR", new BigDecimal("1000"));
            a0.getBalances().put("USD", new BigDecimal("500"));
            a0.getBalances().put("RSD", new BigDecimal("50000"));
            repository.save(a0);
            BankAccount a1 = new BankAccount("test2@mail.com");
            a1.getBalances().put("EUR", new BigDecimal("200"));
            repository.save(a1);
        };
    }
}
