package com.lunail.lunail_api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.util.Locale;

/**
 * Responsável por receber e validar os dados
 * de cadastro dos esmaltes da coleção.
 */
public class EsmalteDTO {

    // Nome do esmalte
    @NotBlank(message = "Informe o nome do esmalte.")
    @Size(
            max = 100,
            message = "O nome do esmalte deve possuir no máximo 100 caracteres."
    )
    private String nome;

    // Identificador da marca
    @NotBlank(message = "Informe a marca do esmalte.")
    private String marcaId;

    // Data de aquisição do esmalte
    @NotNull(message = "Informe a data de aquisição.")
    private LocalDate dataAquisicao;

    // Identificador da cor principal
    @NotBlank(message = "Informe a cor do esmalte.")
    private String corId;

    // Identificador do acabamento
    @NotBlank(message = "Informe o acabamento do esmalte.")
    private String acabamentoId;

    // Nível de conteúdo disponível no frasco
    @NotBlank(message = "Informe o nível do esmalte.")
    @Pattern(
            regexp = "^(CHEIO|MEDIO|ACABANDO)$",
            message = "Nível inválido. Utilize CHEIO, MEDIO ou ACABANDO."
    )
    private String nivelEsmalte;

    // Identificador da usuária
    @NotBlank(message = "Informe o identificador da usuária.")
    private String usuarioId;

    // =====================================================
    // GETTERS
    // =====================================================

    public String getNome() {
        return nome;
    }

    public String getMarcaId() {
        return marcaId;
    }

    public LocalDate getDataAquisicao() {
        return dataAquisicao;
    }

    public String getCorId() {
        return corId;
    }

    public String getAcabamentoId() {
        return acabamentoId;
    }

    public String getNivelEsmalte() {
        return nivelEsmalte;
    }

    public String getUsuarioId() {
        return usuarioId;
    }

    // =====================================================
    // SETTERS
    // =====================================================

    public void setNome(String nome) {
        this.nome = nome == null
                ? null : nome.trim();
    }

    public void setMarcaId(String marcaId) {
        this.marcaId = marcaId == null
                ? null : marcaId.trim();
    }

    public void setDataAquisicao(LocalDate dataAquisicao) {
        this.dataAquisicao = dataAquisicao;
    }

    public void setCorId(String corId) {
        this.corId = corId == null
                ? null : corId.trim();
    }

    public void setAcabamentoId(String acabamentoId) {
        this.acabamentoId = acabamentoId == null
                ? null : acabamentoId.trim();
    }

    public void setNivelEsmalte(String nivelEsmalte) {
        this.nivelEsmalte = nivelEsmalte == null
                ? null : nivelEsmalte.trim().toUpperCase(Locale.ROOT);
    }

    public void setUsuarioId(String usuarioId) {
        this.usuarioId = usuarioId == null
                ? null : usuarioId.trim();
    }
}