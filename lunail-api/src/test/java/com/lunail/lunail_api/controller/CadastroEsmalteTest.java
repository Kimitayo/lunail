package com.lunail.lunail_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.*;
import com.lunail.lunail_api.repository.*;
import com.lunail.lunail_api.service.EsmalteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados de cadastro de esmaltes.
 *
 * Utiliza o controller, o service e os DTOs reais.
 * Os cinco repositórios são simulados para evitar
 * alterações no banco de dados.
 */
class CadastroEsmalteTest {

    private MockMvc mockMvc;

    private EsmalteRepository esmalteRepository;
    private UsuarioRepository usuarioRepository;
    private MarcaRepository marcaRepository;
    private CorRepository corRepository;
    private AcabamentoRepository acabamentoRepository;

    // Responsável por converter objetos Java em JSON
    private final ObjectMapper objectMapper = new ObjectMapper();

    // Entidades fictícias utilizadas nos testes
    private Usuario usuario;
    private Marca marca;
    private Cor cor;
    private Acabamento acabamento;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Configura a conversão de datas para o formato ISO 8601
        objectMapper.registerModule(new JavaTimeModule());

        objectMapper.disable(
                SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
        );

        // Simula os repositórios
        esmalteRepository = mock(EsmalteRepository.class);
        usuarioRepository = mock(UsuarioRepository.class);
        marcaRepository = mock(MarcaRepository.class);
        corRepository = mock(CorRepository.class);
        acabamentoRepository = mock(AcabamentoRepository.class);

        // Cria o service real
        EsmalteService esmalteService = new EsmalteService(
                esmalteRepository,
                usuarioRepository,
                marcaRepository,
                corRepository,
                acabamentoRepository
        );

        // Cria o controller real
        EsmalteController esmalteController =
                new EsmalteController(esmalteService);

        // Configura as requisições HTTP simuladas
        mockMvc = MockMvcBuilders
                .standaloneSetup(esmalteController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(
                        new MappingJackson2HttpMessageConverter(objectMapper)
                )
                .build();

        // Cria os dados fictícios
        criarDadosTeste();
    }

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    /**
     * Cria as entidades necessárias para o cadastro
     * de um esmalte.
     */
    private void criarDadosTeste() {

        usuario = new Usuario(
                "Clara Teste",
                "teste@example.com",
                "hash_simulado"
        );

        marca = new Marca(
                "Risqué",
                TipoEsmalte.INDUSTRIAL
        );

        cor = new Cor(
                "Rosa",
                "#FF007F"
        );

        acabamento = new Acabamento(
                "Cremoso",
                "Acabamento uniforme."
        );
    }

    /**
     * Simula a existência dos registros relacionados
     * no banco de dados.
     */
    private void simularRegistrosExistentes() {

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.of(usuario));

        when(marcaRepository.findById(marca.getId()))
                .thenReturn(Optional.of(marca));

        when(corRepository.findById(cor.getId()))
                .thenReturn(Optional.of(cor));

