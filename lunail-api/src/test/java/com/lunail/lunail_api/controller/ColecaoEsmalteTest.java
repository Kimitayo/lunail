package com.lunail.lunail_api.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.lunail.lunail_api.exception.GlobalExceptionHandler;
import com.lunail.lunail_api.model.*;
import com.lunail.lunail_api.repository.*;
import com.lunail.lunail_api.service.EsmalteService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes automatizados das funcionalidades da coleção:
 * listagem, favoritos, pesquisa e filtros.
 *
 * Os repositórios são simulados para evitar
 * alterações no banco de dados.
 */
class ColecaoEsmalteTest {

    private MockMvc mockMvc;

    private EsmalteRepository esmalteRepository;
    private UsuarioRepository usuarioRepository;
    private MarcaRepository marcaRepository;
    private CorRepository corRepository;
    private AcabamentoRepository acabamentoRepository;

    // Entidades fictícias utilizadas nos testes
    private Usuario usuario;
    private Marca marca;
    private Cor cor;
    private Acabamento acabamento;
    private Esmalte esmalte;

    // =====================================================
    // CONFIGURAÇÃO DOS TESTES
    // =====================================================

    @BeforeEach
    void configurar() {

        // Configura a serialização das datas
        ObjectMapper objectMapper = new ObjectMapper();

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

        criarDadosTeste();
    }

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    /**
     * Cria os dados fictícios da coleção.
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

        esmalte = new Esmalte(
                "Rosa Teste",
                marca,
                LocalDate.of(2026, 12, 26),
                cor,
                acabamento,
                NivelEsmalte.CHEIO,
                usuario
        );
    }

    /**
     * Simula uma usuária existente no banco.
     */
    private void simularUsuarioExistente() {

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.of(usuario));
    }

    /**
     * Simula um esmalte existente e sua atualização.
     */
    private void simularEsmalteExistente() {

        when(esmalteRepository.findById(esmalte.getId()))
                .thenReturn(Optional.of(esmalte));

        when(esmalteRepository.save(any(Esmalte.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));
    }

    /**
     * Simula uma cor existente no banco.
     */
    private void simularCorExistente() {

        when(corRepository.findById(cor.getId()))
                .thenReturn(Optional.of(cor));
    }

    // =====================================================
    // TESTE 01 - LISTAGEM DA COLEÇÃO
    // =====================================================

    @Test
    void deveListarColecao() throws Exception {

        simularUsuarioExistente();

        when(esmalteRepository.findByUsuario(usuario))
                .thenReturn(List.of(esmalte));

        mockMvc.perform(get("/esmaltes/{usuarioId}",
                        usuario.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(esmalte.getId()))
                .andExpect(jsonPath("$[0].nome").value("Rosa Teste"))
                .andExpect(jsonPath("$[0].marca.nome").value("Risqué"))
                .andExpect(jsonPath("$[0].corPrincipal.nomeCor").value("Rosa"))
                .andExpect(jsonPath("$[0].favorito").value(false))
                .andExpect(jsonPath("$[0].usuarioId").value(usuario.getId()))
                .andExpect(jsonPath("$[0].usuario").doesNotHaveJsonPath());

        verify(esmalteRepository).findByUsuario(usuario);
    }

    // =====================================================
    // TESTE 02 - COLEÇÃO VAZIA
    // =====================================================

    @Test
    void deveRetornarColecaoVazia() throws Exception {

        simularUsuarioExistente();

        when(esmalteRepository.findByUsuario(usuario))
                .thenReturn(List.of());

        mockMvc.perform(get("/esmaltes/{usuarioId}",
                        usuario.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(esmalteRepository).findByUsuario(usuario);
    }

    // =====================================================
    // TESTES 03 A 06 - USUÁRIA INEXISTENTE
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "/esmaltes/{usuarioId}",
            "/esmaltes/{usuarioId}/favoritos",
            "/esmaltes/{usuarioId}/buscar",
            "/esmaltes/{usuarioId}/filtrar/cor/cor-teste"
    })
    void deveRejeitarUsuarioInexistente(String rota)
            throws Exception {

        when(usuarioRepository.findById(usuario.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(rota, usuario.getId())
                        .param("nome", "Rosa"))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem")
                        .value("Usuária não encontrada."));

        verify(usuarioRepository).findById(usuario.getId());

        verifyNoInteractions(esmalteRepository);
    }

    // =====================================================
    // TESTE 07 - LISTAGEM DE FAVORITOS
    // =====================================================

    @Test
    void deveListarFavoritos() throws Exception {

        simularUsuarioExistente();

        // Define o esmalte como favorito
        esmalte.setFavorito(true);

        when(esmalteRepository.findByUsuarioAndFavoritoTrue(usuario))
                .thenReturn(List.of(esmalte));

        mockMvc.perform(get("/esmaltes/{usuarioId}/favoritos",
                        usuario.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(esmalte.getId()))
                .andExpect(jsonPath("$[0].favorito").value(true))
                .andExpect(jsonPath("$[0].nome").value("Rosa Teste"));

        verify(esmalteRepository)
                .findByUsuarioAndFavoritoTrue(usuario);
    }

    // =====================================================
    // TESTE 08 - FAVORITOS VAZIOS
    // =====================================================

    @Test
    void deveRetornarFavoritosVazios() throws Exception {

        simularUsuarioExistente();

        when(esmalteRepository.findByUsuarioAndFavoritoTrue(usuario))
                .thenReturn(List.of());

        mockMvc.perform(get("/esmaltes/{usuarioId}/favoritos",
                        usuario.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(esmalteRepository)
                .findByUsuarioAndFavoritoTrue(usuario);
    }

    // =====================================================
    // TESTE 09 - FAVORITAR ESMALTE
    // =====================================================

    @Test
    void deveFavoritarEsmalte() throws Exception {

        simularEsmalteExistente();

        // Estado inicial
        esmalte.setFavorito(false);

        mockMvc.perform(patch("/esmaltes/{id}/favoritar",
                        esmalte.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(esmalte.getId()))
                .andExpect(jsonPath("$.favorito").value(true))
                .andExpect(jsonPath("$.nome").value("Rosa Teste"));

        verify(esmalteRepository).save(esmalte);
    }

    // =====================================================
    // TESTE 10 - DESFAVORITAR ESMALTE
    // =====================================================

    @Test
    void deveDesfavoritarEsmalte() throws Exception {

        simularEsmalteExistente();

        // Estado inicial
        esmalte.setFavorito(true);

        mockMvc.perform(patch("/esmaltes/{id}/favoritar",
                        esmalte.getId()))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(esmalte.getId()))
                .andExpect(jsonPath("$.favorito").value(false));

        verify(esmalteRepository).save(esmalte);
    }

    // =====================================================
    // TESTE 11 - FAVORITAR ESMALTE INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarFavoritoInexistente() throws Exception {

        when(esmalteRepository.findById(esmalte.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(patch("/esmaltes/{id}/favoritar",
                        esmalte.getId()))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.mensagem")
                        .value("Esmalte não encontrado."));

        verify(esmalteRepository, never())
                .save(any(Esmalte.class));
    }

    // =====================================================
    // TESTE 12 - PESQUISA POR NOME PARCIAL
    // =====================================================

    @Test
    void deveBuscarEsmaltePorNomeParcial() throws Exception {

        simularUsuarioExistente();

        when(esmalteRepository
                .findByUsuarioAndNomeContainingIgnoreCase(
                        usuario, "ros"
                ))
                .thenReturn(List.of(esmalte));

        // Envia espaços extras para testar o trim
        mockMvc.perform(get("/esmaltes/{usuarioId}/buscar",
                        usuario.getId())
                        .param("nome", "  ros  "))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Rosa Teste"))
                .andExpect(jsonPath("$[0].id").value(esmalte.getId()));

        verify(esmalteRepository)
                .findByUsuarioAndNomeContainingIgnoreCase(
                        usuario, "ros"
                );
    }

    // =====================================================
    // TESTE 13 - PESQUISA COM NOME VAZIO
    // =====================================================

    @Test
    void deveRejeitarPesquisaComNomeVazio() throws Exception {

        mockMvc.perform(get("/esmaltes/{usuarioId}/buscar",
                        usuario.getId())
                        .param("nome", "   "))

                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.mensagem")
                        .value("Informe um nome para realizar a pesquisa."));

        verifyNoInteractions(
                usuarioRepository,
                esmalteRepository
        );
    }

    // =====================================================
    // TESTE 14 - FILTRAR POR COR
    // =====================================================

    @Test
    void deveFiltrarEsmaltesPorCor() throws Exception {

        simularUsuarioExistente();
        simularCorExistente();

        when(esmalteRepository.findByUsuarioAndCorPrincipal(
                usuario, cor
        )).thenReturn(List.of(esmalte));

        mockMvc.perform(get(
                        "/esmaltes/{usuarioId}/filtrar/cor/{corId}",
                        usuario.getId(),
                        cor.getId()
                ))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].nome").value("Rosa Teste"))
                .andExpect(jsonPath("$[0].corPrincipal.id")
                        .value(cor.getId()))
                .andExpect(jsonPath("$[0].corPrincipal.nomeCor")
                        .value("Rosa"));

        verify(esmalteRepository)
                .findByUsuarioAndCorPrincipal(usuario, cor);
    }

    // =====================================================
    // TESTE 15 - FILTRAR POR COR INEXISTENTE
    // =====================================================

    @Test
    void deveRejeitarFiltroComCorInexistente() throws Exception {

        simularUsuarioExistente();

        when(corRepository.findById(cor.getId()))
                .thenReturn(Optional.empty());

        mockMvc.perform(get(
                        "/esmaltes/{usuarioId}/filtrar/cor/{corId}",
                        usuario.getId(),
                        cor.getId()
                ))

                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.mensagem")
                        .value("Cor não encontrada."));

        verifyNoInteractions(esmalteRepository);
    }

    // =====================================================
    // TESTE 16 - FILTRO SEM RESULTADOS
    // =====================================================

    @Test
    void deveRetornarListaVaziaQuandoFiltroNaoEncontrarEsmaltes()
            throws Exception {

        simularUsuarioExistente();
        simularCorExistente();

        when(esmalteRepository.findByUsuarioAndCorPrincipal(
                usuario, cor
        )).thenReturn(List.of());

        mockMvc.perform(get(
                        "/esmaltes/{usuarioId}/filtrar/cor/{corId}",
                        usuario.getId(),
                        cor.getId()
                ))

                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(esmalteRepository)
                .findByUsuarioAndCorPrincipal(usuario, cor);
    }
}