package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "fornecedor",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_fornecedor_cnpj", columnNames = "cnpj"),
                @UniqueConstraint(name = "uk_fornecedor_codigo", columnNames = "codigo")},
        indexes = {
                @Index(name = "idx_fornecedor_razao_social", columnList = "razao_social"),
                @Index(name = "idx_fornecedor_nome_fantasia", columnList = "nome_fantasia"),
                @Index(name = "idx_fornecedor_cidade", columnList = "cidade"),
                @Index(name = "idx_fornecedor_status", columnList = "status")})
@Getter
@Setter
public class Fornecedor extends EntidadeDominio {

    /** RNF0081: código único gerado pelo sistema. */
    @Column(length = 10)
    private String codigo;

    @Column(name = "razao_social", nullable = false, length = 100)
    private String razaoSocial;

    @Column(name = "nome_fantasia", nullable = false, length = 60)
    private String nomeFantasia;

    /** Guardado sem máscara (RN0083: único, independentemente do status). */
    @Column(nullable = false, length = 14)
    private String cnpj;

    @Column(nullable = false, length = 100)
    private String email;

    @Embedded
    private Telefone telefone;

    @Embedded
    private Endereco endereco;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private StatusFornecedor status;
}
