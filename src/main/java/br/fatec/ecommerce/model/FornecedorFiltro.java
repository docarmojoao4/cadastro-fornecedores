package br.fatec.ecommerce.model;

import lombok.Getter;
import lombok.Setter;

/** Parâmetros da consulta (RF0085): todos opcionais, combinados ou isolados. status nulo = Todos. */
@Getter
@Setter
public class FornecedorFiltro {
    private String codigo;
    private String razaoSocial;
    private String nomeFantasia;
    private String cnpj;
    private String cidade;
    private Long estadoId;
    private StatusFornecedor status;
}
