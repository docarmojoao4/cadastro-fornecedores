package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.dao.FornecedorDAO;
import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import org.springframework.stereotype.Component;

/** RN0083: CNPJ único, ativo ou inativo (P7 / E2). Na alteração o próprio fornecedor é desconsiderado (A3.2). */
@Component
public class ValidarCnpjUnico implements IStrategy {

    private final FornecedorDAO fornecedorDAO;

    public ValidarCnpjUnico(FornecedorDAO fornecedorDAO) {
        this.fornecedorDAO = fornecedorDAO;
    }

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        fornecedorDAO.buscarPorCnpj(f.getCnpj())
                .filter(existente -> !existente.getId().equals(f.getId()))
                .ifPresent(existente -> {
                    throw new RegraNegocioException(
                            "CNPJ já cadastrado para o fornecedor de código " + existente.getCodigo() + ".");
                });
    }
}
