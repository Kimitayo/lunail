package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.CorDTO;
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
    public Cor cadastrar(@Valid @RequestBody CorDTO dto) {

        return corService.cadastrar(
                dto.getNomeCor(),
                dto.getHexadecimal()
        );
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
    public List<Cor> listar() {
        return corService.listar();
    }
}