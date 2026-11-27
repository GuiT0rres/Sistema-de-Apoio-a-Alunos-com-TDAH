package br.edu.cesmac.apoio.comum;

public final class CpfValidator {

    private CpfValidator() {
    }

    public static String normalizarEValidar(String cpfBruto) {
        if (cpfBruto == null) {
            throw new RegraNegocioException("CPF obrigatório.");
        }
        String digitos = cpfBruto.replaceAll("\\D", "");
        if (digitos.length() != 11 || digitos.chars().distinct().count() == 1) {
            throw new RegraNegocioException("CPF inválido. Informe 11 dígitos válidos.");
        }
        if (!digitosVerificadoresValidos(digitos)) {
            throw new RegraNegocioException("CPF inválido. Verifique os dígitos verificadores.");
        }
        return digitos.substring(0, 3) + "."
                + digitos.substring(3, 6) + "."
                + digitos.substring(6, 9) + "-"
                + digitos.substring(9, 11);
    }

    private static boolean digitosVerificadoresValidos(String digitos) {
        int soma = 0;
        for (int i = 0; i < 9; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * (10 - i);
        }
        int dv1 = (soma * 10) % 11;
        if (dv1 == 10) {
            dv1 = 0;
        }
        if (dv1 != Character.getNumericValue(digitos.charAt(9))) {
            return false;
        }

        soma = 0;
        for (int i = 0; i < 10; i++) {
            soma += Character.getNumericValue(digitos.charAt(i)) * (11 - i);
        }
        int dv2 = (soma * 10) % 11;
        if (dv2 == 10) {
            dv2 = 0;
        }
        return dv2 == Character.getNumericValue(digitos.charAt(10));
    }
}
