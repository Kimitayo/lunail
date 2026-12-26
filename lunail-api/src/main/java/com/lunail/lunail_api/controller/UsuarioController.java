package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.CadastroDTO;
import com.lunail.lunail_api.dto.LoginDTO;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.service.UsuarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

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

    // Cadastro de uma nova usuária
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
    public Usuario cadastrar(@RequestBody CadastroDTO dto) {
        return usuarioService.cadastrar(
                dto.getNomeCompleto(),
                dto.getEmail(),
                dto.getSenha(),
                dto.getConfirmarSenha()
        );
    }

    // Login da usuária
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
    public Usuario login(@RequestBody LoginDTO dto) {
        return usuarioService.login(
                dto.getEmail(),
                dto.getSenha()
        );
    }
}