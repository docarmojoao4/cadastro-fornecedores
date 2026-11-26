package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.model.LogTransacao;
import org.springframework.stereotype.Repository;

@Repository
public class LogTransacaoDAO extends AbstractDAO<LogTransacao> {
    public LogTransacaoDAO() {
        super(LogTransacao.class);
    }
}
