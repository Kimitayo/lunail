package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.MarcaDTO;
import com.lunail.lunail_api.dto.resposta.MarcaResposta;
import com.lunail.lunail_api.model.Marca;
import com.lunail.lunail_api.service.MarcaService;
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
 * e listagem das marcas de esmaltes.
 */
@RestController
@RequestMapping("/marcas")
@Tag(
        name = "Marcas",
        description = "Gerenciamento das marcas de esmaltes"
)
public class MarcaController {

    private final MarcaService marcaService;

    // Injeção de dependência pelo construtor
    public MarcaController(MarcaService marcaService) {
        this.marcaService = marcaService;
    }

    // =====================================================
    // CADASTRO DE MARCA
    // =====================================================

    @Operation(
            summary = "Cadastrar marca",
            description = "Cadastra uma marca de esmaltes do tipo ARTESANAL ou INDUSTRIAL."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Marca cadastrada com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Nome ou tipo de esmalte inválido",
                    content = @Content
            )
    })
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MarcaResposta cadastrar(
            @Valid @RequestBody MarcaDTO dto) {

        // Realiza o cadastro da marca
        Marca marca = marcaService.cadastrar(
                dto.getNome(),
                dto.getTipo()
        );

        // Converte a entidade em DTO de resposta
        return MarcaResposta.de(marca);
    }

    // =====================================================
    // LISTAGEM DE MARCAS
    // =====================================================

    @Operation(
            summary = "Listar marcas",
            description = "Retorna todas as marcas de esmaltes cadastradas."
    )
    @ApiResponse(
            responseCode = "200",
            description = "Marcas consultadas com sucesso"
    )
    @GetMapping
    public List<MarcaResposta> listar() {

        // Converte cada entidade da lista em um DTO de resposta
        return marcaService.listar()
                .stream()
                .map(MarcaResposta::de)
                .toList();
    }
}