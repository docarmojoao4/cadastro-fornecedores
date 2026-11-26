package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.Endereco;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.Telefone;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

/** RN0081 (dados obrigatórios) e RN0082 (composição do endereço). Fluxo de exceção E1. */
@Component
public class ValidarDadosObrigatoriosFornecedor implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        List<String> faltando = new ArrayList<>();

        if (vazio(f.getRazaoSocial())) faltando.add("Razão Social");
        if (vazio(f.getNomeFantasia())) faltando.add("Nome Fantasia");
        if (vazio(f.getCnpj())) faltando.add("CNPJ");
        if (vazio(f.getEmail())) faltando.add("E-mail");

        Telefone t = f.getTelefone();
        if (t == null || semId(t.getTipoTelefone())) faltando.add("Tipo de Telefone");
        if (t == null || vazio(t.getDdd())) faltando.add("DDD");
        if (t == null || vazio(t.getNumero())) faltando.add("Número do Telefone");

        Endereco e = f.getEndereco();
        if (e == null || semId(e.getTipoLogradouro())) faltando.add("Tipo de Logradouro");
        if (e == null || vazio(e.getLogradouro())) faltando.add("Logradouro");
        if (e == null || vazio(e.getNumero())) faltando.add("Número");
        if (e == null || vazio(e.getBairro())) faltando.add("Bairro");
        if (e == null || vazio(e.getCep())) faltando.add("CEP");
        if (e == null || vazio(e.getCidade())) faltando.add("Cidade");
        if (e == null || semId(e.getEstado())) faltando.add("Estado");
        if (e == null || semId(e.getPais())) faltando.add("País");

        if (!faltando.isEmpty()) {
            throw new RegraNegocioException("Preencha os campos obrigatórios: " + String.join(", ", faltando) + ".");
        }
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }

    private static boolean semId(EntidadeDominio d) {
        return d == null || d.getId() == null;
    }
}
