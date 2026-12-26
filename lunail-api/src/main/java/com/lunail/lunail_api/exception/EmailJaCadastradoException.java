package com.lunail.lunail_api.exception;

/**
 * Exceção personalizada lançada quando uma usuária
 * tenta cadastrar um e-mail que já existe no banco.
 */
public class EmailJaCadastradoException extends RuntimeException {

    // Construtor da exceção
    public EmailJaCadastradoException() {
        super("Este e-mail já está cadastrado.");
    }
}