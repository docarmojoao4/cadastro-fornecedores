package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.FornecedorStatusHistorico;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.StatusFornecedor;
import br.fatec.ecommerce.model.TipoMotivo;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** RN0084 (inativação) e RN0085 (ativação): categoria e justificativa obrigatórias. Fluxo de exceção E4. */
@Component
public class ValidarMotivoStatus implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        FornecedorStatusHistorico h = (FornecedorStatusHistorico) entidade;
        boolean inativando = h.getStatus() == StatusFornecedor.INATIVO;
        String acao = inativando ? "inativação" : "ativação";
        TipoMotivo esperado = inativando ? TipoMotivo.INATIVACAO : TipoMotivo.ATIVACAO;

        List<String> erros = new ArrayList<>();
        if (h.getCategoria() == null || h.getCategoria().getTipo() != esperado) {
            erros.add("Informe a categoria de " + acao + ".");
        }
        String justificativa = h.getJustificativa() == null ? "" : h.getJustificativa().trim();
        if (justificativa.isEmpty()) {
            erros.add("Informe a justificativa da " + acao + ".");
        } else if (justificativa.length() > 255) {
            erros.add("A justificativa deve ter no máximo 255 caracteres.");
        }
        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }
        h.setJustificativa(justificativa);
    }
}
