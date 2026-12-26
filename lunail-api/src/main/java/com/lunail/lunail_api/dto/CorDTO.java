package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.util.Locale;

/**
 * Responsável por receber e validar os dados
 * de cadastro das cores dos esmaltes.
 */
public class CorDTO {

    // Nome da cor
    @NotBlank(message = "Informe o nome da cor.")
    @Size(
            max = 100,
            message = "O nome da cor deve possuir no máximo 100 caracteres."
    )
    private String nomeCor;

    // Código hexadecimal da cor
    @NotBlank(message = "Informe o código hexadecimal da cor.")
    @Pattern(
            regexp = "^#[0-9A-F]{6}$",
            message = "Código hexadecimal inválido. Utilize o formato #RRGGBB."
    )
    private String hexadecimal;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getNomeCor() {
        return nomeCor;
    }

    public String getHexadecimal() {
        return hexadecimal;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setNomeCor(String nomeCor) {
        this.nomeCor = nomeCor == null
                ? null : nomeCor.trim();
    }

    public void setHexadecimal(String hexadecimal) {
        this.hexadecimal = hexadecimal == null
                ? null : hexadecimal.trim().toUpperCase(Locale.ROOT);
    }
}