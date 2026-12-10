package br.fatec.ecommerce.util;

import java.util.List;
import java.util.stream.Stream;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/** Usuário autenticado na requisição atual (P3, log RNF0012 e histórico de status). */
@Component
public class UsuarioContexto {

    public String nome() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        return a == null ? "sistema" : a.getName();
    }

    /** Perfil a partir da autoridade ROLE_xxx (ex.: Administrador). */
    public String perfil() {
        return autoridades()
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring(5))
                .findFirst()
                .map(r -> r.charAt(0) + r.substring(1).toLowerCase())
                .orElse("");
    }

    /** Permissões FORNECEDOR_* do usuário. */
    public List<String> permissoes() {
        return autoridades().filter(a -> !a.startsWith("ROLE_")).sorted().toList();
    }

    private Stream<String> autoridades() {
        Authentication a = SecurityContextHolder.getContext().getAuthentication();
        if (a == null) return Stream.empty();
        return a.getAuthorities().stream().map(GrantedAuthority::getAuthority);
    }
}
