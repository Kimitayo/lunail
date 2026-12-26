package com.lunail.lunail_api.exception;

/**
 * Exceção personalizada lançada quando as credenciais
 * fornecidas durante o login são inválidas.
 *
 * Utilizamos a mesma mensagem para e-mail inexistente
 * e senha incorreta por motivos de segurança.
 */
public class CredenciaisInvalidasException extends RuntimeException {

    // Construtor da exceção
    public CredenciaisInvalidasException() {
        super("E-mail ou senha incorretos.");
    }
}