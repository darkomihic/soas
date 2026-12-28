package com.soas.lib.dto;

import java.math.BigDecimal;
import java.util.Map;

public record AccountRequest(String email, Map<String, BigDecimal> balances) {
}
