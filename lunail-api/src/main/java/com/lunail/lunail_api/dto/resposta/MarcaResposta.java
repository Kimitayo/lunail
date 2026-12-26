package com.lunail.lunail_api.dto.resposta;

import com.lunail.lunail_api.model.Marca;
import com.lunail.lunail_api.model.TipoEsmalte;

/**
 * Responsável por definir os dados das marcas
 * que podem ser retornados pela API.
 */
public record MarcaResposta(

        String id,
        String nome,
        TipoEsmalte tipoEsmalte

) {

    // Converte a entidade Marca em um DTO de resposta
    public static MarcaResposta de(Marca marca) {

        return new MarcaResposta(
                marca.getId(),
                marca.getNome(),
                marca.getTipoEsmalte()
        );
    }
}