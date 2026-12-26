package com.lunail.lunail_api.service;

import com.lunail.lunail_api.exception.DadosInvalidosException;
import com.lunail.lunail_api.model.Marca;
import com.lunail.lunail_api.model.TipoEsmalte;
import com.lunail.lunail_api.repository.MarcaRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Locale;

/**
 * Responsável pelas regras de negócio relacionadas
 * ao cadastro e à listagem das marcas de esmaltes.
 */
@Service
public class MarcaService {

    // Comunicação com o banco de dados
    private final MarcaRepository marcaRepository;

    // Injeção de dependência pelo construtor
    public MarcaService(MarcaRepository marcaRepository) {
        this.marcaRepository = marcaRepository;
    }

    // =====================================================
    // CADASTRO DE MARCA
    // =====================================================

    /**
     * Cadastra uma nova marca de esmalte.
     */
    public Marca cadastrar(String nome, String tipo) {

        // Verifica se o nome foi preenchido
        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o nome da marca."
            );
        }

        // Remove espaços desnecessários
        nome = nome.trim();

        // Verifica o limite de caracteres definido no banco
        if (nome.length() > 100) {
            throw new DadosInvalidosException(
                    "O nome da marca deve possuir no máximo 100 caracteres."
            );
        }

        // Verifica se o tipo foi preenchido
        if (tipo == null || tipo.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o tipo de esmalte da marca."
            );
        }

        // Converte o texto recebido para o enum TipoEsmalte
        TipoEsmalte tipoEsmalte = converterTipo(tipo);

        // Cria o objeto marca
        Marca marca = new Marca(nome, tipoEsmalte);

        // Salva e retorna a marca cadastrada
        return marcaRepository.save(marca);
    }

    // =====================================================
    // LISTAGEM DE MARCAS
    // =====================================================

    /**
     * Retorna todas as marcas cadastradas no sistema.
     */
    public List<Marca> listar() {

        return marcaRepository.findAll();
    }

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    /**
     * Converte o tipo recebido em texto para o enum
     * TipoEsmalte e trata valores inválidos.
     */
    private TipoEsmalte converterTipo(String tipo) {

        try {
            return TipoEsmalte.valueOf(
                    tipo.trim().toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException ex) {

            throw new DadosInvalidosException(
                    "Tipo de esmalte inválido. Utilize ARTESANAL ou INDUSTRIAL."
            );
        }
    }
}