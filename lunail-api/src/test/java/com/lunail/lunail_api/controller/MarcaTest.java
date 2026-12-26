package com.lunail.lunail_api.controller;

import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.Marca;
import com.lunail.lunail_api.model.TipoEsmalte;
import com.lunail.lunail_api.repository.MarcaRepository;
import com.lunail.lunail_api.service.MarcaService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados de cadastro e listagem de marcas.
 *
 * Utiliza o controller e o service reais,
 * simulando apenas o acesso ao banco de dados.
 */
class MarcaTest {

    private MockMvc mockMvc;
    private MarcaRepository marcaRepository;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Simula o repositório de marcas
        marcaRepository = mock(MarcaRepository.class);

        // Cria o service real
        MarcaService marcaService =
                new MarcaService(marcaRepository);

        // Cria o controller real
        MarcaController marcaController =
                new MarcaController(marcaService);

        // Configura as requisições HTTP simuladas
        mockMvc = MockMvcBuilders
                .standaloneSetup(marcaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    // =====================================================
    // TESTE 01 - CADASTRO DE MARCA INDUSTRIAL
    // =====================================================

    @Test
    void deveCadastrarMarcaIndustrial() throws Exception {

        // Simula o salvamento da marca
        when(marcaRepository.save(any(Marca.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        String json = """
                {
                    "nome": "Risqué",
                    "tipo": "INDUSTRIAL"
                }
                """;

        mockMvc.perform(post("/marcas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Risqué"))
                .andExpect(jsonPath("$.tipoEsmalte").value("INDUSTRIAL"));

        verify(marcaRepository, times(1))
                .save(any(Marca.class));
    }

    // =====================================================
    // TESTE 02 - CADASTRO DE MARCA ARTESANAL
    // =====================================================

    @Test
    void deveCadastrarMarcaArtesanal() throws Exception {

        when(marcaRepository.save(any(Marca.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        // Testa também a remoção de espaços
        // e a conversão para letras maiúsculas
        String json = """
                {
                    "nome": "  Vanessa Molina VM  ",
                    "tipo": "artesanal"
                }
                """;

        mockMvc.perform(post("/marcas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nome").value("Vanessa Molina VM"))
                .andExpect(jsonPath("$.tipoEsmalte").value("ARTESANAL"));

        verify(marcaRepository, times(1))
                .save(any(Marca.class));
    }

    // =====================================================
    // TESTE 03 - NOME VAZIO
    // =====================================================

    @Test
    void deveRejeitarNomeVazio() throws Exception {

        String json = """
                {
                    "nome": "",
                    "tipo": "INDUSTRIAL"
                }
                """;

        mockMvc.perform(post("/marcas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nome")
                        .value("Informe o nome da marca."));

        // Nenhuma operação deve chegar ao banco
        verifyNoInteractions(marcaRepository);
    }

    // =====================================================
    // TESTE 04 - NOME ACIMA DO LIMITE
    // =====================================================

    @Test
    void deveRejeitarNomeAcimaDe100Caracteres() throws Exception {

        // Gera um nome com 101 caracteres
        String nomeInvalido = "A".repeat(101);

        String json = """
                {
                    "nome": "%s",
                    "tipo": "INDUSTRIAL"
                }
                """.formatted(nomeInvalido);

        mockMvc.perform(post("/marcas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.nome")
                        .value("O nome da marca deve possuir no máximo 100 caracteres."));

        verifyNoInteractions(marcaRepository);
    }

    // =====================================================
    // TESTE 05 - TIPO DE ESMALTE INVÁLIDO
    // =====================================================

    @Test
    void deveRejeitarTipoInvalido() throws Exception {

        String json = """
                {
                    "nome": "Marca Teste",
                    "tipo": "IMPORTADO"
                }
                """;

        mockMvc.perform(post("/marcas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.campos.tipo")
                        .value("Tipo de esmalte inválido. Utilize ARTESANAL ou INDUSTRIAL."));

        verifyNoInteractions(marcaRepository);
    }

    // =====================================================
    // TESTE 06 - LISTAGEM DE MARCAS
    // =====================================================

    @Test
    void deveListarMarcasCadastradas() throws Exception {

        // Cria duas marcas fictícias
        Marca marcaIndustrial = new Marca(
                "Risqué",
                TipoEsmalte.INDUSTRIAL
        );

        Marca marcaArtesanal = new Marca(
                "Vanessa Molina VM",
                TipoEsmalte.ARTESANAL
        );

        // Simula os registros retornados pelo banco
        when(marcaRepository.findAll())
                .thenReturn(List.of(marcaIndustrial, marcaArtesanal));

        mockMvc.perform(get("/marcas"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))

                .andExpect(jsonPath("$[0].id")
                        .value(marcaIndustrial.getId()))
                .andExpect(jsonPath("$[0].nome")
                        .value("Risqué"))
                .andExpect(jsonPath("$[0].tipoEsmalte")
                        .value("INDUSTRIAL"))

                .andExpect(jsonPath("$[1].id")
                        .value(marcaArtesanal.getId()))
                .andExpect(jsonPath("$[1].nome")
                        .value("Vanessa Molina VM"))
                .andExpect(jsonPath("$[1].tipoEsmalte")
                        .value("ARTESANAL"));

        verify(marcaRepository, times(1)).findAll();
    }

    // =====================================================
    // TESTE 07 - LISTAGEM VAZIA
    // =====================================================

    @Test
    void deveRetornarListaVaziaQuandoNaoExistiremMarcas()
            throws Exception {

        // Simula um banco sem marcas cadastradas
        when(marcaRepository.findAll())
                .thenReturn(List.of());

        mockMvc.perform(get("/marcas"))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(marcaRepository, times(1)).findAll();
    }
}