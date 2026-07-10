package com.delivery.user.domain.user.vo;

import com.delivery.user.domain.user.exception.InvalidCpfException;

public record Cpf(String value) {

    private static final int CPF_LENGTH = 11;
    private static final int[] FIRST_DIGIT_WEIGHTS = {10, 9, 8, 7, 6, 5, 4, 3, 2};
    private static final int[] SECOND_DIGIT_WEIGHTS = {11, 10, 9, 8, 7, 6, 5, 4, 3, 2};

    public Cpf {
        if (value == null || value.isBlank()) {
            throw new InvalidCpfException("CPF não pode estar em branco");
        }
        String digits = value.replaceAll("\\D", "");
        if (digits.length() != CPF_LENGTH) {
            throw new InvalidCpfException("CPF deve conter 11 dígitos");
        }
        if (isAllSameDigit(digits)) {
            throw new InvalidCpfException("CPF inválido");
        }
        if (!isValidChecksum(digits)) {
            throw new InvalidCpfException("CPF inválido");
        }
    }

    public String formatted() {
        return value.length() == 14 && value.charAt(3) == '.'
                ? value
                : String.format("%s.%s.%s-%s",
                value.substring(0, 3),
                value.substring(3, 6),
                value.substring(6, 9),
                value.substring(9, 11));
    }

    private static boolean isAllSameDigit(String digits) {
        return digits.chars().allMatch(c -> c == digits.charAt(0));
    }

    private static boolean isValidChecksum(String digits) {
        int firstDigit = calculateDigit(digits, FIRST_DIGIT_WEIGHTS);
        int secondDigit = calculateDigit(digits, SECOND_DIGIT_WEIGHTS);
        return digits.charAt(9) - '0' == firstDigit
                && digits.charAt(10) - '0' == secondDigit;
    }

    private static int calculateDigit(String digits, int[] weights) {
        int sum = 0;
        for (int i = 0; i < weights.length; i++) {
            sum += (digits.charAt(i) - '0') * weights[i];
        }
        int remainder = sum % 11;
        return remainder < 2 ? 0 : 11 - remainder;
    }
}
