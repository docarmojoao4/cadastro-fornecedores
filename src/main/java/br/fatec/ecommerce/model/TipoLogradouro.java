package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "tipo_logradouro", uniqueConstraints = @UniqueConstraint(name = "uk_tipo_logradouro_descricao", columnNames = "descricao"))
@Getter
@Setter
public class TipoLogradouro extends EntidadeDominio {
    @Column(nullable = false, length = 40)
    private String descricao;
}
