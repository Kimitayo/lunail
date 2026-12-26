package com.lunail.lunail_api.service;

import com.lunail.lunail_api.exception.DadosInvalidosException;
import com.lunail.lunail_api.model.Cor;
import com.lunail.lunail_api.repository.CorRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Responsável pelas regras de negócio relacionadas
 * ao cadastro e à listagem das cores dos esmaltes.
 */
@Service
public class CorService {

    // Comunicação com o banco de dados
    private final CorRepository corRepository;

    // Injeção de dependência pelo construtor
    public CorService(CorRepository corRepository) {
        this.corRepository = corRepository;
    }

    // =====================================================
    // CADASTRO DE COR
    // =====================================================

    /**
     * Cadastra uma nova cor após validar o nome
     * e o código hexadecimal.
     */
    public Cor cadastrar(String nomeCor, String hexadecimal) {

        // Verifica se o nome da cor foi preenchido
        if (nomeCor == null || nomeCor.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o nome da cor."
            );
        }

        // Remove espaços desnecessários
        nomeCor = nomeCor.trim();

        // Verifica o limite de caracteres definido no banco
        if (nomeCor.length() > 100) {
            throw new DadosInvalidosException(
                    "O nome da cor deve possuir no máximo 100 caracteres."
            );
        }

        // Verifica se o código hexadecimal foi preenchido
        if (hexadecimal == null || hexadecimal.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o código hexadecimal da cor."
            );
        }

        // Remove espaços e padroniza em letras maiúsculas
        hexadecimal = hexadecimal.trim().toUpperCase(Locale.ROOT);

        // Valida o formato do código hexadecimal
        if (!hexadecimal.matches("^#[0-9A-F]{6}$")) {
            throw new DadosInvalidosException(
                    "Código hexadecimal inválido. Utilize o formato #RRGGBB."
            );
        }

        // Cria o objeto cor
        Cor cor = new Cor(nomeCor, hexadecimal);

        // Salva e retorna a cor cadastrada
        return corRepository.save(cor);
    }

    // =====================================================
    // LISTAGEM DE CORES
    // =====================================================

    /**
     * Retorna todas as cores cadastradas no sistema.
     */
    public List<Cor> listar() {

        return corRepository.findAll();
    }
}