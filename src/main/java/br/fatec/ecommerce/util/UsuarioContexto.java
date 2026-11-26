package br.fatec.ecommerce.util;

import org.springframework.stereotype.Component;

/**
 * Usuário responsável pela operação (log RNF0012 e histórico de status).
 * A autenticação é pré-condição do caso de uso; enquanto o módulo de login não existe,
 * este componente devolve um administrador fixo. Basta trocar o corpo de nome()
 * (ex.: SecurityContextHolder) quando houver autenticação.
 */
@Component
public class UsuarioContexto {
    public String nome() {
        return "administrador";
    }
}
