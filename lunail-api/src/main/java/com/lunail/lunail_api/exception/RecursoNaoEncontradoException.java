package com.lunail.lunail_api.exception;

/**
 * Exceção personalizada lançada quando um recurso
 * solicitado não é encontrado no banco de dados.
 */
public class RecursoNaoEncontradoException extends RuntimeException {

    // Recebe uma mensagem identificando o recurso não encontrado
    public RecursoNaoEncontradoException(String mensagem) {
        super(mensagem);
    }
}