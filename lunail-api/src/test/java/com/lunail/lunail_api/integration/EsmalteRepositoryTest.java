package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.*;
import com.lunail.lunail_api.repository.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração do repositório de esmaltes.
 *
 * Verifica a persistência, atualização, exclusão
 * e integridade dos relacionamentos no PostgreSQL.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class EsmalteRepositoryTest {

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

    // Entidades relacionadas ao esmalte
    private Usuario usuario;
    private Marca marca;
    private Cor cor;
    private Acabamento acabamento;

    // =====================================================
    // CONFIGURAÇÃO DOS DADOS DE TESTE
    // =====================================================

    @BeforeEach
    void configurarDados() {

        // Salva uma usuária fictícia
        usuario = usuarioRepository.save(
                new Usuario(
                        "Clara Teste",
                        "clara@example.com",
                        "hash_simulado"
                )
        );

        // Salva uma marca
        marca = marcaRepository.save(
                new Marca(
                        "Risqué",
                        TipoEsmalte.INDUSTRIAL
                )
        );

        // Salva uma cor
        cor = corRepository.save(
                new Cor(
                        "Rosa",
                        "#FF007F"
                )
        );

        // Salva um acabamento
        acabamento = acabamentoRepository.save(
                new Acabamento(
                        "Cremoso",
                        "Acabamento uniforme."
                )
        );

        // Envia os registros para o PostgreSQL
        entityManager.flush();
    }

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Cria e salva um esmalte com todos os seus
     * relacionamentos obrigatórios.
     */
    private Esmalte salvarEsmalte(NivelEsmalte nivel) {

        Esmalte esmalte = new Esmalte(
                "Rosa Teste",
                marca,
                LocalDate.of(2026, 12, 26),
                cor,
                acabamento,
                nivel,
                usuario
        );

        Esmalte esmalteSalvo =
                esmalteRepository.save(esmalte);

        entityManager.flush();
        entityManager.clear();

        return esmalteSalvo;
    }

    // =====================================================
    // TESTES 01 A 03 - PERSISTÊNCIA DOS NÍVEIS
    // =====================================================

    @ParameterizedTest
    @EnumSource(
            value = NivelEsmalte.class,
            names = {"CHEIO", "MEDIO", "ACABANDO"}
    )
    void deveSalvarEsmalteComNivelValido(NivelEsmalte nivel) {

        Esmalte esmalte = salvarEsmalte(nivel);

        Optional<Esmalte> resultado =
                esmalteRepository.findById(esmalte.getId());

        assertTrue(resultado.isPresent());

        Esmalte esmalteSalvo = resultado.get();

        assertNotNull(esmalteSalvo.getId());

        assertEquals(
                "Rosa Teste",
                esmalteSalvo.getNome()
        );

        assertEquals(
                nivel,
                esmalteSalvo.getNivelEsmalte()
        );

        assertEquals(
                LocalDate.of(2026, 12, 26),
                esmalteSalvo.getDataAquisicao()
        );

        // Verifica os valores iniciais
        assertFalse(esmalteSalvo.isFavorito());
        assertNull(esmalteSalvo.getPreco());
        assertNull(esmalteSalvo.getFotoPath());
    }

    // =====================================================
    // TESTE 04 - RELACIONAMENTOS ENTRE ENTIDADES
    // =====================================================

    @Test
    void devePreservarRelacionamentosDoEsmalte() {

        Esmalte esmalte = salvarEsmalte(NivelEsmalte.CHEIO);

        Esmalte resultado = esmalteRepository
                .findById(esmalte.getId())
                .orElseThrow();

        // Verifica o relacionamento com a usuária
        assertEquals(
                usuario.getId(),
                resultado.getUsuario().getId()
        );

        // Verifica o relacionamento com a marca
        assertEquals(
                marca.getId(),
                resultado.getMarca().getId()
        );

        assertEquals(
                "Risqué",
                resultado.getMarca().getNome()
        );

        // Verifica o relacionamento com a cor
        assertEquals(
                cor.getId(),
                resultado.getCorPrincipal().getId()
        );

        assertEquals(
                "#FF007F",
                resultado.getCorPrincipal().getHexadecimal()
        );

        // Verifica o relacionamento com o acabamento
        assertEquals(
                acabamento.getId(),
                resultado.getAcabamentoEsmalte().getId()
        );

        assertEquals(
                "Cremoso",
                resultado.getAcabamentoEsmalte().getNomeAcabamento()
        );
    }

    // =====================================================
    // TESTE 05 - ATUALIZAR ESMALTE
    // =====================================================

    @Test
    void deveAtualizarDadosDoEsmalte() {

        Esmalte esmalte = salvarEsmalte(NivelEsmalte.CHEIO);

        // Atualiza os dados do esmalte
        esmalte.setNome("Rosa Atualizado");
        esmalte.setNivelEsmalte(NivelEsmalte.MEDIO);
        esmalte.setPreco(new BigDecimal("12.90"));
        esmalte.setFotoPath("esmaltes/rosa-teste.jpg");

        esmalteRepository.save(esmalte);

        entityManager.flush();
        entityManager.clear();

        // Consulta novamente o registro
        Esmalte resultado = esmalteRepository
                .findById(esmalte.getId())
                .orElseThrow();

        assertEquals(
                "Rosa Atualizado",
                resultado.getNome()
        );

        assertEquals(
                NivelEsmalte.MEDIO,
                resultado.getNivelEsmalte()
        );

        assertEquals(
                0,
                new BigDecimal("12.90")
                        .compareTo(resultado.getPreco())
        );

        assertEquals(
                "esmaltes/rosa-teste.jpg",
                resultado.getFotoPath()
        );

        // Confirma que a usuária continua sendo a mesma
        assertEquals(
                usuario.getId(),
                resultado.getUsuario().getId()
        );
    }

    // =====================================================
    // TESTE 06 - ATUALIZAR FAVORITO
    // =====================================================

    @Test
    void deveAtualizarEstadoDeFavorito() {

        Esmalte esmalte = salvarEsmalte(NivelEsmalte.CHEIO);

        // Favorita o esmalte
        esmalte.setFavorito(true);

        esmalteRepository.save(esmalte);

        entityManager.flush();
        entityManager.clear();

        Esmalte resultado = esmalteRepository
                .findById(esmalte.getId())
                .orElseThrow();

        assertTrue(resultado.isFavorito());

        // Remove o esmalte dos favoritos
        resultado.setFavorito(false);

        esmalteRepository.save(resultado);

        entityManager.flush();
        entityManager.clear();

        Esmalte atualizado = esmalteRepository
                .findById(esmalte.getId())
                .orElseThrow();

        assertFalse(atualizado.isFavorito());
    }

    // =====================================================
    // TESTE 07 - EXCLUIR ESMALTE
    // =====================================================

    @Test
    void deveExcluirEsmaltePreservandoRelacionamentos() {

        Esmalte esmalte = salvarEsmalte(NivelEsmalte.CHEIO);

        esmalteRepository.deleteById(esmalte.getId());

        entityManager.flush();
        entityManager.clear();

        // Confirma a exclusão do esmalte
        assertFalse(
                esmalteRepository.existsById(esmalte.getId())
        );

        // Confirma que os demais registros foram preservados
        assertTrue(usuarioRepository.existsById(usuario.getId()));
        assertTrue(marcaRepository.existsById(marca.getId()));
        assertTrue(corRepository.existsById(cor.getId()));
        assertTrue(acabamentoRepository.existsById(acabamento.getId()));
    }

    // =====================================================
    // TESTE 08 - IMPEDIR EXCLUSÃO DE MARCA VINCULADA
    // =====================================================

    @Test
    void deveImpedirExclusaoDeMarcaVinculada() {

        salvarEsmalte(NivelEsmalte.CHEIO);

        assertThatThrownBy(() -> {

            marcaRepository.deleteById(marca.getId());

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23503", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 09 - IMPEDIR EXCLUSÃO DE COR VINCULADA
    // =====================================================

    @Test
    void deveImpedirExclusaoDeCorVinculada() {

        salvarEsmalte(NivelEsmalte.CHEIO);

        assertThatThrownBy(() -> {

            corRepository.deleteById(cor.getId());

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23503", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 10 - IMPEDIR EXCLUSÃO DE ACABAMENTO VINCULADO
    // =====================================================

    @Test
    void deveImpedirExclusaoDeAcabamentoVinculado() {

        salvarEsmalte(NivelEsmalte.CHEIO);

        assertThatThrownBy(() -> {

            acabamentoRepository.deleteById(acabamento.getId());

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23503", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 11 - IMPEDIR EXCLUSÃO DE USUÁRIA VINCULADA
    // =====================================================

    @Test
    void deveImpedirExclusaoDeUsuarioVinculado() {

        salvarEsmalte(NivelEsmalte.CHEIO);

        assertThatThrownBy(() -> {

            usuarioRepository.deleteById(usuario.getId());

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23503", erro.getSQLState())
                );
    }
}