package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.model.EntidadeDominio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.Optional;

/** Implementação base sobre o EntityManager (Hibernate). */
public abstract class AbstractDAO<T extends EntidadeDominio> implements IDAO<T> {

    @PersistenceContext
    protected EntityManager em;

    private final Class<T> classe;

    protected AbstractDAO(Class<T> classe) {
        this.classe = classe;
    }

    @Override
    public T salvar(T entidade) {
        em.persist(entidade);
        em.flush();
        return entidade;
    }

    @Override
    public T alterar(T entidade) {
        T gerenciada = em.merge(entidade);
        em.flush();
        return gerenciada;
    }

    @Override
    public Optional<T> buscarPorId(Long id) {
        return Optional.ofNullable(em.find(classe, id));
    }
}
