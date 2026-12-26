package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.AcabamentoDTO;
import com.lunail.lunail_api.dto.resposta.AcabamentoResposta;
import com.lunail.lunail_api.model.Acabamento;
import com.lunail.lunail_api.service.AcabamentoService;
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
 * e listagem dos acabamentos dos esmaltes.
 */
@RestController
@RequestMapping("/acabamentos")
@Tag(
        name = "Acabamentos",
        description = "Gerenciamento dos acabamentos dos esmaltes"
)
public class AcabamentoController {

    private final AcabamentoService acabamentoService;

    // Injeção de dependência pelo construtor
    public AcabamentoController(AcabamentoService acabamentoService) {
        this.acabamentoService = acabamentoService;
    }

    // =====================================================
    // CADASTRO DE ACABAMENTO
    // =====================================================

    @Operation(
            summary = "Cadastrar acabamento",
            description = "Cadastra um acabamento com nome obrigatório de até "
                    + "50 caracteres e descrição opcional de até 255 caracteres."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Acabamento cadastrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Nome ou descrição do acabamento inválidos",
                    content = @Content
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AcabamentoResposta cadastrar(
            @Valid @RequestBody AcabamentoDTO dto) {

        // Realiza o cadastro do acabamento
        Acabamento acabamento = acabamentoService.cadastrar(
                dto.getNomeAcabamento(),
                dto.getDescricao()
        );

        // Converte a entidade em DTO de resposta
        return AcabamentoResposta.de(acabamento);
    }

    // =====================================================
    // LISTAGEM DE ACABAMENTOS
    // =====================================================

    @Operation(
            summary = "Listar acabamentos",
            description = "Retorna todos os acabamentos cadastrados no sistema."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Acabamentos consultados com sucesso"
    )
    @GetMapping
    public List<AcabamentoResposta> listar() {

        // Converte cada entidade da lista em um DTO de resposta
        return acabamentoService.listar()
                .stream()
                .map(AcabamentoResposta::de)
                .toList();
    }
}