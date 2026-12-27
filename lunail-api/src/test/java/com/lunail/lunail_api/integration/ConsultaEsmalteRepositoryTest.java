package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.*;
import com.lunail.lunail_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração das consultas de esmaltes.
 *
 * Verifica a separação das coleções entre usuárias,
 * favoritos, pesquisas por nome e filtros por cor.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class ConsultaEsmalteRepositoryTest {

    // =====================================================
    // CONFIGURAÇÃO DO POSTGRESQL TEMPORÁRIO
    // =====================================================

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("lunail_test")
                    .withUsername("teste")
                    .withPassword("teste");

    // =====================================================
    // REPOSITÓRIOS
    // =====================================================

    @Autowired
    private EsmalteRepository esmalteRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private MarcaRepository marcaRepository;

    @Autowired
    private CorRepository corRepository;

    @Autowired
    private AcabamentoRepository acabamentoRepository;

    @Autowired
    private TestEntityManager entityManager;

    // Usuárias fictícias
    private Usuario usuario1;
    private Usuario usuario2;

    // Dados compartilhados
    private Marca marca;
    private Cor rosa;
    private Cor azul;
    private Acabamento acabamento;

    // Esmaltes cadastrados
    private Esmalte esmalte1;
    private Esmalte esmalte2;
    private Esmalte esmalte3;
    private Esmalte esmalte4;

    // =====================================================
    // CONFIGURAÇÃO DOS DADOS DE TESTE
    // =====================================================

    @BeforeEach
    void configurarDados() {

        // Primeira usuária
        usuario1 = usuarioRepository.save(
                new Usuario(
                        "Clara Teste",
                        "clara@example.com",
                        "hash_simulado_1"
                )
        );

        // Segunda usuária
        usuario2 = usuarioRepository.save(
                new Usuario(
                        "Maria Teste",
                        "maria@example.com",
                        "hash_simulado_2"
                )
        );

        // Marca compartilhada
        marca = marcaRepository.save(
                new Marca(
                        "Risqué",
                        TipoEsmalte.INDUSTRIAL
                )
        );

        // Cores compartilhadas
        rosa = corRepository.save(
                new Cor("Rosa", "#FF007F")
        );

        azul = corRepository.save(
                new Cor("Azul", "#0000FF")
        );

        // Acabamento compartilhado
        acabamento = acabamentoRepository.save(
                new Acabamento(
                        "Cremoso",
                        "Acabamento uniforme."
                )
        );

        // Coleção da primeira usuária
        esmalte1 = criarEsmalte(
                "Rosa Claro",
                rosa,
                usuario1,
                true
        );

        esmalte2 = criarEsmalte(
                "Azul Marinho",
                azul,
                usuario1,
                false
        );

        esmalte3 = criarEsmalte(
                "Rosa Escuro",
                rosa,
                usuario1,
                false
        );

        // Coleção da segunda usuária
        esmalte4 = criarEsmalte(
                "Rosa Claro",
                rosa,
                usuario2,
                true
        );

        // Persiste os registros e limpa o contexto
        entityManager.flush();
        entityManager.clear();
    }

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Cria e salva um esmalte para determinada usuária.
     */
    private Esmalte criarEsmalte(
            String nome,
            Cor cor,
            Usuario usuario,
            boolean favorito) {

        Esmalte esmalte = new Esmalte(
                nome,
                marca,
                LocalDate.of(2026, 12, 26),
                cor,
                acabamento,
                NivelEsmalte.CHEIO,
                usuario
        );

        esmalte.setFavorito(favorito);

        return esmalteRepository.save(esmalte);
    }

    // =====================================================
    // TESTE 01 - COLEÇÃO DA PRIMEIRA USUÁRIA
    // =====================================================

    @Test
    void deveListarSomenteEsmaltesDaPrimeiraUsuario() {

        List<Esmalte> resultado =
                esmalteRepository.findByUsuario(usuario1);

        assertEquals(3, resultado.size());

        assertThat(resultado)
                .extracting(Esmalte::getId)
                .containsExactlyInAnyOrder(
                        esmalte1.getId(),
                        esmalte2.getId(),
                        esmalte3.getId()
                );

        // Confirma que todos pertencem à primeira usuária
        assertThat(resultado)
                .allMatch(esmalte ->
                        esmalte.getUsuario().getId()
                                .equals(usuario1.getId())
                );
    }

    // =====================================================
    // TESTE 02 - COLEÇÃO DA SEGUNDA USUÁRIA
    // =====================================================

    @Test
    void deveListarSomenteEsmaltesDaSegundaUsuario() {

        List<Esmalte> resultado =
                esmalteRepository.findByUsuario(usuario2);

        assertEquals(1, resultado.size());

        assertEquals(
                esmalte4.getId(),
                resultado.get(0).getId()
        );

        assertEquals(
                usuario2.getId(),
                resultado.get(0).getUsuario().getId()
        );
    }

    // =====================================================
    // TESTE 03 - FAVORITOS DA PRIMEIRA USUÁRIA
    // =====================================================

    @Test
    void deveListarFavoritosDaPrimeiraUsuario() {

        List<Esmalte> resultado =
                esmalteRepository
                        .findByUsuarioAndFavoritoTrue(usuario1);

        assertEquals(1, resultado.size());

        assertEquals(
                esmalte1.getId(),
                resultado.get(0).getId()
        );

        assertTrue(resultado.get(0).isFavorito());

        // Verifica que o favorito da segunda usuária não aparece
        assertThat(resultado)
                .extracting(Esmalte::getId)
                .doesNotContain(esmalte4.getId());
    }

    // =====================================================
    // TESTE 04 - FAVORITOS DA SEGUNDA USUÁRIA
    // =====================================================

    @Test
    void deveListarFavoritosDaSegundaUsuario() {

        List<Esmalte> resultado =
                esmalteRepository
                        .findByUsuarioAndFavoritoTrue(usuario2);

        assertEquals(1, resultado.size());

        assertEquals(
                esmalte4.getId(),
                resultado.get(0).getId()
        );

        assertTrue(resultado.get(0).isFavorito());

        assertEquals(
                usuario2.getId(),
                resultado.get(0).getUsuario().getId()
        );
    }

    // =====================================================
    // TESTES 05 A 07 - PESQUISA POR NOME
    // =====================================================

    @ParameterizedTest
    @ValueSource(strings = {
            "Ros",
            "ROSA",
            "rosa"
    })
    void devePesquisarNomeIgnorandoMaiusculasEMinusculas(
            String pesquisa) {

        List<Esmalte> resultado =
                esmalteRepository
                        .findByUsuarioAndNomeContainingIgnoreCase(
                                usuario1,
                                pesquisa
                        );

        // Deve encontrar os dois esmaltes rosas da primeira usuária
        assertEquals(2, resultado.size());

        assertThat(resultado)
                .extracting(Esmalte::getId)
                .containsExactlyInAnyOrder(
                        esmalte1.getId(),
                        esmalte3.getId()
                );

        // Não deve encontrar esmaltes da segunda usuária
        assertThat(resultado)
                .extracting(Esmalte::getId)
                .doesNotContain(esmalte4.getId());
    }

    // =====================================================
    // TESTE 08 - PESQUISA SEM RESULTADOS
    // =====================================================

    @Test
    void deveRetornarListaVaziaQuandoNomeNaoExistir() {

        List<Esmalte> resultado =
                esmalteRepository
                        .findByUsuarioAndNomeContainingIgnoreCase(
                                usuario1,
                                "Amarelo"
                        );

        assertTrue(resultado.isEmpty());
    }

    // =====================================================
    // TESTE 09 - FILTRAR PELA COR ROSA
    // =====================================================

    @Test
    void deveFiltrarEsmaltesPelaCorRosa() {

        List<Esmalte> resultado =
                esmalteRepository.findByUsuarioAndCorPrincipal(
                        usuario1,
                        rosa
                );

        assertEquals(2, resultado.size());

        assertThat(resultado)
                .extracting(Esmalte::getId)
                .containsExactlyInAnyOrder(
                        esmalte1.getId(),
                        esmalte3.getId()
                );

        // Confirma que todos possuem a cor selecionada
        assertThat(resultado)
                .allMatch(esmalte ->
                        esmalte.getCorPrincipal().getId()
                                .equals(rosa.getId())
                );
    }

    // =====================================================
    // TESTE 10 - FILTRAR PELA COR AZUL
    // =====================================================

    @Test
    void deveFiltrarEsmaltesPelaCorAzul() {

        List<Esmalte> resultado =
                esmalteRepository.findByUsuarioAndCorPrincipal(
                        usuario1,
                        azul
                );

        assertEquals(1, resultado.size());

        assertEquals(
                esmalte2.getId(),
                resultado.get(0).getId()
        );

        assertEquals(
                "Azul Marinho",
                resultado.get(0).getNome()
        );

        assertEquals(
                azul.getId(),
                resultado.get(0).getCorPrincipal().getId()
        );
    }
}