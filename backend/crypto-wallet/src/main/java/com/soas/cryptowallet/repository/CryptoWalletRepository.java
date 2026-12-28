package com.soas.cryptowallet.repository;

import com.soas.cryptowallet.model.CryptoWallet;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CryptoWalletRepository extends JpaRepository<CryptoWallet, Long> {

    Optional<CryptoWallet> findByEmail(String email);

    boolean existsByEmail(String email);
}
