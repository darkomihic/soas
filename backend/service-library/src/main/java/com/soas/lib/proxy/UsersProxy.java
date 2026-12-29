package com.soas.lib.proxy;

import com.soas.lib.api.UserApi;
import org.springframework.cloud.openfeign.FeignClient;

@FeignClient(name = "users-service")
public interface UsersProxy extends UserApi {
}
