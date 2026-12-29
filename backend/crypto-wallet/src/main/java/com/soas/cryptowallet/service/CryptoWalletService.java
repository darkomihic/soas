package com.soas.cryptowallet.service;

import com.soas.lib.dto.AccountDto;
import com.soas.lib.dto.UserDto;
import com.soas.lib.proxy.UsersProxy;
import com.soas.lib.security.Role;
import com.soas.util.exception.ApiException;
import com.soas.util.exception.BadRequestException;
import com.soas.util.exception.ConflictException;
import com.soas.util.exception.InsufficientFundsException;
import com.soas.util.exception.NotFoundException;
import com.soas.cryptowallet.model.CryptoWallet;
import com.soas.cryptowallet.repository.CryptoWalletRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CryptoWalletService {

    static final String DEFAULT_CURRENCY = "ETH";

    private final CryptoWalletRepository repository;
    private final UsersProxy usersProxy;

    public CryptoWalletService(CryptoWalletRepository repository, UsersProxy usersProxy) {
        this.repository = repository;
        this.usersProxy = usersProxy;
    }

    @Transactional(readOnly = true)
    public List<AccountDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public AccountDto findByEmail(String email) {
        return toDto(load(email));
    }

    @Transactional
    public AccountDto createChecked(String email, Map<String, BigDecimal> balances) {
        String normalized = normalizeEmail(email);
        UserDto user = lookupUser(normalized);
        if (user.role() != Role.USER) {
            throw new BadRequestException("A crypto wallet can only belong to a user with role USER, " + normalized + " is " + user.role());
        }
        if (repository.existsByEmail(normalized)) {
            throw new ConflictException("A crypto wallet for " + normalized + " already exists");
        }
        CryptoWallet entity = new CryptoWallet(normalized);
        if (balances == null || balances.isEmpty()) {
            entity.getBalances().put(DEFAULT_CURRENCY, BigDecimal.ZERO);
        } else {
            applyBalances(entity, balances);
        }
        return toDto(repository.save(entity));
    }

    @Transactional
    public AccountDto createDefault(String email) {
        String normalized = normalizeEmail(email);
        return repository.findByEmail(normalized)
                .map(this::toDto)
                .orElseGet(() -> {
                    CryptoWallet entity = new CryptoWallet(normalized);
                    entity.getBalances().put(DEFAULT_CURRENCY, BigDecimal.ZERO);
                    return toDto(repository.save(entity));
                });
    }

    @Transactional
    public AccountDto update(String email, Map<String, BigDecimal> balances) {
        if (balances == null || balances.isEmpty()) {
            throw new BadRequestException("Request must contain at least one balance");
        }
        CryptoWallet entity = load(email);
        applyBalances(entity, balances);
        return toDto(entity);
    }

    @Transactional
    public void deleteByEmail(String email) {
        repository.findByEmail(normalizeEmail(email)).ifPresent(repository::delete);
    }

    @Transactional
    public AccountDto exchange(String email, String from, BigDecimal fromAmount, String to, BigDecimal toAmount) {
        String fromCode = normalizeCurrency(from);
        String toCode = normalizeCurrency(to);
        if (fromCode.equals(toCode)) {
            throw new BadRequestException("Cannot exchange " + fromCode + " into itself");
        }
        requirePositive(fromAmount, "fromAmount");
        requirePositive(toAmount, "toAmount");
        CryptoWallet entity = load(email);
        withdraw(entity, fromCode, fromAmount);
        entity.getBalances().merge(toCode, toAmount, BigDecimal::add);
        return toDto(entity);
    }

    @Transactional
    public AccountDto adjust(String email, String currency, BigDecimal delta) {
        String code = normalizeCurrency(currency);
        if (delta == null || delta.signum() == 0) {
            throw new BadRequestException("delta must be a non-zero amount");
        }
        CryptoWallet entity = load(email);
        if (delta.signum() < 0) {
            withdraw(entity, code, delta.negate());
        } else {
            entity.getBalances().merge(code, delta, BigDecimal::add);
        }
        return toDto(entity);
    }

    private void withdraw(CryptoWallet entity, String code, BigDecimal amount) {
        BigDecimal available = entity.getBalances().getOrDefault(code, BigDecimal.ZERO);
        if (available.compareTo(amount) < 0) {
            throw new InsufficientFundsException(code, available.stripTrailingZeros(), amount.stripTrailingZeros());
        }
        entity.getBalances().put(code, available.subtract(amount));
    }

    private void applyBalances(CryptoWallet entity, Map<String, BigDecimal> balances) {
        balances.forEach((currency, amount) -> {
            if (amount == null || amount.signum() < 0) {
                throw new BadRequestException("Balance for " + currency + " must be zero or positive");
            }
            entity.getBalances().put(normalizeCurrency(currency), amount);
        });
    }

    private UserDto lookupUser(String email) {
        try {
            return usersProxy.getInternal(email);
        } catch (ApiException ex) {
            if (ex.getStatus() == HttpStatus.NOT_FOUND) {
                throw new BadRequestException("No user with email " + email + " exists in users-service");
            }
            throw ex;
        }
    }

    private CryptoWallet load(String email) {
        String normalized = normalizeEmail(email);
        return repository.findByEmail(normalized)
                .orElseThrow(() -> new NotFoundException("No crypto wallet for " + normalized));
    }

    private AccountDto toDto(CryptoWallet entity) {
        Map<String, BigDecimal> balances = new TreeMap<>();
        entity.getBalances().forEach((k, v) -> balances.put(k, v.stripTrailingZeros()));
        return new AccountDto(entity.getEmail(), balances);
    }

    static String normalizeEmail(String email) {
        if (email == null || email.isBlank() || !email.contains("@")) {
            throw new BadRequestException("A valid email is required");
        }
        return email.trim().toLowerCase();
    }

    static String normalizeCurrency(String currency) {
        if (currency == null || !currency.trim().matches("[A-Za-z]{2,10}")) {
            throw new BadRequestException("Invalid currency code '" + currency + "'");
        }
        return currency.trim().toUpperCase();
    }

    private static void requirePositive(BigDecimal amount, String field) {
        if (amount == null || amount.signum() <= 0) {
            throw new BadRequestException(field + " must be a positive amount");
        }
    }
}
