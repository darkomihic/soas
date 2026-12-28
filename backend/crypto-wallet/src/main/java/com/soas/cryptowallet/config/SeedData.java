package com.soas.cryptowallet.config;

import com.soas.cryptowallet.model.CryptoWallet;
import com.soas.cryptowallet.repository.CryptoWalletRepository;
import java.math.BigDecimal;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seed(CryptoWalletRepository repository) {
        return args -> {
            CryptoWallet a0 = new CryptoWallet("user@soas.com");
            a0.getBalances().put("ETH", new BigDecimal("1.5"));
            a0.getBalances().put("BTC", new BigDecimal("0.05"));
            repository.save(a0);
            CryptoWallet a1 = new CryptoWallet("user2@soas.com");
            a1.getBalances().put("ETH", new BigDecimal("0"));
            repository.save(a1);
        };
    }
}
