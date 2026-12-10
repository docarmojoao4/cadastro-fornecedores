package br.fatec.ecommerce.strategy;

import br.fatec.ecommerce.model.Endereco;
import br.fatec.ecommerce.model.EntidadeDominio;
import br.fatec.ecommerce.model.Fornecedor;
import br.fatec.ecommerce.model.Operacao;
import br.fatec.ecommerce.model.Telefone;
import br.fatec.ecommerce.util.Cnpj;
import br.fatec.ecommerce.util.Mascara;
import org.springframework.stereotype.Component;

/** Tira máscaras e espaços antes das validações (CNPJ, DDD, telefone, CEP). */
@Component
public class PadronizarDadosFornecedor implements IStrategy {

    @Override
    public void processar(EntidadeDominio entidade, Operacao operacao) {
        Fornecedor f = (Fornecedor) entidade;
        f.setRazaoSocial(limpar(f.getRazaoSocial()));
        f.setNomeFantasia(limpar(f.getNomeFantasia()));
        f.setEmail(limpar(f.getEmail()));
        f.setCnpj(Cnpj.normalizar(f.getCnpj()));

        Telefone t = f.getTelefone();
        if (t != null) {
            t.setDdd(digitos(t.getDdd()));
            t.setNumero(digitos(t.getNumero()));
        }
        Endereco e = f.getEndereco();
        if (e != null) {
            e.setLogradouro(limpar(e.getLogradouro()));
            e.setNumero(limpar(e.getNumero()));
            e.setComplemento(limpar(e.getComplemento()));
            e.setBairro(limpar(e.getBairro()));
            e.setCidade(limpar(e.getCidade()));
            e.setCep(digitos(e.getCep()));
        }
    }

    private static String limpar(String s) {
        return s == null || s.isBlank() ? null : s.trim();
    }

    private static String digitos(String s) {
        return limpar(Mascara.somenteDigitos(s));
    }
}