        when(acabamentoRepository.findById(acabamento.getId()))
                .thenReturn(Optional.of(acabamento));
    }

    /**
     * Cria os dados de uma requisição válida.
     */
    private Map<String, Object> criarCadastroValido() {

        Map<String, Object> dados = new HashMap<>();

        dados.put("nome", "Rosa Teste");
        dados.put("marcaId", marca.getId());
        dados.put("dataAquisicao", "2026-12-26");
        dados.put("corId", cor.getId());
        dados.put("acabamentoId", acabamento.getId());
        dados.put("nivelEsmalte", "CHEIO");
        dados.put("usuarioId", usuario.getId());

        return dados;
    }

    // =====================================================
    // TESTES 01, 02 E 03 - CADASTRO COM NÍVEIS VÁLIDOS
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {"CHEIO", "MEDIO", "ACABANDO"})
    void deveCadastrarEsmalteComNivelValido(String nivel)
            throws Exception {

        simularRegistrosExistentes();

        // Simula o salvamento do esmalte
        when(esmalteRepository.save(any(Esmalte.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        Map<String, Object> dados = criarCadastroValido();

        dados.put("nivelEsmalte", nivel);

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Rosa Teste"))
                .andExpect(jsonPath("$.nivelEsmalte").value(nivel))
                .andExpect(jsonPath("$.dataAquisicao").value("2026-12-26"))
                .andExpect(jsonPath("$.favorito").value(false))
                .andExpect(jsonPath("$.preco").value(nullValue()))
                .andExpect(jsonPath("$.fotoPath").value(nullValue()))

                // Verifica os dados da marca
                .andExpect(jsonPath("$.marca.id")
                        .value(marca.getId()))
                .andExpect(jsonPath("$.marca.nome")
                        .value("Risqué"))

                // Verifica os dados da cor
                .andExpect(jsonPath("$.corPrincipal.id")
                        .value(cor.getId()))
                .andExpect(jsonPath("$.corPrincipal.nomeCor")
                        .value("Rosa"))
                .andExpect(jsonPath("$.corPrincipal.hexadecimal")
                        .value("#FF007F"))

                // Verifica os dados do acabamento
                .andExpect(jsonPath("$.acabamentoEsmalte.id")
                        .value(acabamento.getId()))
                .andExpect(jsonPath("$.acabamentoEsmalte.nomeAcabamento")
                        .value("Cremoso"))

                // Verifica a proteção dos dados da usuária
                .andExpect(jsonPath("$.usuarioId")
                        .value(usuario.getId()))
                .andExpect(jsonPath("$.usuario").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.senha").doesNotHaveJsonPath())
                .andExpect(jsonPath("$.email").doesNotHaveJsonPath());

        // Confirma que houve uma tentativa de salvamento
        verify(esmalteRepository, times(1))
                .save(any(Esmalte.class));
    }

    // =====================================================
    // TESTES 04 A 10 - CAMPOS OBRIGATÓRIOS
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "nome",
            "marcaId",
            "dataAquisicao",
            "corId",
            "acabamentoId",
            "nivelEsmalte",
            "usuarioId"
    })
    void deveRejeitarCampoObrigatorioAusente(String campo)
            throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        // Remove um campo diferente em cada execução
        dados.remove(campo);

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos." + campo).exists());

        // A validação deve ocorrer antes das consultas ao banco
        verifyNoInteractions(
                esmalteRepository,
                usuarioRepository,
                marcaRepository,
                corRepository,
                acabamentoRepository
        );
    }

    // =====================================================
    // TESTE 11 - NÍVEL INVÁLIDO
    // =====================================================

    @Test
    void deveRejeitarNivelInvalido() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        dados.put("nivelEsmalte", "VAZIO");

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nivelEsmalte")
                        .value("Nível inválido. Utilize CHEIO, MEDIO ou ACABANDO."));

        verifyNoInteractions(
                esmalteRepository,
                usuarioRepository,
                marcaRepository,
                corRepository,
                acabamentoRepository
        );
    }

    // =====================================================
    // TESTE 12 - NOME ACIMA DO LIMITE
    // =====================================================

    @Test
    void deveRejeitarNomeAcimaDe100Caracteres() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        dados.put("nome", "A".repeat(101));

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nome")
                        .value("O nome do esmalte deve possuir no máximo 100 caracteres."));

        verifyNoInteractions(
                esmalteRepository,
                usuarioRepository,
                marcaRepository,
                corRepository,
                acabamentoRepository
        );
    }

    // =====================================================
    // TESTE 13 - USUÁRIA INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarUsuarioInexistente() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem")
                        .value("Usuária não encontrada."));

        verify(esmalteRepository, never())
                .save(any(Esmalte.class));
    }

    // =====================================================
    // TESTE 14 - MARCA INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarMarcaInexistente() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.of(usuario));

        when(marcaRepository.findById(marca.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem")
                        .value("Marca não encontrada."));

        verify(esmalteRepository, never())
                .save(any(Esmalte.class));
    }

    // =====================================================
    // TESTE 15 - COR INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarCorInexistente() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.of(usuario));

        when(marcaRepository.findById(marca.getId()))
                .thenReturn(Optional.of(marca));

        when(corRepository.findById(cor.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem")
                        .value("Cor não encontrada."));

        verify(esmalteRepository, never())
                .save(any(Esmalte.class));
    }

    // =====================================================
    // TESTE 16 - ACABAMENTO INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarAcabamentoInexistente() throws Exception {

        Map<String, Object> dados = criarCadastroValido();

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.of(usuario));

        when(marcaRepository.findById(marca.getId()))
                .thenReturn(Optional.of(marca));

        when(corRepository.findById(cor.getId()))
                .thenReturn(Optional.of(cor));

        when(acabamentoRepository.findById(acabamento.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(post("/esmaltes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dados)))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem")
                        .value("Acabamento não encontrado."));

        verify(esmalteRepository, never())
                .save(any(Esmalte.class));
    }
}