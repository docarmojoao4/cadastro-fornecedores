package br.fatec.ecommerce.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.Setter;

/** Endereço do fornecedor (RN0082): complemento é o único campo opcional. */
@Embeddable
@Getter
@Setter
public class Endereco {
    @ManyToOne
    @JoinColumn(name = "tipo_logradouro_id", nullable = false)
    private TipoLogradouro tipoLogradouro;

    @Column(name = "logradouro", nullable = false, length = 100)
    private String logradouro;

    @Column(name = "endereco_numero", nullable = false, length = 10)
    private String numero;

    @Column(name = "complemento", length = 60)
    private String complemento;

    @Column(name = "bairro", nullable = false, length = 60)
    private String bairro;

    @Column(name = "cep", nullable = false, length = 8)
    private String cep;

    @Column(name = "cidade", nullable = false, length = 60)
    private String cidade;

    @ManyToOne
    @JoinColumn(name = "estado_id", nullable = false)
    private Estado estado;

    @ManyToOne
    @JoinColumn(name = "pais_id", nullable = false)
    private Pais pais;
}
