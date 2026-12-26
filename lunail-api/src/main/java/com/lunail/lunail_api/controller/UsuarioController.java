package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.CadastroDTO;
import com.lunail.lunail_api.dto.LoginDTO;
import com.lunail.lunail_api.dto.resposta.UsuarioResposta;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * Responsável pelos endpoints de cadastro
 * e autenticação das usuárias do Lunail.
 */
@RestController
@RequestMapping("/usuarios")
@Tag(
        name = "Usuários",
        description = "Cadastro e autenticação de usuários"
)
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Injeção de dependência pelo construtor
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // =====================================================
    // CADASTRO DE USUÁRIA
    // =====================================================

    @Operation(
            summary = "Cadastrar usuário",
            description = "Realiza o cadastro de uma nova conta no Lunail."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "201",
                    description = "Usuário cadastrado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados inválidos ou senhas diferentes",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "409",
                    description = "E-mail já cadastrado",
                    content = @Content
            )
    })
    @PostMapping("/cadastrar")
    @ResponseStatus(HttpStatus.CREATED)
    public UsuarioResposta cadastrar(
            @Valid @RequestBody CadastroDTO dto) {

        // Realiza o cadastro da usuária
        Usuario usuario = usuarioService.cadastrar(
                dto.getNomeCompleto(),
                dto.getEmail(),
                dto.getSenha(),
                dto.getConfirmarSenha()
        );

        // Converte a entidade em DTO de resposta
        return UsuarioResposta.de(usuario);
    }

    // =====================================================
    // LOGIN DA USUÁRIA
    // =====================================================

    @Operation(
            summary = "Realizar login",
            description = "Verifica as credenciais de acesso ao Lunail."
    )
    @ApiResponses(value = {
            @ApiResponse(
                    responseCode = "200",
                    description = "Login realizado com sucesso"
            ),
            @ApiResponse(
                    responseCode = "400",
                    description = "Dados de entrada inválidos",
                    content = @Content
            ),
            @ApiResponse(
                    responseCode = "401",
                    description = "E-mail ou senha incorretos",
                    content = @Content
            )
    })
    @PostMapping("/login")
    public UsuarioResposta login(
            @Valid @RequestBody LoginDTO dto) {

        // Verifica as credenciais da usuária
        Usuario usuario = usuarioService.login(
                dto.getEmail(),
                dto.getSenha()
        );

        // Converte a entidade em DTO de resposta
        return UsuarioResposta.de(usuario);
    }
}