package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.util.Cnpj;
import org.springframework.stereotype.Component;

/** Dígitos verificadores do CNPJ. Não está no DRS: para desativar, remova-a das cadeias da Fachada. */
@Component
public class ValidarCnpj implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        if (!Cnpj.valido(f.getCnpj())) {
            throw new RegraNegocioException("CNPJ inválido. Confira os números informados.");
        }
    }
}
