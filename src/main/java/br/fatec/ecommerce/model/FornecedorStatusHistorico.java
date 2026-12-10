package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/** Cada inativação/ativação, com categoria e justificativa (RN0084 / RN0085). */
@Entity
@Table(name = "fornecedor_status_historico",
        indexes = @Index(name = "idx_historico_fornecedor", columnList = "fornecedor_id, data_hora"))
@Getter
@Setter
public class FornecedorStatusHistorico extends EntidadeDominio {
    @ManyToOne(optional = false)
    @JoinColumn(name = "fornecedor_id")
    private Fornecedor fornecedor;

    /** Status para o qual o fornecedor passou. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusFornecedor status;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_id")
    private CategoriaMotivo categoria;

    @Column(nullable = false, length = 255)
    private String justificativa;

    @Column(name = "data_hora", nullable = false)
    private LocalDateTime dataHora;

    @Column(nullable = false, length = 60)
    private String usuario;
}
