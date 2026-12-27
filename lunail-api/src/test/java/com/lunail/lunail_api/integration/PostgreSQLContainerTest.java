package com.lunail.lunail_api.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.jdbc.core.JdbcTemplate;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração responsáveis por verificar
 * a comunicação entre o Spring Boot e o PostgreSQL
 * temporário criado pelo Docker.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class PostgreSQLContainerTest {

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

    // Permite executar consultas SQL diretamente no banco
    @Autowired
    private JdbcTemplate jdbcTemplate;

    // =====================================================
    // TESTE 01 - INICIALIZAÇÃO DO CONTAINER
    // =====================================================

    @Test
    void deveInicializarContainerPostgreSQL() {

        // Verifica se o container está em execução
        assertTrue(postgres.isRunning());
    }

    // =====================================================
    // TESTE 02 - CONEXÃO COM O BANCO TEMPORÁRIO
    // =====================================================

    @Test
    void deveConectarAoBancoDeTestes() {

        // Consulta o nome do banco conectado ao Spring
        String nomeBanco = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        // Confirma que estamos utilizando o banco temporário
        assertEquals("lunail_test", nomeBanco);
    }

    // =====================================================
    // TESTE 03 - EXECUÇÃO DE CONSULTA SQL
    // =====================================================

    @Test
    void deveExecutarConsultaSQL() {

        Integer resultado = jdbcTemplate.queryForObject(
                "SELECT 1 + 1",
                Integer.class
        );

        assertEquals(2, resultado);
    }

    // =====================================================
    // TESTE 04 - CRIAÇÃO DAS TABELAS
    // =====================================================

    @Test
    void deveCriarTabelasPrincipais() {

        String[] tabelas = {
                "usuarios",
                "marca",
                "cor",
                "acabamento",
                "esmalte",
                "avaliacao",
                "registro_uso",
                "galeria"
        };

        // Verifica individualmente as oito tabelas do Lunail
        for (String tabela : tabelas) {

            Boolean existe = jdbcTemplate.queryForObject(
                    """
                    SELECT EXISTS (
                        SELECT 1
                        FROM information_schema.tables
                        WHERE table_schema = 'public'
                        AND table_name = ?
                    )
                    """,
                    Boolean.class,
                    tabela
            );

            assertEquals(
                    Boolean.TRUE,
                    existe,
                    "Tabela não encontrada: " + tabela
            );
        }
    }
}