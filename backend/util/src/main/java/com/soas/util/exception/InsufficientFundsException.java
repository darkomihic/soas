package com.soas.util.exception;

import java.math.BigDecimal;
import org.springframework.http.HttpStatus;

public class InsufficientFundsException extends ApiException {

    public InsufficientFundsException(String currency, BigDecimal available, BigDecimal requested) {
        super(HttpStatus.BAD_REQUEST, "Insufficient funds: requested " + requested.toPlainString() + " " + currency
                + ", available " + available.toPlainString() + " " + currency);
    }
}
