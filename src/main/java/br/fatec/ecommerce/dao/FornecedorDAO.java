package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.Endereco;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Estado;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.FornecedorFiltro;
import br.fatec.ecommerce.model.Pais;
import br.fatec.ecommerce.model.Telefone;
import br.fatec.ecommerce.model.TipoLogradouro;
import br.fatec.ecommerce.model.TipoTelefone;
import br.fatec.ecommerce.util.Cnpj;
import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.CriteriaQuery;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Path;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class FornecedorDAO extends AbstractDAO<Fornecedor> {

    public FornecedorDAO() {
        super(Fornecedor.class);
    }

    @Override
    public Fornecedor salvar(Fornecedor f) {
        resolverReferencias(f);
        return super.salvar(f);
    }

    @Override
    public Fornecedor alterar(Fornecedor f) {
        resolverReferencias(f);
        return super.alterar(f);
    }

    /** Apoio à RN0083: busca por CNPJ, independentemente do status. */
    public Optional<Fornecedor> buscarPorCnpj(String cnpj) {
        return em.createQuery("select f from Fornecedor f where f.cnpj = :cnpj", Fornecedor.class)
                .setParameter("cnpj", cnpj)
                .getResultStream()
                .findFirst();
    }

    /** RF0085: consulta dinâmica; só entram na query os parâmetros preenchidos. */
    public List<Fornecedor> consultar(FornecedorFiltro filtro) {
        CriteriaBuilder cb = em.getCriteriaBuilder();
        CriteriaQuery<Fornecedor> cq = cb.createQuery(Fornecedor.class);
        Root<Fornecedor> f = cq.from(Fornecedor.class);
        Path<Object> endereco = f.get("endereco");
        List<Predicate> where = new ArrayList<>();

        if (preenchido(filtro.getCodigo())) {
            where.add(cb.equal(cb.upper(f.<String>get("codigo")), filtro.getCodigo().trim().toUpperCase()));
        }
        if (preenchido(filtro.getRazaoSocial())) {
            where.add(contem(cb, f.<String>get("razaoSocial"), filtro.getRazaoSocial()));
        }
        if (preenchido(filtro.getNomeFantasia())) {
            where.add(contem(cb, f.<String>get("nomeFantasia"), filtro.getNomeFantasia()));
        }
        String cnpj = Cnpj.normalizar(filtro.getCnpj());
        if (cnpj != null) {
            where.add(cb.equal(f.get("cnpj"), cnpj));
        }
        if (preenchido(filtro.getCidade())) {
            where.add(contem(cb, endereco.<String>get("cidade"), filtro.getCidade()));
        }
        if (filtro.getEstadoId() != null) {
            where.add(cb.equal(endereco.get("estado").get("id"), filtro.getEstadoId()));
        }
        if (filtro.getStatus() != null) {
            where.add(cb.equal(f.get("status"), filtro.getStatus()));
        }

        cq.select(f).where(where.toArray(new Predicate[0])).orderBy(cb.asc(f.get("razaoSocial")));
        return em.createQuery(cq).getResultList();
    }

    private static boolean preenchido(String s) {
        return s != null && !s.isBlank();
    }

    private static Predicate contem(CriteriaBuilder cb, Expression<String> campo, String valor) {
        return cb.like(cb.lower(campo), "%" + valor.trim().toLowerCase() + "%");
    }

    /** Troca os "stubs" vindos do JSON ({"id":1}) pelas entidades de domínio gerenciadas. */
    private void resolverReferencias(Fornecedor f) {
        Telefone t = f.getTelefone();
        t.setTipoTelefone(resolver(TipoTelefone.class, t.getTipoTelefone()));
        Endereco e = f.getEndereco();
        e.setTipoLogradouro(resolver(TipoLogradouro.class, e.getTipoLogradouro()));
        e.setEstado(resolver(Estado.class, e.getEstado()));
        e.setPais(resolver(Pais.class, e.getPais()));
    }

    private <D extends EntidadeDominio> D resolver(Class<D> classe, D stub) {
        D encontrado = em.find(classe, stub.getId());
        if (encontrado == null) {
            throw new RegraNegocioException("Valor inválido para " + classe.getSimpleName() + ".");
        }
        return encontrado;
    }
}
