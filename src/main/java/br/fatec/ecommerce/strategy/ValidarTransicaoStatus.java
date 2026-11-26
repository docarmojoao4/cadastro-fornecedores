package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.FornecedorStatusHistorico;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.StatusFornecedor;
import org.springframework.stereotype.Component;

/** A4 / A5: só se inativa fornecedor ATIVO e só se ativa fornecedor INATIVO. */
@Component
public class ValidarTransicaoStatus implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        FornecedorStatusHistorico h = (FornecedorStatusHistorico) entidade;
        StatusFornecedor atual = h.getFornecedor().getStatus();
        if (atual == h.getStatus()) {
            throw new RegraNegocioException(
                    atual == StatusFornecedor.ATIVO ? "O fornecedor já está ativo." : "O fornecedor já está inativo.");
        }
    }
}
