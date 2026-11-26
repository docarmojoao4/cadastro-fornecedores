package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.StatusFornecedor;
import org.springframework.stereotype.Component;

/** P8.2: todo fornecedor novo nasce ATIVO. */
@Component
public class DefinirStatusInicial implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        ((Fornecedor) entidade).setStatus(StatusFornecedor.ATIVO);
    }
}
