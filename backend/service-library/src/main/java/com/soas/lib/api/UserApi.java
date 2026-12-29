package com.soas.lib.api;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

import com.soas.lib.dto.CredentialsRequest;
import com.soas.lib.dto.UserDto;
import com.soas.lib.dto.UserRequest;
import com.soas.lib.security.IdentityHeaders;

public interface UserApi {
    @GetMapping("/users")
    List<UserDto> getAll(@RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                            @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);
    
    @GetMapping("/users/{email}")
    UserDto getByEmail(@PathVariable("email") String email,
                          @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                          @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);


    @PostMapping("/users")
    UserDto create(@RequestBody UserRequest request,
                      @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                      @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);
        
    @PutMapping("/users/{email}")
    UserDto update(@PathVariable("email") String email,
                      @RequestBody UserRequest request,
                      @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                      @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @DeleteMapping("/users/{email}")
    void delete(@PathVariable("email") String email,
                      @RequestHeader(value = IdentityHeaders.EMAIL, required = false) String callerEmail,
                      @RequestHeader(value = IdentityHeaders.ROLE, required = false) String callerRole);

    @GetMapping("/users/internal/{email}")
    UserDto getInternal(@PathVariable("email") String email);

    @PostMapping("/users/internal/authenticate")
    UserDto authenticate(@RequestBody CredentialsRequest credentials);
}
