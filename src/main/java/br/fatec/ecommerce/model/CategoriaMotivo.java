package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** Categoria de inativação ou de ativação (RN0084 / RN0085), carregada como domínio (RNF0013). */
@Entity
@Table(name = "categoria_motivo")
@Getter
@Setter
public class CategoriaMotivo extends EntidadeDominio {
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 12)
    private TipoMotivo tipo;

    @Column(nullable = false, length = 80)
    private String descricao;
}
