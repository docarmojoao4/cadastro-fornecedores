package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import org.springframework.stereotype.Component;

/** RNF0081: código único (FOR + id com 7 dígitos), gerado na persistência (P8.1). */
@Component
public class GerarCodigoFornecedor implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        f.setCodigo(String.format("FOR%07d", f.getId()));
    }
}
