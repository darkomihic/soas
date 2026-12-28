package com.soas.lib.proxy;

import com.soas.lib.dto.UserDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "users-service")
public interface UsersProxy {

    @GetMapping("/users/internal/{email}")
    UserDto getByEmail(@PathVariable("email") String email);
}
