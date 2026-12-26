package com.lunail.lunail_api.dto.resposta;

import com.lunail.lunail_api.model.Usuario;

import java.time.LocalDate;

/**
 * Responsável por definir os dados da usuária
 * que podem ser retornados pela API.
 *
 * Não expõe a senha ou seu hash.
 */
public record UsuarioResposta(

        String id,
        String nomeCompleto,
        String email,
        LocalDate dataCadastro

) {

    // Converte a entidade Usuario em um DTO de resposta
    public static UsuarioResposta de(Usuario usuario) {

        return new UsuarioResposta(
                usuario.getId(),
                usuario.getNomeCompleto(),
                usuario.getEmail(),
                usuario.getDataCadastro()
        );
    }
}