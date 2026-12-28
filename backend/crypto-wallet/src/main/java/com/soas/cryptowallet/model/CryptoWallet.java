package com.soas.cryptowallet.model;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapKeyColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.util.Map;
import java.util.TreeMap;

@Entity
@Table(name = "crypto_wallet")
public class CryptoWallet {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "crypto_wallet_balance", joinColumns = @JoinColumn(name = "crypto_wallet_id"))
    @MapKeyColumn(name = "currency")
    @Column(name = "amount", nullable = false, precision = 30, scale = 10)
    private Map<String, BigDecimal> balances = new TreeMap<>();

    protected CryptoWallet() {
    }

    public CryptoWallet(String email) {
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public Map<String, BigDecimal> getBalances() {
        return balances;
    }
}
