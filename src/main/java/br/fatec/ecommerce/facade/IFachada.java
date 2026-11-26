package br.fatec.ecommerce.facade;

import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.FornecedorFiltro;
import java.util.List;
import java.util.Map;

/** Padrão Fachada: único ponto de entrada da camada de negócio para os controllers. */
public interface IFachada {
    Fornecedor salvar(Fornecedor fornecedor);                                          // RF0081

    Fornecedor alterar(Long id, Fornecedor fornecedor);                                // RF0082

    Fornecedor inativar(Long id, Long categoriaId, String justificativa);              // RF0083

    Fornecedor ativar(Long id, Long categoriaId, String justificativa);                // RF0084

    List<Fornecedor> consultar(FornecedorFiltro filtro);                               // RF0085

    Fornecedor visualizar(Long id);                                                    // A1 / A2

    void validarEntradaEstoque(Long fornecedorId);                                     // RN0086

    Map<String, List<? extends EntidadeDominio>> dominios();                           // RNF0013
}
