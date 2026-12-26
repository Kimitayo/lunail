package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.Cor;
import com.lunail.lunail_api.repository.CorRepository;
import com.lunail.lunail_api.service.CorService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados de cadastro, validação
 * e listagem das cores dos esmaltes.
 *
 * Utiliza o controller e o service reais,
 * simulando apenas o acesso ao banco de dados.
 */
class CorTest {

    private MockMvc mockMvc;
    private CorRepository corRepository;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Simula o repositório de cores
        corRepository = mock(CorRepository.class);

        // Cria o service real
        CorService corService = new CorService(corRepository);

        // Cria o controller real
        CorController corController = new CorController(corService);

        // Configura as requisições HTTP simuladas
        mockMvc = MockMvcBuilders
                .standaloneSetup(corController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // =====================================================
    // TESTE 01 - CADASTRO VÁLIDO
    // =====================================================

    @Test
    void deveCadastrarCorComSucesso() throws Exception {

        // Simula o salvamento da cor
        when(corRepository.save(any(Cor.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        String json = """
                {
                    "nomeCor": "Vermelho",
                    "hexadecimal": "#FF0000"
                }
                """;

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nomeCor").value("Vermelho"))
                .andExpect(jsonPath("$.hexadecimal").value("#FF0000"));

        verify(corRepository, times(1))
                .save(any(Cor.class));
    }

    // =====================================================
    // TESTE 02 - PADRONIZAÇÃO DOS DADOS
    // =====================================================

    @Test
    void devePadronizarNomeEHexadecimal() throws Exception {

        when(corRepository.save(any(Cor.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        // Envia espaços extras e hexadecimal em minúsculas
        String json = """
                {
                    "nomeCor": "  Rosa  ",
                    "hexadecimal": "  #ff007f  "
                }
                """;

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomeCor").value("Rosa"))
                .andExpect(jsonPath("$.hexadecimal").value("#FF007F"));

        verify(corRepository, times(1))
                .save(any(Cor.class));
    }

    // =====================================================
    // TESTE 03 - NOME VAZIO
    // =====================================================

    @Test
    void deveRejeitarNomeVazio() throws Exception {

        String json = """
                {
                    "nomeCor": "",
                    "hexadecimal": "#FF0000"
                }
                """;

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nomeCor")
                        .value("Informe o nome da cor."));

        verifyNoInteractions(corRepository);
    }

    // =====================================================
    // TESTE 04 - NOME ACIMA DO LIMITE
    // =====================================================

    @Test
    void deveRejeitarNomeAcimaDe100Caracteres() throws Exception {

        String nomeInvalido = "A".repeat(101);

        String json = """
                {
                    "nomeCor": "%s",
                    "hexadecimal": "#FF0000"
                }
                """.formatted(nomeInvalido);

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.nomeCor")
                        .value("O nome da cor deve possuir no máximo 100 caracteres."));

        verifyNoInteractions(corRepository);
    }

    // =====================================================
    // TESTE 05 - HEXADECIMAL VAZIO
    // =====================================================

    @Test
    void deveRejeitarHexadecimalVazio() throws Exception {

        String json = """
                {
                    "nomeCor": "Vermelho",
                    "hexadecimal": ""
                }
                """;

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.campos.hexadecimal")
                        .value("Informe o código hexadecimal da cor."));

        verifyNoInteractions(corRepository);
    }

    // =====================================================
    // TESTES 06, 07 E 08 - HEXADECIMAIS INVÁLIDOS
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "#ZZZZZZ",
            "FF0000",
            "#FFF"
    })
    void deveRejeitarHexadecimalInvalido(String hexadecimal)
            throws Exception {

        String json = """
                {
                    "nomeCor": "Vermelho",
                    "hexadecimal": "%s"
                }
                """.formatted(hexadecimal);

        mockMvc.perform(post("/cores")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.hexadecimal")
                        .value("Código hexadecimal inválido. Utilize o formato #RRGGBB."));

        verifyNoInteractions(corRepository);
    }

    // =====================================================
    // TESTE 09 - LISTAGEM DE CORES
    // =====================================================

    @Test
    void deveListarCoresCadastradas() throws Exception {

        // Cria duas cores fictícias
        Cor azul = new Cor("Azul", "#0000FF");
        Cor rosa = new Cor("Rosa", "#FF007F");

        // Simula os registros retornados pelo banco
        when(corRepository.findAll())
                .thenReturn(List.of(azul, rosa));

        mockMvc.perform(get("/cores"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id")
                        .value(azul.getId()))
                .andExpect(jsonPath("$[0].nomeCor")
                        .value("Azul"))
                .andExpect(jsonPath("$[0].hexadecimal")
                        .value("#0000FF"))

                .andExpect(jsonPath("$[1].id")
                        .value(rosa.getId()))
                .andExpect(jsonPath("$[1].nomeCor")
                        .value("Rosa"))
                .andExpect(jsonPath("$[1].hexadecimal")
                        .value("#FF007F"));

        verify(corRepository, times(1)).findAll();
    }

    // =====================================================
    // TESTE 10 - LISTAGEM VAZIA
    // =====================================================

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremCores()
            throws Exception {

        // Simula um banco sem cores cadastradas
        when(corRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/cores"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(corRepository, times(1)).findAll();
    }
}