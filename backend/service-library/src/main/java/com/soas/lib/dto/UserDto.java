package com.soas.lib.dto;

import com.soas.lib.security.Role;

public record UserDto(Long id, String email, Role role) {
}
