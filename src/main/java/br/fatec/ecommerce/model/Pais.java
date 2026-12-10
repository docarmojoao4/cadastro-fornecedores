package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "pais", uniqueConstraints = @UniqueConstraint(name = "uk_pais_nome", columnNames = "nome"))
@Getter
@Setter
public class Pais extends EntidadeDominio {
    @Column(nullable = false, length = 60)
    private String nome;
}
