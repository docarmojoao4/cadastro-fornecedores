package br.fatec.ecommerce.controller;

/** Corpo das requisições de inativação e ativação. */
public record AlteracaoStatusRequest(Long categoriaId, String justificativa) {}
