package br.fatec.ecommerce.util;

/** Normalização de CNPJ, numérico ou alfanumérico (sem validação de dígitos verificadores). */
public final class Cnpj {
    private Cnpj() {}

    /** Remove máscara e deixa em maiúsculas. Devolve null se não sobrar nada. */
    public static String normalizar(String valor) {
        if (valor == null) return null;
        String n = Mascara.somenteAlfanumericos(valor).toUpperCase();
        return n.isEmpty() ? null : n;
    }
}
