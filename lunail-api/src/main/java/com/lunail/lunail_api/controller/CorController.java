package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.CorDTO;
import com.lunail.lunail_api.dto.resposta.CorResposta;
import com.lunail.lunail_api.model.Cor;
import com.lunail.lunail_api.service.CorService;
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
 * Responsável pelos endpoints de cadastro
 * e listagem das cores dos esmaltes.
 */
@RestController
@RequestMapping("/cores")
@Tag(
        name = "Cores",
        description = "Gerenciamento das cores dos esmaltes"
)
public class CorController {

    private final CorService corService;

    // Injeção de dependência pelo construtor
    public CorController(CorService corService) {
        this.corService = corService;
    }

    // =====================================================
    // CADASTRO DE COR
    // =====================================================

    @Operation(
            summary = "Cadastrar cor",
            description = "Cadastra uma cor com nome e código hexadecimal no formato #RRGGBB."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Cor cadastrada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Nome da cor ou código hexadecimal inválido",
                    content = @Content
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CorResposta cadastrar(
            @Valid @RequestBody CorDTO dto) {

        // Realiza o cadastro da cor
        Cor cor = corService.cadastrar(
                dto.getNomeCor(),
                dto.getHexadecimal()
        );

        // Converte a entidade em DTO de resposta
        return CorResposta.de(cor);
    }

    // =====================================================
    // LISTAGEM DE CORES
    // =====================================================

    @Operation(
            summary = "Listar cores",
            description = "Retorna todas as cores cadastradas no sistema."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Cores consultadas com sucesso"
    )
    @GetMapping
    public List<CorResposta> listar() {

        // Converte cada entidade da lista em um DTO de resposta
        return corService.listar()
                .stream()
                .map(CorResposta::de)
                .toList();
    }
}