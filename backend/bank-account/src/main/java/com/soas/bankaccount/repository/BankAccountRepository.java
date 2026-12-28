package com.soas.bankaccount.repository;

import com.soas.bankaccount.model.BankAccount;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {

    Optional<BankAccount> findByEmail(String email);

    boolean existsByEmail(String email);
}
