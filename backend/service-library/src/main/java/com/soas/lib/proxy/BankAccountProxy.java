package com.soas.lib.proxy;

import com.soas.lib.api.BankAccountApi;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "bank-account")
public interface BankAccountProxy extends BankAccountApi {
}
