package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "estado")
@Getter
@Setter
public class Estado extends EntidadeDominio {
    @Column(nullable = false, length = 2)
    private String sigla;

    @Column(nullable = false, length = 40)
    private String nome;
}
