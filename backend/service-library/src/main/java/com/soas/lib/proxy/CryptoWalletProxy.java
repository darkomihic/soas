package com.soas.lib.proxy;

import com.soas.lib.api.CryptoWalletApi;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "crypto-wallet")
public interface CryptoWalletProxy extends CryptoWalletApi {
}
