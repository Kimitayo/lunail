package com.lunail.lunail_api.exception;

/**
 * Exceção personalizada lançada quando os dados
 * informados pela usuária são inválidos ou não
 * atendem às regras de negócio da aplicação.
 */
public class DadosInvalidosException extends RuntimeException {

    // Recebe uma mensagem personalizada conforme o erro identificado
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}