package com.delivery.user.domain.user.vo;

public record Phone(String value) {

    private static final int MIN_DIGITS = 13;
    private static final int MAX_DIGITS = 14;

    public Phone {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Telefone não pode estar em branco");
        }
        String digitsOnly = value.replaceAll("\\D", "");
        if (digitsOnly.length() < MIN_DIGITS || digitsOnly.length() > MAX_DIGITS) {
            throw new IllegalArgumentException(
                    "Telefone deve conter entre " + MIN_DIGITS + " e " + MAX_DIGITS + " dígitos");
        }
    }

    public static Phone fromRawDigits(String rawDigits) {
        if (rawDigits == null || rawDigits.isBlank()) {
            throw new IllegalArgumentException("Telefone não pode estar em branco");
        }
        String digits = rawDigits.replaceAll("\\D", "");
        return new Phone(digits);
    }

    public String formatted() {
        return value;
    }
}
