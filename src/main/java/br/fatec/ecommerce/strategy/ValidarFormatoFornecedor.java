package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.exception.RegraNegocioException;
import br.fatec.ecommerce.model.Endereco;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.Telefone;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Formato e tamanho dos campos (limites dos protótipos do CDU01). Evita que o erro apareça
 * só como "violação de integridade" do banco. Roda depois de PadronizarDadosFornecedor.
 */
@Component
public class ValidarFormatoFornecedor implements IStrategy {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        List<String> erros = new ArrayList<>();

        limite(erros, "Razão Social", f.getRazaoSocial(), 100);
        limite(erros, "Nome Fantasia", f.getNomeFantasia(), 60);
        limite(erros, "CNPJ", f.getCnpj(), 14);
        limite(erros, "E-mail", f.getEmail(), 100);
        if (f.getEmail() != null && !EMAIL.matcher(f.getEmail()).matches()) {
            erros.add("E-mail em formato inválido.");
        }

        Telefone t = f.getTelefone();
        if (t != null) {
            if (!digitos(t.getDdd(), 2, 2)) erros.add("DDD deve ter 2 dígitos.");
            if (!digitos(t.getNumero(), 8, 9)) erros.add("Número do telefone deve ter 8 ou 9 dígitos.");
        }

        Endereco e = f.getEndereco();
        if (e != null) {
            limite(erros, "Logradouro", e.getLogradouro(), 100);
            limite(erros, "Número do endereço", e.getNumero(), 10);
            limite(erros, "Complemento", e.getComplemento(), 60);
            limite(erros, "Bairro", e.getBairro(), 60);
            limite(erros, "Cidade", e.getCidade(), 60);
            if (!digitos(e.getCep(), 8, 8)) erros.add("CEP deve ter 8 dígitos.");
        }

        if (!erros.isEmpty()) {
            throw new RegraNegocioException(erros);
        }
    }

    private static void limite(List<String> erros, String campo, String valor, int maximo) {
        if (valor != null && valor.length() > maximo) {
            erros.add(campo + " deve ter no máximo " + maximo + " caracteres.");
        }
    }

    private static boolean digitos(String valor, int minimo, int maximo) {
        return valor != null && valor.matches("\\d{" + minimo + "," + maximo + "}");
    }
}
