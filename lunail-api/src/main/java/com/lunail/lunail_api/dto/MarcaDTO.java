package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Responsável por receber e validar os dados
 * de cadastro das marcas de esmaltes.
 */
public class MarcaDTO {

    // Nome da marca
    @NotBlank(message = "Informe o nome da marca.")
    @Size(
            max = 100,
            message = "O nome da marca deve possuir no máximo 100 caracteres."
    )
    private String nome;

    // Tipo de esmalte produzido pela marca
    @NotBlank(message = "Informe o tipo de esmalte da marca.")
    @Pattern(
            regexp = "^(ARTESANAL|INDUSTRIAL)$",
            message = "Tipo de esmalte inválido. Utilize ARTESANAL ou INDUSTRIAL."
    )
    private String tipo;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setNome(String nome) {
        this.nome = nome == null
                ? null : nome.trim();
    }

    public void setTipo(String tipo) {
        this.tipo = tipo == null
                ? null : tipo.trim().toUpperCase(Locale.ROOT);
    }
}