package com.soas.users.config;


import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.soas.lib.security.Role;
import com.soas.users.model.User;
import com.soas.users.repository.UserRepository;

@Configuration
public class SeedData {

    @Bean
    CommandLineRunner seed(UserRepository repository, PasswordEncoder encoder) {
        return args -> {
            User a0 = new User("test@mail.com", encoder.encode("Password123"), Role.USER);
            repository.save(a0);
            User a1 = new User("test2@mail.com", encoder.encode("Password123"), Role.USER);
            repository.save(a1);
            User a2 = new User("admin@mail.com", encoder.encode("Password123"), Role.ADMIN);
            repository.save(a2);
            User a3 = new User("owner@mail.com", encoder.encode("Password123"), Role.OWNER);
            repository.save(a3);
        };
    }
}