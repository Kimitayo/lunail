package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.repository.UsuarioRepository;
import com.lunail.lunail_api.service.UsuarioService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados de autenticação das usuárias.
 *
 * Utiliza o controller, o service e o algoritmo
 * de verificação de senhas reais.
 * Apenas o repositório é simulado.
 */
class LoginTest {

    private MockMvc mockMvc;
    private UsuarioRepository usuarioRepository;

    // Dados fictícios utilizados nos testes
    private static final String EMAIL = "teste@example.com";
    private static final String SENHA = "Teste123456";

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Simula o repositório de usuárias
        usuarioRepository = mock(UsuarioRepository.class);

        // Cria o service real
        UsuarioService usuarioService =
                new UsuarioService(usuarioRepository);

        // Cria o controller real
        UsuarioController usuarioController =
                new UsuarioController(usuarioService);

        // Configura as requisições HTTP simuladas
        mockMvc = MockMvcBuilders
                .standaloneSetup(usuarioController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Cria uma usuária fictícia com a senha
     * protegida pelo BCrypt.
     */
    private Usuario criarUsuarioTeste() {

        BCryptPasswordEncoder encoder =
                new BCryptPasswordEncoder();

        return new Usuario(
                "Clara Teste",
                EMAIL,
                encoder.encode(SENHA)
        );
    }

    // =====================================================
    // TESTE 01 - LOGIN VÁLIDO
    // =====================================================

    @Test
    void deveRealizarLoginComSucesso() throws Exception {

        Usuario usuario = criarUsuarioTeste();

        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(usuario));

        String json = """
                {
                    "email": "teste@example.com",
                    "senha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(usuario.getId()))
                .andExpect(jsonPath("$.nomeCompleto").value("Clara Teste"))
                .andExpect(jsonPath("$.email").value(EMAIL))
                .andExpect(jsonPath("$.dataCadastro").exists())
                .andExpect(jsonPath("$.senha").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.confirmarSenha").doesNotHaveJsonPath());

        // Verifica se o e-mail foi consultado
        verify(usuarioRepository, times(1))
                .findByEmail(EMAIL);

        // Login não deve cadastrar uma nova usuária
        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    // =====================================================
    // TESTE 02 - CAMPOS VAZIOS
    // =====================================================

    @Test
    void deveRejeitarCamposVazios() throws Exception {

        String json = """
                {
                    "email": "",
                    "senha": ""
                }
                """;

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.email")
                        .value("Informe o e-mail."))
                .andExpect(jsonPath("$.campos.senha")
                        .value("Informe a senha."));

        // A validação deve impedir a consulta ao banco
        verifyNoInteractions(usuarioRepository);
    }

    // =====================================================
    // TESTE 03 - E-MAIL INVÁLIDO
    // =====================================================

    @Test
    void deveRejeitarEmailInvalido() throws Exception {

        String json = """
                {
                    "email": "email-invalido",
                    "senha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.email")
                        .value("Informe um e-mail válido."));

        verifyNoInteractions(usuarioRepository);
    }

    // =====================================================
    // TESTE 04 - SENHA INCORRETA
    // =====================================================

    @Test
    void deveRejeitarSenhaIncorreta() throws Exception {

        Usuario usuario = criarUsuarioTeste();

        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(usuario));

        String json = """
                {
                    "email": "teste@example.com",
                    "senha": "SenhaIncorreta123"
                }
                """;

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem")
                        .value("E-mail ou senha incorretos."))
                .andExpect(jsonPath("$.senha").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.email").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.id").doesNotHaveJsonPath());

        verify(usuarioRepository, times(1))
                .findByEmail(EMAIL);

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }

    // =====================================================
    // TESTE 05 - USUÁRIA INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarUsuarioInexistente() throws Exception {

        // Simula um e-mail inexistente no banco
        when(usuarioRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        String json = """
                {
                    "email": "teste@example.com",
                    "senha": "Teste123456"
                }
                """;

        mockMvc.perform(post("/usuarios/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.mensagem")
                        .value("E-mail ou senha incorretos."))
                .andExpect(jsonPath("$.senha").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.email").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.id").doesNotHaveJsonPath());

        verify(usuarioRepository, times(1))
                .findByEmail(EMAIL);

        verify(usuarioRepository, never())
                .save(any(Usuario.class));
    }
}