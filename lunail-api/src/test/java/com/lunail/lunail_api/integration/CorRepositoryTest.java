package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.Cor;
import com.lunail.lunail_api.repository.CorRepository;
import org.junit.jupiter.api.Test;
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
 * Testes de integração do repositório de cores.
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
class CorRepositoryTest {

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
    private CorRepository corRepository;

    // Controle do contexto de persistência
    @Autowired
    private TestEntityManager entityManager;

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Salva uma cor e limpa o contexto de persistência
     * para garantir uma nova consulta ao banco.
     */
    private Cor salvarCor(String nomeCor, String hexadecimal) {

        Cor cor = new Cor(nomeCor, hexadecimal);

        Cor corSalva = corRepository.save(cor);

        entityManager.flush();
        entityManager.clear();

        return corSalva;
    }

    // =====================================================
    // TESTE 01 - SALVAR COR
    // =====================================================

    @Test
    void deveSalvarCorNoBanco() {

        Cor cor = salvarCor("Rosa", "#FF007F");

        // Busca novamente a cor pelo ID
        Optional<Cor> resultado =
                corRepository.findById(cor.getId());

        assertTrue(resultado.isPresent());

        Cor corSalva = resultado.get();

        assertNotNull(corSalva.getId());

        assertEquals(
                "Rosa",
                corSalva.getNomeCor()
        );

        assertEquals(
                "#FF007F",
                corSalva.getHexadecimal()
        );
    }

    // =====================================================
    // TESTE 02 - LISTAGEM DE CORES
    // =====================================================

    @Test
    void deveListarCoresCadastradas() {

        // Salva três cores no banco temporário
        Cor rosa = salvarCor("Rosa", "#FF007F");
        Cor azul = salvarCor("Azul", "#0000FF");
        Cor vermelho = salvarCor("Vermelho", "#FF0000");

        // Consulta todas as cores
        List<Cor> cores = corRepository.findAll();

        assertEquals(3, cores.size());

        // Verifica os identificadores
        assertThat(cores)
                .extracting(Cor::getId)
                .containsExactlyInAnyOrder(
                        rosa.getId(),
                        azul.getId(),
                        vermelho.getId()
                );

        // Verifica os nomes
        assertThat(cores)
                .extracting(Cor::getNomeCor)
                .containsExactlyInAnyOrder(
                        "Rosa",
                        "Azul",
                        "Vermelho"
                );

        // Verifica os códigos hexadecimais
        assertThat(cores)
                .extracting(Cor::getHexadecimal)
                .containsExactlyInAnyOrder(
                        "#FF007F",
                        "#0000FF",
                        "#FF0000"
                );
    }

    // =====================================================
    // TESTE 03 - IMPEDIR NOME DUPLICADO
    // =====================================================

    @Test
    void deveImpedirNomeDeCorDuplicado() {

        // Salva a primeira cor
        salvarCor("Rosa", "#FF007F");

        // Mesmo nome, mas hexadecimal diferente
        Cor corDuplicada = new Cor(
                "Rosa",
                "#FFC0CB"
        );

        // Verifica a restrição UNIQUE do nome
        assertThatThrownBy(() -> {

            corRepository.save(corDuplicada);

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23505", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 04 - IMPEDIR HEXADECIMAL DUPLICADO
    // =====================================================

    @Test
    void deveImpedirHexadecimalDuplicado() {

        // Salva a primeira cor
        salvarCor("Rosa", "#FF007F");

        // Nome diferente, mas mesmo hexadecimal
        Cor corDuplicada = new Cor(
                "Rosa Intenso",
                "#FF007F"
        );

        // Verifica a restrição UNIQUE do hexadecimal
        assertThatThrownBy(() -> {

            corRepository.save(corDuplicada);

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23505", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 05 - ATUALIZAR COR
    // =====================================================

    @Test
    void deveAtualizarCor() {

        Cor cor = salvarCor(
                "Rosa",
                "#FF007F"
        );

        // Altera os dados da cor
        cor.setNomeCor("Rosa Claro");
        cor.setHexadecimal("#FFC0CB");

        corRepository.save(cor);

        entityManager.flush();
        entityManager.clear();

        // Consulta o registro atualizado
        Optional<Cor> resultado =
                corRepository.findById(cor.getId());

        assertTrue(resultado.isPresent());

        assertEquals(
                "Rosa Claro",
                resultado.get().getNomeCor()
        );

        assertEquals(
                "#FFC0CB",
                resultado.get().getHexadecimal()
        );

        // Confirma que o ID foi preservado
        assertEquals(
                cor.getId(),
                resultado.get().getId()
        );
    }

    // =====================================================
    // TESTE 06 - EXCLUIR COR
    // =====================================================

    @Test
    void deveExcluirCorSemEsmaltesAssociados() {

        Cor cor = salvarCor(
                "Verde",
                "#008000"
        );

        // Exclui a cor
        corRepository.deleteById(cor.getId());

        entityManager.flush();
        entityManager.clear();

        // Confirma que o registro foi removido
        Optional<Cor> resultado =
                corRepository.findById(cor.getId());

        assertTrue(resultado.isEmpty());
    }
}