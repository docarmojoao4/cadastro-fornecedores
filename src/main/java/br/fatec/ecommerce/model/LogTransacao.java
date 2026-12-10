package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/** RNF0012: data, hora, usuário e dados alterados de cada transação. */
@Entity
@Table(name = "log_transacao",
        indexes = @Index(name = "idx_log_entidade", columnList = "entidade, entidade_id, data_hora"))
@Getter
@Setter
public class LogTransacao extends EntidadeDominio {
    @Column(nullable = false, length = 60)
    private String entidade;

    @Column(name = "entidade_id")
    private Long entidadeId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Operacao operacao;

    @Column(nullable = false, length = 60)
    private String usuario;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(name = "dados_alterados", columnDefinition = "TEXT")
    private String dadosAlterados;
}
