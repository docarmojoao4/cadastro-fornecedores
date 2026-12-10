package br.fatec.ecommerce.util;

import java.util.regex.Pattern;

/** Remoção de máscaras (pontos, barras, traços, espaços, parênteses) com expressões regulares. */
public final class Mascara {

    private static final Pattern NAO_DIGITO = Pattern.compile("\\D");
    private static final Pattern NAO_ALFANUMERICO = Pattern.compile("[^0-9A-Za-z]");

    private Mascara() {}

    /** "01310-100" -> "01310100"; "(11) 98765-4321" -> "11987654321". */
    public static String somenteDigitos(String valor) {
        return valor == null ? null : NAO_DIGITO.matcher(valor).replaceAll("");
    }

    /** "11.222.333/0001-81" -> "11222333000181"; mantém letras do CNPJ alfanumérico. */
    public static String somenteAlfanumericos(String valor) {
        return valor == null ? null : NAO_ALFANUMERICO.matcher(valor).replaceAll("");
    }
}
