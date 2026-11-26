package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.dao.LogTransacaoDAO;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.LogTransacao;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.util.UsuarioContexto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Component;

/** RNF0012: registra data, hora, usuário e os dados da entidade após cada operação. */
@Component
public class RegistrarLogTransacao implements IStrategy {

    private final LogTransacaoDAO logDAO;
    private final ObjectMapper mapper;
    private final UsuarioContexto usuario;

    public RegistrarLogTransacao(LogTransacaoDAO logDAO, ObjectMapper mapper, UsuarioContexto usuario) {
        this.logDAO = logDAO;
        this.mapper = mapper;
        this.usuario = usuario;
    }

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        LogTransacao log = new LogTransacao();
        log.setEntidade(entidade.getClass().getSimpleName());
        log.setEntidadeId(entidade.getId());
        log.setOperacao(operacao);
        log.setUsuario(usuario.nome());
        log.setDataHora(LocalDateTime.now());
        try {
            log.setDadosAlterados(mapper.writeValueAsString(entidade));
        } catch (JsonProcessingException ex) {
            log.setDadosAlterados(String.valueOf(entidade));
        }
        logDAO.salvar(log);
    }
}
