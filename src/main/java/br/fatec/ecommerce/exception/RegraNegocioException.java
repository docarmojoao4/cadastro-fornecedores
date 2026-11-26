package br.fatec.ecommerce.exception;

import java.util.List;

/** Lançada por uma IStrategy quando uma regra de negócio (RNxxxx) é violada. */
public class RegraNegocioException extends RuntimeException {
    private final List<String> erros;

    public RegraNegocioException(String mensagem) {
        super(mensagem);
        this.erros = List.of(mensagem);
    }

    public RegraNegocioException(List<String> erros) {
        super(String.join(" ", erros));
        this.erros = erros;
    }

    public List<String> getErros() {
        return erros;
    }
}
