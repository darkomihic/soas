package com.soas.users.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.soas.lib.api.UserApi;
import com.soas.lib.dto.CredentialsRequest;
import com.soas.lib.dto.UserDto;
import com.soas.lib.dto.UserRequest;
import com.soas.lib.security.Caller;
import com.soas.users.service.UserService;

import jakarta.validation.Valid;

@RestController
public class UserController implements UserApi {

    private final UserService service;

    public UserController(UserService service) {
        this.service = service;
    }

    @Override
    public List<UserDto> getAll(String callerEmail, String callerRole) {
        return service.findAll(Caller.from(callerEmail, callerRole));
    }

    @Override
    public UserDto getByEmail(String email, String callerEmail, String callerRole) {
        return service.findByEmail(email, Caller.from(callerEmail, callerRole));
    }

    @Override
    public UserDto create(@Valid UserRequest request, String callerEmail, String callerRole) {
        return service.createUser(request, Caller.from(callerEmail, callerRole));
    }

    @Override
    public UserDto update(String email, @Valid UserRequest request, String callerEmail, String callerRole) {
        return service.updateUser(email, request, Caller.from(callerEmail, callerRole));
    }

    @Override
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(String email, String callerEmail, String callerRole) {
        service.deleteUser(email, Caller.from(callerEmail, callerRole));
    }

    @Override
    public UserDto getInternal(String email) {
        return service.findByEmail(email);
    }

    @Override
    public UserDto authenticate(@Valid CredentialsRequest credentials) {
        return service.authenticate(credentials.email(), credentials.password());
    }
}
