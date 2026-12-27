package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.Marca;
import com.lunail.lunail_api.model.TipoEsmalte;
import com.lunail.lunail_api.repository.MarcaRepository;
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

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração do repositório de marcas.
 *
 * Verifica a persistência, consulta, atualização,
 * exclusão e restrições de unicidade no PostgreSQL.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class MarcaRepositoryTest {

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

    // Repositório real conectado ao PostgreSQL temporário
    @Autowired
    private MarcaRepository marcaRepository;

    // Controle do contexto de persistência
    @Autowired
    private TestEntityManager entityManager;

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Salva uma marca e limpa o contexto de persistência
     * para garantir uma nova consulta ao banco.
     */
    private Marca salvarMarca(String nome, TipoEsmalte tipo) {

        Marca marca = new Marca(nome, tipo);

        Marca marcaSalva = marcaRepository.save(marca);

        entityManager.flush();
        entityManager.clear();

        return marcaSalva;
    }

    // =====================================================
    // TESTES 01 E 02 - SALVAR MARCAS
    // =====================================================

    @ParameterizedTest
    @EnumSource(
            value = TipoEsmalte.class,
            names = {"INDUSTRIAL", "ARTESANAL"}
    )
    void deveSalvarMarcaComTipoValido(TipoEsmalte tipo) {

        Marca marca = salvarMarca("Marca Teste", tipo);

        // Busca novamente a marca no banco
        Optional<Marca> resultado =
                marcaRepository.findById(marca.getId());

        assertTrue(resultado.isPresent());

        Marca marcaSalva = resultado.get();

        assertNotNull(marcaSalva.getId());

        assertEquals(
                "Marca Teste",
                marcaSalva.getNome()
        );

        assertEquals(
                tipo,
                marcaSalva.getTipoEsmalte()
        );
    }

    // =====================================================
    // TESTE 03 - LISTAGEM DE MARCAS
    // =====================================================

    @Test
    void deveListarMarcasCadastradas() {

        // Salva duas marcas no banco temporário
        Marca industrial = salvarMarca(
                "Risqué",
                TipoEsmalte.INDUSTRIAL
        );

        Marca artesanal = salvarMarca(
                "Vanessa Molina VM",
                TipoEsmalte.ARTESANAL
        );

        // Consulta todas as marcas
        List<Marca> marcas = marcaRepository.findAll();

        assertEquals(2, marcas.size());

        // Confirma os registros independentemente da ordem
        assertThat(marcas)
                .extracting(Marca::getId)
                .containsExactlyInAnyOrder(
                        industrial.getId(),
                        artesanal.getId()
                );

        assertThat(marcas)
                .extracting(Marca::getNome)
                .containsExactlyInAnyOrder(
                        "Risqué",
                        "Vanessa Molina VM"
                );
    }

    // =====================================================
    // TESTE 04 - IMPEDIR MARCA DUPLICADA
    // =====================================================

    @Test
    void deveImpedirNomeDeMarcaDuplicado() {

        // Salva a primeira marca
        salvarMarca(
                "Risqué",
                TipoEsmalte.INDUSTRIAL
        );

        // Cria outra marca com o mesmo nome
        Marca marcaDuplicada = new Marca(
                "Risqué",
                TipoEsmalte.INDUSTRIAL
        );

        // Verifica a restrição UNIQUE do PostgreSQL
        assertThatThrownBy(() -> {

            marcaRepository.save(marcaDuplicada);

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23505", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 05 - ATUALIZAR MARCA
    // =====================================================

    @Test
    void deveAtualizarNomeDaMarca() {

        Marca marca = salvarMarca(
                "Marca Antiga",
                TipoEsmalte.ARTESANAL
        );

        // Altera o nome da marca
        marca.setNome("Marca Atualizada");

        marcaRepository.save(marca);

        entityManager.flush();
        entityManager.clear();

        // Consulta o registro atualizado
        Optional<Marca> resultado =
                marcaRepository.findById(marca.getId());

        assertTrue(resultado.isPresent());

        assertEquals(
                "Marca Atualizada",
                resultado.get().getNome()
        );

        // Confirma que o tipo permaneceu igual
        assertEquals(
                TipoEsmalte.ARTESANAL,
                resultado.get().getTipoEsmalte()
        );
    }

    // =====================================================
    // TESTE 06 - EXCLUIR MARCA
    // =====================================================

    @Test
    void deveExcluirMarcaSemEsmaltesAssociados() {

        Marca marca = salvarMarca(
                "Marca Temporária",
                TipoEsmalte.INDUSTRIAL
        );

        // Exclui o registro
        marcaRepository.deleteById(marca.getId());

        entityManager.flush();
        entityManager.clear();

        // Confirma que a marca foi removida
        Optional<Marca> resultado =
                marcaRepository.findById(marca.getId());

        assertTrue(resultado.isEmpty());
    }
}