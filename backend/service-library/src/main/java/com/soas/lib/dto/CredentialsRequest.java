package com.soas.lib.dto;

import jakarta.validation.constraints.NotBlank;

public record CredentialsRequest(@NotBlank String email, @NotBlank String password) {
}
