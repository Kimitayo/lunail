package com.lunail.lunail_api.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Responsável por capturar as exceções lançadas durante
 * as requisições da API e retornar respostas HTTP
 * padronizadas para o frontend.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    // =====================================================
    // ERROS DE VALIDAÇÃO DOS DTOs
    // =====================================================

    /**
     * Captura os erros gerados pelas anotações de validação
     * dos DTOs e identifica os campos inválidos.
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, Object>> tratarValidacao(
            MethodArgumentNotValidException ex) {

        // Armazena o nome de cada campo e sua mensagem de erro
        Map<String, String> campos = new LinkedHashMap<>();

        // Percorre os erros encontrados durante a validação
        for (FieldError erro : ex.getBindingResult().getFieldErrors()) {

            String campo = erro.getField();
            String mensagem = erro.getDefaultMessage();

            // Prioriza mensagens de preenchimento obrigatório
            if ("NotBlank".equals(erro.getCode())
                    || "NotNull".equals(erro.getCode())) {

                campos.put(campo, mensagem);

            } else {

                // Evita sobrescrever uma mensagem já registrada
                campos.putIfAbsent(campo, mensagem);
            }
        }

        // Monta a resposta com os campos inválidos
        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("dataHora", LocalDateTime.now());
        resposta.put("status", HttpStatus.BAD_REQUEST.value());
        resposta.put("erro", HttpStatus.BAD_REQUEST.getReasonPhrase());
        resposta.put("mensagem", "Verifique os campos informados.");
        resposta.put("campos", campos);

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(resposta);
    }

    // =====================================================
    // EXCEÇÕES PERSONALIZADAS
    // =====================================================

    /**
     * Trata tentativas de cadastro com e-mail já existente.
     * HTTP 409 - Conflict
     */
    @ExceptionHandler(EmailJaCadastradoException.class)
    public ResponseEntity<Map<String, Object>> tratarEmailJaCadastrado(
            EmailJaCadastradoException ex) {

        return criarRespostaErro(
                HttpStatus.CONFLICT,
                ex.getMessage()
        );
    }

    /**
     * Trata tentativas de login com credenciais inválidas.
     * HTTP 401 - Unauthorized
     */
    @ExceptionHandler(CredenciaisInvalidasException.class)
    public ResponseEntity<Map<String, Object>> tratarCredenciaisInvalidas(
            CredenciaisInvalidasException ex) {

        return criarRespostaErro(
                HttpStatus.UNAUTHORIZED,
                ex.getMessage()
        );
    }

    /**
     * Trata dados inválidos informados pela usuária.
     * HTTP 400 - Bad Request
     */
    @ExceptionHandler(DadosInvalidosException.class)
    public ResponseEntity<Map<String, Object>> tratarDadosInvalidos(
            DadosInvalidosException ex) {

        return criarRespostaErro(
                HttpStatus.BAD_REQUEST,
                ex.getMessage()
        );
    }

    /**
     * Trata recursos não encontrados no banco de dados.
     * HTTP 404 - Not Found
     */
    @ExceptionHandler(RecursoNaoEncontradoException.class)
    public ResponseEntity<Map<String, Object>> tratarRecursoNaoEncontrado(
            RecursoNaoEncontradoException ex) {

        return criarRespostaErro(
                HttpStatus.NOT_FOUND,
                ex.getMessage()
        );
    }

    // =====================================================
    // EXCEÇÕES DO BANCO DE DADOS
    // =====================================================

    /**
     * Trata violações das restrições de integridade
     * definidas no banco de dados PostgreSQL.
     */
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, Object>> tratarIntegridadeBanco(
            DataIntegrityViolationException ex) {

        Throwable causa = ex;

        // Percorre as causas da exceção até encontrar
        // o erro original retornado pelo banco de dados
        while (causa != null) {

            if (causa instanceof SQLException sqlException) {

                String codigoErro = sqlException.getSQLState();

                // Violação de restrição UNIQUE
                if ("23505".equals(codigoErro)) {

                    return criarRespostaErro(
                            HttpStatus.CONFLICT,
                            "Já existe um registro com os dados informados."
                    );
                }

                // Violação de chave estrangeira
                if ("23503".equals(codigoErro)) {

                    return criarRespostaErro(
                            HttpStatus.CONFLICT,
                            "Não foi possível realizar a operação devido "
                                    + "a um registro relacionado."
                    );
                }
            }

            causa = causa.getCause();
        }

        // Erros de integridade não identificados
        return criarRespostaErro(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Não foi possível concluir a operação no banco de dados."
        );
    }

    // =====================================================
    // MÉTODO AUXILIAR
    // =====================================================

    /**
     * Padroniza a estrutura das respostas de erro
     * enviadas ao frontend.
     */
    private ResponseEntity<Map<String, Object>> criarRespostaErro(
            HttpStatus status, String mensagem) {

        Map<String, Object> resposta = new LinkedHashMap<>();

        resposta.put("dataHora", LocalDateTime.now());
        resposta.put("status", status.value());
        resposta.put("erro", status.getReasonPhrase());
        resposta.put("mensagem", mensagem);

        return ResponseEntity
                .status(status)
                .body(resposta);
    }
}