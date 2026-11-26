package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/** Telefone composto por tipo, DDD e número (RN0081). */
@Embeddable
@Getter
@Setter
public class Telefone {
    @ManyToOne
    @JoinColumn(name = "tipo_telefone_id", nullable = false)
    private TipoTelefone tipoTelefone;

    @Column(name = "telefone_ddd", nullable = false, length = 2)
    private String ddd;

    @Column(name = "telefone_numero", nullable = false, length = 9)
    private String numero;
}
