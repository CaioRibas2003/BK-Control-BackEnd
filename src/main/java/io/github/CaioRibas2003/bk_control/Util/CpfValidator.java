package io.github.CaioRibas2003.bk_control.Util;

public final class CpfValidator {

    private CpfValidator() {
    }

    public static boolean isValid(String cpf) {
        if (cpf == null || !cpf.matches("\\d{11}") || cpf.chars().distinct().count() == 1) {
            return false;
        }

        int firstDigit = calculateDigit(cpf, 9, 10);
        int secondDigit = calculateDigit(cpf, 10, 11);

        return Character.getNumericValue(cpf.charAt(9)) == firstDigit
                && Character.getNumericValue(cpf.charAt(10)) == secondDigit;
    }

    private static int calculateDigit(String cpf, int length, int weight) {
        int sum = 0;

        for (int i = 0; i < length; i++) {
            sum += Character.getNumericValue(cpf.charAt(i)) * (weight - i);
        }

        int result = 11 - (sum % 11);

        return result >= 10 ? 0 : result;
    }
}
