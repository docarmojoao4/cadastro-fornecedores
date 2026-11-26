package br.fatec.ecommerce.util;

/** Normalização e validação de CNPJ, numérico ou alfanumérico (formato vigente a partir de jul/2026). */
public final class Cnpj {
    private Cnpj() {}

    /** Remove máscara e deixa em maiúsculas. Devolve null se não sobrar nada. */
    public static String normalizar(String valor) {
        if (valor == null) return null;
        String n = valor.replaceAll("[^0-9A-Za-z]", "").toUpperCase();
        return n.isEmpty() ? null : n;
    }

    public static boolean valido(String c) {
        if (c == null || !c.matches("[0-9A-Z]{12}[0-9]{2}") || c.chars().distinct().count() == 1) return false;
        return digito(c, 12) == c.charAt(12) - '0' && digito(c, 13) == c.charAt(13) - '0';
    }

    private static int digito(String c, int tamanho) {
        int soma = 0;
        int peso = tamanho - 7;
        for (int i = 0; i < tamanho; i++) {
            soma += (c.charAt(i) - '0') * peso--;   // valor = código ASCII - 48 (vale para letras)
            if (peso < 2) peso = 9;
        }
        int resto = soma % 11;
        return resto < 2 ? 0 : 11 - resto;
    }
}
