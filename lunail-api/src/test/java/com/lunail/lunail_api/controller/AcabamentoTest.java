package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.Acabamento;
import com.lunail.lunail_api.repository.AcabamentoRepository;
import com.lunail.lunail_api.service.AcabamentoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.nullValue;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados de cadastro, validação
 * e listagem dos acabamentos dos esmaltes.
 *
 * Utiliza o controller e o service reais,
 * simulando apenas o acesso ao banco de dados.
 */
class AcabamentoTest {

    private MockMvc mockMvc;
    private AcabamentoRepository acabamentoRepository;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Simula o repositório de acabamentos
        acabamentoRepository = mock(AcabamentoRepository.class);

        // Cria o service real
        AcabamentoService acabamentoService =
                new AcabamentoService(acabamentoRepository);

        // Cria o controller real
        AcabamentoController acabamentoController =
                new AcabamentoController(acabamentoService);

        // Configura as requisições HTTP simuladas
        mockMvc = MockMvcBuilders
                .standaloneSetup(acabamentoController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Simula o salvamento de um acabamento no banco.
     */
    private void simularSalvamento() {

        when(acabamentoRepository.save(any(Acabamento.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    // =====================================================
    // TESTE 01 - CADASTRO VÁLIDO
    // =====================================================

    @Test
    void deveCadastrarAcabamentoComSucesso() throws Exception {

        simularSalvamento();

        String json = """
                {
                    "nomeAcabamento": "  Cremoso  ",
                    "descricao": "  Acabamento uniforme.  "
                }
                """;

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nomeAcabamento")
                        .value("Cremoso"))
                .andExpect(jsonPath("$.descricao")
                        .value("Acabamento uniforme."));

        verify(acabamentoRepository, times(1))
                .save(any(Acabamento.class));
    }

    // =====================================================
    // TESTE 02 - DESCRIÇÃO AUSENTE
    // =====================================================

    @Test
    void deveCadastrarAcabamentoSemDescricao() throws Exception {

        simularSalvamento();

        String json = """
                {
                    "nomeAcabamento": "Cintilante"
                }
                """;

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nomeAcabamento")
                        .value("Cintilante"))
                .andExpect(jsonPath("$.descricao")
                        .value(nullValue()));

        verify(acabamentoRepository, times(1))
                .save(any(Acabamento.class));
    }

    // =====================================================
    // TESTES 03 E 04 - DESCRIÇÃO VAZIA OU COM ESPAÇOS
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void deveConverterDescricaoVaziaParaNull(String descricao)
            throws Exception {

        simularSalvamento();

        String json = """
                {
                    "nomeAcabamento": "Holográfico",
                    "descricao": "%s"
                }
                """.formatted(descricao);

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomeAcabamento")
                        .value("Holográfico"))
                .andExpect(jsonPath("$.descricao")
                        .value(nullValue()));

        verify(acabamentoRepository, times(1))
                .save(any(Acabamento.class));
    }

    // =====================================================
    // TESTES 05 E 06 - NOME VAZIO OU COM ESPAÇOS
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {"", "   "})
    void deveRejeitarNomeVazio(String nome) throws Exception {

        String json = """
                {
                    "nomeAcabamento": "%s",
                    "descricao": "Descrição de teste."
                }
                """.formatted(nome);

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nomeAcabamento")
                        .value("Informe o nome do acabamento."));

        verifyNoInteractions(acabamentoRepository);
    }

    // =====================================================
    // TESTE 07 - NOME ACIMA DO LIMITE
    // =====================================================

    @Test
    void deveRejeitarNomeAcimaDe50Caracteres() throws Exception {

        // Gera um nome com 51 caracteres
        String nomeInvalido = "A".repeat(51);

        String json = """
                {
                    "nomeAcabamento": "%s",
                    "descricao": "Descrição de teste."
                }
                """.formatted(nomeInvalido);

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nomeAcabamento")
                        .value("O nome do acabamento deve possuir no máximo 50 caracteres."));

        verifyNoInteractions(acabamentoRepository);
    }

    // =====================================================
    // TESTE 08 - DESCRIÇÃO ACIMA DO LIMITE
    // =====================================================

    @Test
    void deveRejeitarDescricaoAcimaDe255Caracteres()
            throws Exception {

        // Gera uma descrição com 256 caracteres
        String descricaoInvalida = "A".repeat(256);

        String json = """
                {
                    "nomeAcabamento": "Cremoso",
                    "descricao": "%s"
                }
                """.formatted(descricaoInvalida);

        mockMvc.perform(post("/acabamentos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.descricao")
                        .value("A descrição deve possuir no máximo 255 caracteres."));

        verifyNoInteractions(acabamentoRepository);
    }

    // =====================================================
    // TESTE 09 - LISTAGEM DE ACABAMENTOS
    // =====================================================

    @Test
    void deveListarAcabamentosCadastrados() throws Exception {

        // Cria dois acabamentos fictícios
        Acabamento cremoso = new Acabamento(
                "Cremoso",
                "Acabamento uniforme."
        );

        Acabamento cintilante = new Acabamento(
                "Cintilante",
                null
        );

        // Simula os registros retornados pelo banco
        when(acabamentoRepository.findAll())
                .thenReturn(List.of(cremoso, cintilante));

        mockMvc.perform(get("/acabamentos"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id")
                        .value(cremoso.getId()))
                .andExpect(jsonPath("$[0].nomeAcabamento")
                        .value("Cremoso"))
                .andExpect(jsonPath("$[0].descricao")
                        .value("Acabamento uniforme."))

                .andExpect(jsonPath("$[1].id")
                        .value(cintilante.getId()))
                .andExpect(jsonPath("$[1].nomeAcabamento")
                        .value("Cintilante"))
                .andExpect(jsonPath("$[1].descricao")
                        .value(nullValue()));

        verify(acabamentoRepository, times(1)).findAll();
    }

    // =====================================================
    // TESTE 10 - LISTAGEM VAZIA
    // =====================================================

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremAcabamentos()
            throws Exception {

        // Simula um banco sem acabamentos cadastrados
        when(acabamentoRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/acabamentos"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(acabamentoRepository, times(1)).findAll();
    }
}