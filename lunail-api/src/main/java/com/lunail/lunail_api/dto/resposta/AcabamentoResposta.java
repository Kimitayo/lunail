package com.lunail.lunail_api.dto.resposta;

import com.lunail.lunail_api.model.Acabamento;

/**
 * Responsável por definir os dados dos acabamentos
 * que podem ser retornados pela API.
 */
public record AcabamentoResposta(

        String id,
        String nomeAcabamento,
        String descricao

) {

    // Converte a entidade Acabamento em um DTO de resposta
    public static AcabamentoResposta de(Acabamento acabamento) {

        return new AcabamentoResposta(
                acabamento.getId(),
                acabamento.getNomeAcabamento(),
                acabamento.getDescricao()
        );
    }
}