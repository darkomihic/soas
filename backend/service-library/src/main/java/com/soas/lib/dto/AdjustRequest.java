package com.soas.lib.dto;

import java.math.BigDecimal;

public record AdjustRequest(String currency, BigDecimal delta) {
}
