package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Responsável por receber e validar os dados
 * de autenticação da usuária.
 */
public class LoginDTO {

    // E-mail utilizado para acessar o sistema
    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(
            max = 100,
            message = "O e-mail deve possuir no máximo 100 caracteres."
    )
    private String email;

    // Senha de acesso da usuária
    @NotBlank(message = "Informe a senha.")
    private String senha;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setEmail(String email) {
        this.email = email == null
                ? null : email.trim();
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }
}