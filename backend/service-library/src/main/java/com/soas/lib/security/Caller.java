package com.soas.lib.security;

import com.soas.util.exception.ForbiddenException;
import com.soas.util.exception.UnauthorizedException;
import java.util.Arrays;

public record Caller(String email, Role role) {

    public static Caller from(String email, String role) {
        if (email == null || email.isBlank() || role == null || role.isBlank()) {
            throw new UnauthorizedException("Missing caller identity: requests must go through the api-gateway");
        }
        try {
            return new Caller(email.trim().toLowerCase(), Role.valueOf(role.trim().toUpperCase()));
        } catch (IllegalArgumentException ex) {
            throw new UnauthorizedException("Unknown role '" + role + "'");
        }
    }

    public Caller require(String resource, Role... allowed) {
        if (Arrays.asList(allowed).contains(role)) {
            return this;
        }
        throw new ForbiddenException("Role " + role + " is not allowed to use " + resource);
    }

    public boolean is(Role other) {
        return role == other;
    }
}
