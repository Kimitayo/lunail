package com.lunail.lunail_api.integration;

import com.lunail.lunail_api.model.Usuario;
import com.lunail.lunail_api.repository.UsuarioRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.sql.SQLException;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes de integração do repositório de usuárias.
 *
 * Utiliza um PostgreSQL real em um container temporário.
 * Não utiliza Mockito.
 */
@Testcontainers
@DataJpaTest(properties = {
        "spring.jpa.hibernate.ddl-auto=update",
        "spring.sql.init.mode=never"
})
@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)
class UsuarioRepositoryTest {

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
    private UsuarioRepository usuarioRepository;

    // Auxilia no controle da persistência durante os testes
    @Autowired
    private TestEntityManager entityManager;

    // Responsável por gerar o hash das senhas de teste
    private final BCryptPasswordEncoder encoder =
            new BCryptPasswordEncoder();

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    /**
     * Cria uma usuária fictícia.
     */
    private Usuario criarUsuario() {

        return new Usuario(
                "Clara Teste",
                "clara@example.com",
                encoder.encode("Teste123456")
        );
    }

    /**
     * Salva a usuária e limpa o contexto de persistência
     * para que a próxima consulta recupere os dados do banco.
     */
    private Usuario salvarUsuario() {

        Usuario usuario = usuarioRepository.save(criarUsuario());

        entityManager.flush();
        entityManager.clear();

        return usuario;
    }

    // =====================================================
    // TESTE 01 - SALVAR USUÁRIA
    // =====================================================

    @Test
    void deveSalvarUsuarioNoBanco() {

        Usuario usuario = salvarUsuario();

        // Busca novamente o registro pelo ID
        Optional<Usuario> resultado =
                usuarioRepository.findById(usuario.getId());

        assertTrue(resultado.isPresent());

        Usuario usuarioSalvo = resultado.get();

        assertNotNull(usuarioSalvo.getId());

        assertEquals(
                "Clara Teste",
                usuarioSalvo.getNomeCompleto()
        );

        assertEquals(
                "clara@example.com",
                usuarioSalvo.getEmail()
        );

        assertNotNull(usuarioSalvo.getDataCadastro());

        // Confirma que o hash foi armazenado corretamente
        assertNotEquals(
                "Teste123456",
                usuarioSalvo.getSenha()
        );

        assertTrue(
                encoder.matches("Teste123456", usuarioSalvo.getSenha())
        );
    }

    // =====================================================
    // TESTE 02 - BUSCAR USUÁRIA PELO E-MAIL
    // =====================================================

    @Test
    void deveBuscarUsuarioPorEmail() {

        Usuario usuario = salvarUsuario();

        Optional<Usuario> resultado =
                usuarioRepository.findByEmail("clara@example.com");

        assertTrue(resultado.isPresent());

        assertEquals(
                usuario.getId(),
                resultado.get().getId()
        );

        assertEquals(
                "Clara Teste",
                resultado.get().getNomeCompleto()
        );
    }

    // =====================================================
    // TESTE 03 - BUSCAR E-MAIL INEXISTENTE
    // =====================================================

    @Test
    void deveRetornarVazioParaEmailInexistente() {

        Optional<Usuario> resultado =
                usuarioRepository.findByEmail(
                        "inexistente@example.com"
                );

        assertTrue(resultado.isEmpty());
    }

    // =====================================================
    // TESTE 04 - IMPEDIR E-MAIL DUPLICADO
    // =====================================================

    @Test
    void deveImpedirEmailDuplicado() {

        // Salva a primeira usuária
        salvarUsuario();

        // Cria outra usuária com o mesmo e-mail
        Usuario usuarioDuplicado = new Usuario(
                "Outra Usuária",
                "clara@example.com",
                encoder.encode("OutraSenha123")
        );

        // Confirma que o PostgreSQL rejeita a duplicidade
        assertThatThrownBy(() -> {

            usuarioRepository.save(usuarioDuplicado);

            entityManager.flush();

        }).rootCause()
                .isInstanceOfSatisfying(
                        SQLException.class,
                        erro -> assertEquals("23505", erro.getSQLState())
                );
    }

    // =====================================================
    // TESTE 05 - ATUALIZAR USUÁRIA
    // =====================================================

    @Test
    void deveAtualizarNomeUsuario() {

        Usuario usuario = salvarUsuario();

        // Altera o nome da usuária
        usuario.setNomeCompleto("Clara Atualizada");

        usuarioRepository.save(usuario);

        entityManager.flush();
        entityManager.clear();

        // Consulta o registro atualizado
        Optional<Usuario> resultado =
                usuarioRepository.findById(usuario.getId());

        assertTrue(resultado.isPresent());

        assertEquals(
                "Clara Atualizada",
                resultado.get().getNomeCompleto()
        );

        // Confirma que o e-mail permaneceu igual
        assertEquals(
                "clara@example.com",
                resultado.get().getEmail()
        );
    }

    // =====================================================
    // TESTE 06 - EXCLUIR USUÁRIA
    // =====================================================

    @Test
    void deveExcluirUsuario() {

        Usuario usuario = salvarUsuario();

        // Exclui a usuária
        usuarioRepository.deleteById(usuario.getId());

        entityManager.flush();
        entityManager.clear();

        // Confirma que o registro foi removido
        Optional<Usuario> resultado =
                usuarioRepository.findById(usuario.getId());

        assertTrue(resultado.isEmpty());
    }
}