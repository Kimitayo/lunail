package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * Responsável por receber e validar os dados
 * de cadastro de uma nova usuária.
 */
public class CadastroDTO {

    // Nome completo da usuária
    @NotBlank(message = "Informe o nome completo.")
    @Size(
            max = 100,
            message = "O nome completo deve possuir no máximo 100 caracteres."
    )
    private String nomeCompleto;

    // E-mail utilizado para acesso ao sistema
    @NotBlank(message = "Informe o e-mail.")
    @Email(message = "Informe um e-mail válido.")
    @Size(
            max = 100,
            message = "O e-mail deve possuir no máximo 100 caracteres."
    )
    private String email;

    // Senha de acesso
    @NotBlank(message = "Informe a senha.")
    private String senha;

    // Confirmação da senha
    @NotBlank(message = "Confirme a senha.")
    private String confirmarSenha;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getNomeCompleto() {
        return nomeCompleto;
    }

    public String getEmail() {
        return email;
    }

    public String getSenha() {
        return senha;
    }

    public String getConfirmarSenha() {
        return confirmarSenha;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setNomeCompleto(String nomeCompleto) {
        this.nomeCompleto = nomeCompleto == null
                ? null : nomeCompleto.trim();
    }

    public void setEmail(String email) {
        this.email = email == null
                ? null : email.trim();
    }

    public void setSenha(String senha) {
        this.senha = senha;
    }

    public void setConfirmarSenha(String confirmarSenha) {
        this.confirmarSenha = confirmarSenha;
    }
}