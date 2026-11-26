package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tipo_logradouro")
@Getter
@Setter
public class TipoLogradouro extends EntidadeDominio {
    @Column(nullable = false, length = 40)
    private String descricao;
}
