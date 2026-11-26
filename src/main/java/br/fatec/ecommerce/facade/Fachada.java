package br.fatec.ecommerce.facade;

import br.fatec.ecommerce.dao.DominioDAO;
import br.fatec.ecommerce.dao.FornecedorDAO;
import br.fatec.ecommerce.dao.HistoricoStatusDAO;
import br.fatec.ecommerce.exception.NaoEncontradoException;
import br.fatec.ecommerce.model.CategoriaMotivo;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Estado;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.FornecedorFiltro;
import br.fatec.ecommerce.model.FornecedorStatusHistorico;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.Pais;
import br.fatec.ecommerce.model.StatusFornecedor;
import br.fatec.ecommerce.model.TipoLogradouro;
import br.fatec.ecommerce.model.TipoMotivo;
import br.fatec.ecommerce.model.TipoTelefone;
import br.fatec.ecommerce.strategy.DefinirStatusInicial;
import br.fatec.ecommerce.strategy.GerarCodigoFornecedor;
import br.fatec.ecommerce.strategy.IStrategy;
import br.fatec.ecommerce.strategy.PadronizarDadosFornecedor;
import br.fatec.ecommerce.strategy.RegistrarLogTransacao;
import br.fatec.ecommerce.strategy.ValidarCnpj;
import br.fatec.ecommerce.strategy.ValidarCnpjUnico;
import br.fatec.ecommerce.strategy.ValidarDadosObrigatoriosFornecedor;
import br.fatec.ecommerce.strategy.ValidarFormatoFornecedor;
import br.fatec.ecommerce.strategy.ValidarFornecedorAtivoEntradaEstoque;
import br.fatec.ecommerce.strategy.ValidarMotivoStatus;
import br.fatec.ecommerce.strategy.ValidarTransicaoStatus;
import br.fatec.ecommerce.util.UsuarioContexto;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fachada do caso de uso CDU01. Para cada operação:
 *   regras "antes" (Strategy) -> DAO -> regras "depois" (Strategy).
 * Tudo roda na mesma transação: se uma regra falhar, nada é gravado.
 */
@Service
public class Fachada implements IFachada {

    private final FornecedorDAO fornecedorDAO;
    private final DominioDAO dominioDAO;
    private final HistoricoStatusDAO historicoDAO;
    private final UsuarioContexto usuario;

    private final Map<Operacao, List<IStrategy>> antes = new EnumMap<>(Operacao.class);
    private final Map<Operacao, List<IStrategy>> depois = new EnumMap<>(Operacao.class);

    public Fachada(FornecedorDAO fornecedorDAO, DominioDAO dominioDAO, HistoricoStatusDAO historicoDAO,
                   UsuarioContexto usuario,
                   PadronizarDadosFornecedor padronizar, ValidarDadosObrigatoriosFornecedor obrigatorios,
                   ValidarFormatoFornecedor formato, ValidarCnpj cnpjValido, ValidarCnpjUnico cnpjUnico, DefinirStatusInicial statusInicial,
                   ValidarTransicaoStatus transicao, ValidarMotivoStatus motivo,
                   ValidarFornecedorAtivoEntradaEstoque ativoEstoque,
                   GerarCodigoFornecedor gerarCodigo, RegistrarLogTransacao log) {
        this.fornecedorDAO = fornecedorDAO;
        this.dominioDAO = dominioDAO;
        this.historicoDAO = historicoDAO;
        this.usuario = usuario;

        // Catálogo de regras por operação: a ordem da lista é a ordem de execução.
        antes.put(Operacao.SALVAR, List.of(padronizar, obrigatorios, formato, cnpjValido, cnpjUnico, statusInicial));
        antes.put(Operacao.ALTERAR, List.of(padronizar, obrigatorios, formato, cnpjValido, cnpjUnico));
        antes.put(Operacao.INATIVAR, List.of(transicao, motivo));
        antes.put(Operacao.ATIVAR, List.of(transicao, motivo));
        antes.put(Operacao.ENTRADA_ESTOQUE, List.of(ativoEstoque));

        depois.put(Operacao.SALVAR, List.of(gerarCodigo, log));
        depois.put(Operacao.ALTERAR, List.of(log));
        depois.put(Operacao.INATIVAR, List.of(log));
        depois.put(Operacao.ATIVAR, List.of(log));
    }

