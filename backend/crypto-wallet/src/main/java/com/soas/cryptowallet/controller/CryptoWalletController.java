package com.soas.cryptowallet.controller;

import com.soas.lib.api.CryptoWalletApi;
import com.soas.lib.dto.AccountDto;
import com.soas.lib.dto.AccountRequest;
import com.soas.lib.dto.AdjustRequest;
import com.soas.lib.dto.ExchangeRequest;
import com.soas.lib.security.Caller;
import com.soas.lib.security.Role;
import com.soas.util.exception.BadRequestException;
import com.soas.util.exception.ForbiddenException;
import com.soas.cryptowallet.service.CryptoWalletService;
import java.util.List;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class CryptoWalletController implements CryptoWalletApi {

    private static final String RESOURCE = "crypto-wallet";

    private final CryptoWalletService service;

    public CryptoWalletController(CryptoWalletService service) {
        this.service = service;
    }

    @Override
    public List<AccountDto> getAll(String callerEmail, String callerRole) {
        Caller caller = Caller.from(callerEmail, callerRole).require(RESOURCE, Role.ADMIN, Role.USER);
        if (caller.is(Role.USER)) {
            return List.of(service.findByEmail(caller.email()));
        }
        return service.findAll();
    }

    @Override
    public AccountDto getByEmail(String email, String callerEmail, String callerRole) {
        Caller caller = Caller.from(callerEmail, callerRole).require(RESOURCE, Role.ADMIN, Role.USER);
        if (caller.is(Role.USER) && !caller.email().equalsIgnoreCase(email)) {
            throw new ForbiddenException("A USER can only view their own crypto wallet");
        }
        return service.findByEmail(email);
    }

    @Override
    public AccountDto create(AccountRequest request, String callerEmail, String callerRole) {
        Caller.from(callerEmail, callerRole).require(RESOURCE, Role.ADMIN);
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        return service.createChecked(request.email(), request.balances());
    }

    @Override
    public AccountDto update(String email, AccountRequest request, String callerEmail, String callerRole) {
        Caller.from(callerEmail, callerRole).require(RESOURCE, Role.ADMIN);
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        return service.update(email, request.balances());
    }

    @Override
    public AccountDto createDefault(String email) {
        return service.createDefault(email);
    }

    @Override
    public void deleteByEmail(String email) {
        service.deleteByEmail(email);
    }

    @Override
    public AccountDto getInternal(String email) {
        return service.findByEmail(email);
    }

    @Override
    public AccountDto exchange(String email, ExchangeRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        return service.exchange(email, request.from(), request.fromAmount(), request.to(), request.toAmount());
    }

    @Override
    public AccountDto adjust(String email, AdjustRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }
        return service.adjust(email, request.currency(), request.delta());
    }
}
