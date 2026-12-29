package com.soas.users;

import com.soas.lib.proxy.BankAccountProxy;
import com.soas.lib.proxy.CryptoWalletProxy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = {BankAccountProxy.class, CryptoWalletProxy.class})
public class UserApplication {

    public static void main(String[] args) {
        SpringApplication.run(UserApplication.class, args);
    }
}