    @Override
    @Transactional
    public Fornecedor salvar(Fornecedor f) {
        f.setId(null);
        f.setCodigo(null);
        executar(antes, Operacao.SALVAR, f);
        Fornecedor salvo = fornecedorDAO.salvar(f);
        executar(depois, Operacao.SALVAR, salvo);
        return salvo;
    }

    @Override
    @Transactional
    public Fornecedor alterar(Long id, Fornecedor novo) {
        Fornecedor atual = carregar(id);
        novo.setId(id);
        executar(antes, Operacao.ALTERAR, novo);

        // código e status não mudam na alteração (A3.1 / P8.2)
        atual.setRazaoSocial(novo.getRazaoSocial());
        atual.setNomeFantasia(novo.getNomeFantasia());
        atual.setCnpj(novo.getCnpj());
        atual.setEmail(novo.getEmail());
        atual.setTelefone(novo.getTelefone());
        atual.setEndereco(novo.getEndereco());

        Fornecedor salvo = fornecedorDAO.alterar(atual);
        executar(depois, Operacao.ALTERAR, salvo);
        return salvo;
    }

    @Override
    @Transactional
    public Fornecedor inativar(Long id, Long categoriaId, String justificativa) {
        return alterarStatus(id, StatusFornecedor.INATIVO, Operacao.INATIVAR, categoriaId, justificativa);
    }

    @Override
    @Transactional
    public Fornecedor ativar(Long id, Long categoriaId, String justificativa) {
        return alterarStatus(id, StatusFornecedor.ATIVO, Operacao.ATIVAR, categoriaId, justificativa);
    }

    private Fornecedor alterarStatus(Long id, StatusFornecedor novoStatus, Operacao operacao,
                                     Long categoriaId, String justificativa) {
        Fornecedor f = carregar(id);
        FornecedorStatusHistorico h = new FornecedorStatusHistorico();
        h.setFornecedor(f);
        h.setStatus(novoStatus);
        h.setJustificativa(justificativa);
        h.setCategoria(categoriaId == null ? null : dominioDAO.buscar(CategoriaMotivo.class, categoriaId).orElse(null));
        executar(antes, operacao, h);

        f.setStatus(novoStatus);
        Fornecedor salvo = fornecedorDAO.alterar(f);
        h.setDataHora(LocalDateTime.now());
        h.setUsuario(usuario.nome());
        historicoDAO.salvar(h);
        executar(depois, operacao, salvo);
        return salvo;
    }

    @Override
    @Transactional(readOnly = true)
    public List<Fornecedor> consultar(FornecedorFiltro filtro) {
        return fornecedorDAO.consultar(filtro);
    }

    @Override
    @Transactional(readOnly = true)
    public Fornecedor visualizar(Long id) {
        return carregar(id);
    }

    @Override
    @Transactional(readOnly = true)
    public void validarEntradaEstoque(Long fornecedorId) {
        executar(antes, Operacao.ENTRADA_ESTOQUE, carregar(fornecedorId));
    }

    @Override
    @Transactional(readOnly = true)
    public Map<String, List<? extends EntidadeDominio>> dominios() {
        List<CategoriaMotivo> categorias = dominioDAO.listar(CategoriaMotivo.class);
        Map<String, List<? extends EntidadeDominio>> m = new LinkedHashMap<>();
        m.put("tiposTelefone", dominioDAO.listar(TipoTelefone.class));
        m.put("tiposLogradouro", dominioDAO.listar(TipoLogradouro.class));
        m.put("estados", dominioDAO.listar(Estado.class));
        m.put("paises", dominioDAO.listar(Pais.class));
        m.put("categoriasInativacao", categorias.stream().filter(c -> c.getTipo() == TipoMotivo.INATIVACAO).toList());
        m.put("categoriasAtivacao", categorias.stream().filter(c -> c.getTipo() == TipoMotivo.ATIVACAO).toList());
        return m;
    }

    private Fornecedor carregar(Long id) {
        return fornecedorDAO.buscarPorId(id)
                .orElseThrow(() -> new NaoEncontradoException("Fornecedor não encontrado."));
    }

    private void executar(Map<Operacao, List<IStrategy>> regras, Operacao operacao, EntidadeDominio entidade) {
        for (IStrategy regra : regras.getOrDefault(operacao, List.of())) {
            regra.processar(entidade, operacao);
        }
    }
}
