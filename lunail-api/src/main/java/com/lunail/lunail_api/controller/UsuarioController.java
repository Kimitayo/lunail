package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.dto.CadastroDTO;
import com.lunail.lunail_api.dto.LoginDTO;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.service.UsuarioService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService usuarioService;

    // Injeção de dependência pelo construtor
    public UsuarioController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    // Cadastra uma nova usuária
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

    // Realiza o login da usuária
    @PostMapping("/login")
    public Usuario login(@RequestBody LoginDTO dto) {
        return usuarioService.login(
                dto.getEmail(),
                dto.getSenha()
        );
    }
}