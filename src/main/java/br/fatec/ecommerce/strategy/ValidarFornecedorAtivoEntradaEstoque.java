package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.StatusFornecedor;
import org.springframework.stereotype.Component;

/** RN0086: só fornecedor ATIVO entra no registro de entrada em estoque (usada pelo futuro módulo de estoque). */
@Component
public class ValidarFornecedorAtivoEntradaEstoque implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        if (((Fornecedor) entidade).getStatus() != StatusFornecedor.ATIVO) {
            throw new RegraNegocioException("Fornecedor inativo não pode ser informado em entrada em estoque.");
        }
    }
}
