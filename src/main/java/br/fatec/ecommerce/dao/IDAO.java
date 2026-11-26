package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.model.EntidadeDominio;
import java.util.Optional;

/** Padrão DAO: contrato de acesso a dados, sem regra de negócio. */
public interface IDAO<T extends EntidadeDominio> {
    T salvar(T entidade);

    T alterar(T entidade);

    Optional<T> buscarPorId(Long id);
}
