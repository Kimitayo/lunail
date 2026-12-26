package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.EsmalteDTO;
import com.lunail.lunail_api.dto.resposta.EsmalteResposta;
import com.lunail.lunail_api.model.Esmalte;
import com.lunail.lunail_api.service.EsmalteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Responsável pelo gerenciamento da coleção
 * de esmaltes das usuárias do Lunail.
 */
@RestController
@RequestMapping("/esmaltes")
@Tag(
        name = "Esmaltes",
        description = "Gerenciamento da coleção de esmaltes"
)
public class EsmalteController {

    private final EsmalteService esmalteService;

    // Injeção de dependência pelo construtor
    public EsmalteController(EsmalteService esmalteService) {
        this.esmalteService = esmalteService;
    }

    // =====================================================
    // CADASTRO DE ESMALTE
    // =====================================================

    @Operation(
            summary = "Cadastrar esmalte",
            description = "Adiciona um esmalte à coleção da usuária. "
                    + "Os níveis permitidos são CHEIO, MEDIO e ACABANDO."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Esmalte cadastrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados obrigatórios ausentes ou inválidos",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuária, marca, cor ou acabamento não encontrado",
                    content = @Content
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EsmalteResposta cadastrar(
            @Valid @RequestBody EsmalteDTO dto) {

        // Realiza o cadastro do esmalte
        Esmalte esmalte = esmalteService.cadastrar(
                dto.getNome(),
                dto.getMarcaId(),
                dto.getDataAquisicao(),
                dto.getCorId(),
                dto.getAcabamentoId(),
                dto.getNivelEsmalte(),
                dto.getUsuarioId()
        );

        // Converte a entidade em DTO de resposta
        return EsmalteResposta.de(esmalte);
    }

    // =====================================================
    // LISTAGEM DA COLEÇÃO
    // =====================================================

    @Operation(
            summary = "Listar coleção",
            description = "Retorna todos os esmaltes da coleção de uma usuária."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Coleção consultada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador da usuária inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuária não encontrada",
                    content = @Content
            )
    })
    @GetMapping("/{usuarioId}")
    public List<EsmalteResposta> listarColecao(
            @PathVariable String usuarioId) {

        // Converte a coleção em uma lista de DTOs
        return esmalteService.listarColecao(usuarioId)
                .stream()
                .map(EsmalteResposta::de)
                .toList();
    }

    // =====================================================
    // LISTAGEM DE FAVORITOS
    // =====================================================

    @Operation(
            summary = "Listar favoritos",
            description = "Retorna os esmaltes favoritos da usuária."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Favoritos consultados com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador da usuária inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuária não encontrada",
                    content = @Content
            )
    })
    @GetMapping("/{usuarioId}/favoritos")
    public List<EsmalteResposta> listarFavoritos(
            @PathVariable String usuarioId) {

        // Converte os favoritos em uma lista de DTOs
        return esmalteService.listarFavoritos(usuarioId)
                .stream()
                .map(EsmalteResposta::de)
                .toList();
    }

    // =====================================================
    // FAVORITAR OU DESFAVORITAR ESMALTE
    // =====================================================

    @Operation(
            summary = "Alternar favorito",
            description = "Adiciona ou remove um esmalte dos favoritos."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Estado de favorito atualizado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Esmalte não encontrado",
                    content = @Content
            )
    })
    @PatchMapping("/{id}/favoritar")
    public EsmalteResposta favoritar(
            @PathVariable String id) {

        // Atualiza o estado de favorito
        Esmalte esmalte = esmalteService.favoritar(id);

        // Retorna os dados atualizados do esmalte
        return EsmalteResposta.de(esmalte);
    }

    // =====================================================
    // PESQUISA POR NOME
    // =====================================================

    @Operation(
            summary = "Buscar esmaltes por nome",
            description = "Pesquisa esmaltes pelo nome completo ou parcial, "
                    + "ignorando diferenças entre maiúsculas e minúsculas."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Pesquisa realizada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Nome de pesquisa ou identificador inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuária não encontrada",
                    content = @Content
            )
    })
    @GetMapping("/{usuarioId}/buscar")
    public List<EsmalteResposta> buscarPorNome(
            @PathVariable String usuarioId,
            @RequestParam String nome) {

        // Converte os resultados da pesquisa em DTOs
        return esmalteService.buscarPorNome(usuarioId, nome)
                .stream()
                .map(EsmalteResposta::de)
                .toList();
    }

    // =====================================================
    // FILTRO POR COR
    // =====================================================

    @Operation(
            summary = "Filtrar esmaltes por cor",
            description = "Retorna os esmaltes da coleção que possuem "
                    + "a cor principal selecionada."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Filtro aplicado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Identificador da usuária ou da cor inválido",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "404",
                    description = "Usuária ou cor não encontrada",
                    content = @Content
            )
    })
    @GetMapping("/{usuarioId}/filtrar/cor/{corId}")
    public List<EsmalteResposta> filtrarPorCor(
            @PathVariable String usuarioId,
            @PathVariable String corId) {

        // Converte os resultados do filtro em DTOs
        return esmalteService.filtrarPorCor(usuarioId, corId)
                .stream()
                .map(EsmalteResposta::de)
                .toList();
    }
}