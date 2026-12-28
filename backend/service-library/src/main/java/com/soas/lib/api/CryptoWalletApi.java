package com.soas.lib.api;

import com.soas.lib.dto.AccountDto;
import com.soas.lib.dto.AccountRequest;
import com.soas.lib.dto.AdjustRequest;
import com.soas.lib.dto.ExchangeRequest;
import com.soas.lib.security.IdentityHeaders;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

public interface CryptoWalletApi {

    @GetMapping("/crypto-wallet")
    List<AccountDto> getAll(@RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                            @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @GetMapping("/crypto-wallet/{email}")
    AccountDto getByEmail(@PathVariable("email") String email,
                          @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                          @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @PostMapping("/crypto-wallet")
    AccountDto create(@RequestBody AccountRequest request,
                      @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                      @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @PutMapping("/crypto-wallet/{email}")
    AccountDto update(@PathVariable("email") String email,
                      @RequestBody AccountRequest request,
                      @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                      @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @PostMapping("/crypto-wallet/internal/{email}")
    AccountDto createDefault(@PathVariable("email") String email);

    @DeleteMapping("/crypto-wallet/internal/{email}")
    void deleteByEmail(@PathVariable("email") String email);

    @GetMapping("/crypto-wallet/internal/{email}")
    AccountDto getInternal(@PathVariable("email") String email);

    @PostMapping("/crypto-wallet/internal/{email}/exchange")
    AccountDto exchange(@PathVariable("email") String email, @RequestBody ExchangeRequest request);

    @PostMapping("/crypto-wallet/internal/{email}/adjust")
    AccountDto adjust(@PathVariable("email") String email, @RequestBody AdjustRequest request);
}
