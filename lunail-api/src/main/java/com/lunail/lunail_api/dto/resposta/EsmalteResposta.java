package com.lunail.lunail_api.dto.resposta;

import com.lunail.lunail_api.model.Esmalte;
import com.lunail.lunail_api.model.NivelEsmalte;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Responsável por definir os dados dos esmaltes
 * que podem ser retornados pela API.
 *
 * Utiliza DTOs de resposta para as entidades relacionadas
 * e retorna somente o identificador da usuária.
 */
public record EsmalteResposta(

        String id,
        String nome,
        String fotoPath,
        MarcaResposta marca,
        BigDecimal preco,
        LocalDate dataAquisicao,
        CorResposta corPrincipal,
        AcabamentoResposta acabamentoEsmalte,
        NivelEsmalte nivelEsmalte,
        String usuarioId,
        boolean favorito

) {

    // Converte a entidade Esmalte em um DTO de resposta
    public static EsmalteResposta de(Esmalte esmalte) {

        return new EsmalteResposta(
                esmalte.getId(),
                esmalte.getNome(),
                esmalte.getFotoPath(),
                MarcaResposta.de(esmalte.getMarca()),
                esmalte.getPreco(),
                esmalte.getDataAquisicao(),
                CorResposta.de(esmalte.getCorPrincipal()),
                AcabamentoResposta.de(esmalte.getAcabamentoEsmalte()),
                esmalte.getNivelEsmalte(),
                esmalte.getUsuario().getId(),
                esmalte.isFavorito()
        );
    }
}