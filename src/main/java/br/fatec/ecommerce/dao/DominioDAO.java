package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.model.EntidadeDominio;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

/** Leitura das tabelas de domínio carregadas por script (RNF0013). */
@Repository
public class DominioDAO {

    @PersistenceContext
    private EntityManager em;

    public <T extends EntidadeDominio> List<T> listar(Class<T> classe) {
        return em.createQuery("select d from " + classe.getSimpleName() + " d order by d.id", classe).getResultList();
    }

    public <T extends EntidadeDominio> Optional<T> buscar(Class<T> classe, Long id) {
        return Optional.ofNullable(em.find(classe, id));
    }
}
