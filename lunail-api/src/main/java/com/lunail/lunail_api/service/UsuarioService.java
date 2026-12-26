package com.lunail.lunail_api.service;

import com.lunail.lunail_api.exception.CredenciaisInvalidasException;
import com.lunail.lunail_api.exception.DadosInvalidosException;
import com.lunail.lunail_api.exception.EmailJaCadastradoException;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.repository.UsuarioRepository;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Responsável pelas regras de negócio relacionadas
 * ao cadastro e ao login das usuárias.
 */
@Service
public class UsuarioService {

    // Comunicação com o banco de dados
    private final UsuarioRepository usuarioRepository;

    // Responsável por gerar e verificar o hash das senhas
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    // Injeção de dependência pelo construtor
    public UsuarioService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    /**
     * Realiza o cadastro de uma nova usuária.
     */
    public Usuario cadastrar(String nomeCompleto,
                             String email,
                             String senha,
                             String confirmarSenha) {

        // Verifica se os campos obrigatórios foram preenchidos
        if (nomeCompleto == null || nomeCompleto.isBlank() ||
                email == null || email.isBlank() ||
                senha == null || senha.isBlank() ||
                confirmarSenha == null || confirmarSenha.isBlank()) {

            throw new DadosInvalidosException(
                    "Preencha todos os campos obrigatórios."
            );
        }

        // Verifica se as senhas coincidem
        if (!senha.equals(confirmarSenha)) {
            throw new DadosInvalidosException(
                    "As senhas não coincidem."
            );
        }

        // Remove espaços desnecessários
        nomeCompleto = nomeCompleto.trim();
        email = email.trim();

        // Verifica se o e-mail já está cadastrado
        if (usuarioRepository.findByEmail(email).isPresent()) {
            throw new EmailJaCadastradoException();
        }

        // Cria a usuária com o hash da senha
        Usuario novoUsuario = new Usuario(
                nomeCompleto,
                email,
                encoder.encode(senha)
        );

        // Salva e retorna a usuária cadastrada
        return usuarioRepository.save(novoUsuario);
    }

    /**
     * Verifica as credenciais informadas durante o login.
     */
    public Usuario login(String email, String senha) {

        // Verifica o preenchimento dos campos obrigatórios
        if (email == null || email.isBlank() ||
                senha == null || senha.isBlank()) {

            throw new DadosInvalidosException(
                    "Informe o e-mail e a senha."
            );
        }

        // Busca a usuária pelo e-mail
        // Caso não exista, lança uma exceção
        Usuario usuario = usuarioRepository.findByEmail(email.trim())
                .orElseThrow(CredenciaisInvalidasException::new);

        // Compara a senha informada com o hash armazenado
        if (!encoder.matches(senha, usuario.getSenha())) {
            throw new CredenciaisInvalidasException();
        }

        // Retorna a usuária autenticada
        return usuario;
    }
}