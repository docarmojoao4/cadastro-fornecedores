package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Operacao;

/**
 * Padrão Strategy: cada regra de negócio é um algoritmo intercambiável.
 * A Fachada monta uma cadeia de IStrategy por operação; quem viola a regra lança RegraNegocioException.
 */
public interface IStrategy {
    void processar(EntidadeDominio entidade, Operacao operacao);
}
