package com.lunail.lunail_api.service;

import com.lunail.lunail_api.exception.DadosInvalidosException;
import com.lunail.lunail_api.model.Acabamento;
import com.lunail.lunail_api.repository.AcabamentoRepository;

import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Responsável pelas regras de negócio relacionadas
 * ao cadastro e à listagem dos acabamentos dos esmaltes.
 */
@Service
public class AcabamentoService {

    // Comunicação com o banco de dados
    private final AcabamentoRepository acabamentoRepository;

    // Injeção de dependência pelo construtor
    public AcabamentoService(AcabamentoRepository acabamentoRepository) {
        this.acabamentoRepository = acabamentoRepository;
    }

    // =====================================================
    // CADASTRO DE ACABAMENTO
    // =====================================================

    /**
     * Cadastra um novo acabamento após validar
     * o nome e a descrição opcional.
     */
    public Acabamento cadastrar(String nomeAcabamento, String descricao) {

        // Verifica se o nome foi preenchido
        if (nomeAcabamento == null || nomeAcabamento.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o nome do acabamento."
            );
        }

        // Remove espaços desnecessários
        nomeAcabamento = nomeAcabamento.trim();

        // Verifica o limite de caracteres do nome
        if (nomeAcabamento.length() > 50) {
            throw new DadosInvalidosException(
                    "O nome do acabamento deve possuir no máximo 50 caracteres."
            );
        }

        // A descrição é opcional
        if (descricao != null) {

            // Remove espaços desnecessários
            descricao = descricao.trim();

            // Converte descrições vazias para null
            if (descricao.isBlank()) {
                descricao = null;
            }

            // Verifica o limite de caracteres da descrição
            else if (descricao.length() > 255) {
                throw new DadosInvalidosException(
                        "A descrição deve possuir no máximo 255 caracteres."
                );
            }
        }

        // Cria o objeto acabamento
        Acabamento acabamento = new Acabamento(
                nomeAcabamento,
                descricao
        );

        // Salva e retorna o acabamento cadastrado
        return acabamentoRepository.save(acabamento);
    }

    // =====================================================
    // LISTAGEM DE ACABAMENTOS
    // =====================================================

    /**
     * Retorna todos os acabamentos cadastrados no sistema.
     */
    public List<Acabamento> listar() {

        return acabamentoRepository.findAll();
    }
}