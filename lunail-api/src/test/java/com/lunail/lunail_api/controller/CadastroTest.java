package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.repository.UsuarioRepository;
import com.lunail.lunail_api.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados do cadastro de usuárias.
 *
 * Utiliza o controller e o service reais,
 * simulando apenas o acesso ao banco de dados.
 */
class CadastroTest {

    private MockMvc mockMvc;
    private UsuarioRepository usuarioRepository;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Simula o repositório de usuárias
        usuarioRepository = mock(UsuarioRepository.class);

        // Cria o service com o repositório simulado
        UsuarioService usuarioService =
                new UsuarioService(usuarioRepository);

        // Cria o controller real
        UsuarioController usuarioController =
                new UsuarioController(usuarioService);

        // Configura a simulação das requisições HTTP
        mockMvc = MockMvcBuilders
                .standaloneSetup(usuarioController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // =====================================================
    // TESTE 01 - CADASTRO VÁLIDO
    // =====================================================

    @Test
    void deveCadastrarUsuarioComSucesso() throws Exception {

        // Simula um e-mail ainda não cadastrado
        when(usuarioRepository.findByEmail("teste@example.com"))
                .thenReturn(Optional.empty());

        // Simula o salvamento da usuária
        when(usuarioRepository.save(any(Usuario.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        String json = """
                {
                    "nomeCompleto": "Clara Teste",
                    "email": "teste@example.com",
                    "senha": "Teste123456",
                    "confirmarSenha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nomeCompleto").value("Clara Teste"))
                .andExpect(jsonPath("$.email").value("teste@example.com"))
                .andExpect(jsonPath("$.dataCadastro").exists())
                .andExpect(jsonPath("$.senha").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.confirmarSenha").doesNotHaveJsonPath());

        // Confirma que houve uma tentativa de salvamento
        verify(usuarioRepository, times(1))
                .save(any(Usuario.class));
    }

    // =====================================================
    // TESTE 02 - CAMPOS OBRIGATÓRIOS
    // =====================================================

    @Test
    void deveRejeitarCamposVazios() throws Exception {

        String json = """
                {
                    "nomeCompleto": "",
                    "email": "",
                    "senha": "",
                    "confirmarSenha": ""
                }
                """;

        mockMvc.perform(post("/usuarios/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nomeCompleto").exists())
                .andExpect(jsonPath("$.campos.email").exists())
                .andExpect(jsonPath("$.campos.senha").exists())
                .andExpect(jsonPath("$.campos.confirmarSenha").exists());

        // Confirma que o banco não foi consultado
        verifyNoInteractions(usuarioRepository);
    }

    // =====================================================
    // TESTE 03 - E-MAIL INVÁLIDO
    // =====================================================

    @Test
    void deveRejeitarEmailInvalido() throws Exception {

        String json = """
                {
                    "nomeCompleto": "Clara Teste",
                    "email": "email-invalido",
                    "senha": "Teste123456",
                    "confirmarSenha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.email")
                        .value("Informe um e-mail válido."));

        verifyNoInteractions(usuarioRepository);
    }

    // =====================================================
    // TESTE 04 - SENHAS DIFERENTES
    // =====================================================

    @Test
    void deveRejeitarSenhasDiferentes() throws Exception {

        String json = """
                {
                    "nomeCompleto": "Clara Teste",
                    "email": "teste@example.com",
                    "senha": "Teste123456",
                    "confirmarSenha": "Teste654321"
                }
                """;

        mockMvc.perform(post("/usuarios/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.mensagem")
                        .value("As senhas não coincidem."));

        verifyNoInteractions(usuarioRepository);
    }

    // =====================================================
    // TESTE 05 - E-MAIL JÁ CADASTRADO
    // =====================================================

    @Test
    void deveRejeitarEmailJaCadastrado() throws Exception {

        // Simula uma usuária já existente no banco
        Usuario usuarioExistente = new Usuario(
                "Clara Teste",
                "teste@example.com",
                "hash_simulado"
        );

        when(usuarioRepository.findByEmail("teste@example.com"))
                .thenReturn(Optional.of(usuarioExistente));

        String json = """
                {
                    "nomeCompleto": "Clara Teste",
                    "email": "teste@example.com",
                    "senha": "Teste123456",
                    "confirmarSenha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/cadastrar")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.mensagem")
                        .value("Este e-mail já está cadastrado."));

        // Confirma que não tentou cadastrar novamente
        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }
}