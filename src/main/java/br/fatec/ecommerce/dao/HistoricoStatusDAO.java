package br.fatec.ecommerce.dao;

import br.fatec.ecommerce.model.FornecedorStatusHistorico;
import org.springframework.stereotype.Repository;

@Repository
public class HistoricoStatusDAO extends AbstractDAO<FornecedorStatusHistorico> {
    public HistoricoStatusDAO() {
        super(FornecedorStatusHistorico.class);
    }
}
