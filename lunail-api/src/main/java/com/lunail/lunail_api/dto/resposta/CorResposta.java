package com.lunail.lunail_api.dto.resposta;

import com.lunail.lunail_api.model.Cor;

/**
 * Responsável por definir os dados das cores
 * que podem ser retornados pela API.
 */
public record CorResposta(

        String id,
        String nomeCor,
        String hexadecimal

) {

    // Converte a entidade Cor em um DTO de resposta
    public static CorResposta de(Cor cor) {

        return new CorResposta(
                cor.getId(),
                cor.getNomeCor(),
                cor.getHexadecimal()
        );
    }
}