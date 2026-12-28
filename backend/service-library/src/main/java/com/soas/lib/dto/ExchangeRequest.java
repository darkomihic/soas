package com.soas.lib.dto;

import java.math.BigDecimal;

public record ExchangeRequest(String from, BigDecimal fromAmount, String to, BigDecimal toAmount) {
}
