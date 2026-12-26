package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Responsável por receber e validar os dados
 * de cadastro dos acabamentos dos esmaltes.
 */
public class AcabamentoDTO {

    // Nome do acabamento
    @NotBlank(message = "Informe o nome do acabamento.")
    @Size(
            max = 50,
            message = "O nome do acabamento deve possuir no máximo 50 caracteres."
    )
    private String nomeAcabamento;

    // Descrição opcional do acabamento
    @Size(
            max = 255,
            message = "A descrição deve possuir no máximo 255 caracteres."
    )
    private String descricao;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getNomeAcabamento() {
        return nomeAcabamento;
    }

    public String getDescricao() {
        return descricao;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setNomeAcabamento(String nomeAcabamento) {
        this.nomeAcabamento = nomeAcabamento == null
                ? null : nomeAcabamento.trim();
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao == null || descricao.isBlank()
                ? null : descricao.trim();
    }
}