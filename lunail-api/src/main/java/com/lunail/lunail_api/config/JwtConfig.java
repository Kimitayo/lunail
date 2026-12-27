package com.lunail.lunail_api.config;

import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Objects;

/**
 * Configuração centralizada dos componentes JWT do Lunail.
 *
 * Responsável por carregar a chave secreta,
 * configurar a assinatura dos tokens e definir
 * as regras de validação.
 */
@Configuration
public class JwtConfig {

    // Identificação da aplicação emissora dos tokens
    public static final String ISSUER = "lunail-api";

    // Identificação do destinatário dos tokens
    public static final String AUDIENCE = "lunail-api";

    // =====================================================
    // CONFIGURAÇÃO DA CHAVE SECRETA
    // =====================================================

    @Bean
    public SecretKey jwtSecretKey(
            @Value("${LUNAIL_JWT_SECRET}") String segredo) {

        // Converte o segredo armazenado em Base64 para bytes
        byte[] chaveDecodificada;

        try {

            chaveDecodificada = Base64.getDecoder().decode(segredo);

        } catch (IllegalArgumentException ex) {

            throw new IllegalStateException(
                    "A chave JWT não possui um formato Base64 válido."
            );
        }

        // Verifica o tamanho mínimo necessário para HS512
        if (chaveDecodificada.length < 64) {

            throw new IllegalStateException(
                    "A chave JWT deve possuir pelo menos 64 bytes."
            );
        }

        // Cria a chave utilizada para assinatura e validação
        return new SecretKeySpec(
                chaveDecodificada,
                "HmacSHA512"
        );
    }

    // =====================================================
    // CONFIGURAÇÃO DO ASSINADOR DE TOKENS
    // =====================================================

    @Bean
    public JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {

        return new NimbusJwtEncoder(
                new ImmutableSecret<>(jwtSecretKey)
        );
    }

    // =====================================================
    // CONFIGURAÇÃO DO VALIDADOR DE TOKENS
    // =====================================================

    @Bean
    public JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {

        // Configura o algoritmo permitido para validação
        NimbusJwtDecoder decoder = NimbusJwtDecoder
                .withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS512)
                .build();

        // Exige que o token possua uma data de expiração
        JwtClaimValidator<Instant> validarExpiracao =
                new JwtClaimValidator<>(
                        "exp",
                        Objects::nonNull
                );

        // Verifica se o token foi destinado à API do Lunail
        JwtClaimValidator<List<String>> validarDestinatario =
                new JwtClaimValidator<>(
                        "aud",
                        destinatarios -> destinatarios != null
                                && destinatarios.contains(AUDIENCE)
                );

        // Exige a identificação da usuária no token
        JwtClaimValidator<String> validarUsuario =
                new JwtClaimValidator<>(
                        "sub",
                        identificador -> identificador != null
                                && !identificador.isBlank()
                );

        // Aplica todas as regras de validação
        decoder.setJwtValidator(
                new DelegatingOAuth2TokenValidator<Jwt>(
                        JwtValidators.createDefaultWithIssuer(ISSUER),
                        validarExpiracao,
                        validarDestinatario,
                        validarUsuario
                )
        );

        return decoder;
    }
}