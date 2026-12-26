package com.lunail.lunail_api.service;

import com.lunail.lunail_api.exception.DadosInvalidosException;
import com.lunail.lunail_api.exception.RecursoNaoEncontradoException;

import com.lunail.lunail_api.model.*;
import com.lunail.lunail_api.repository.*;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;

/**
 * Responsável pelas regras de negócio relacionadas
 * ao gerenciamento da coleção de esmaltes.
 */
@Service
public class EsmalteService {

    // Repositórios utilizados para comunicação com o banco
    private final EsmalteRepository esmalteRepository;
    private final UsuarioRepository usuarioRepository;
    private final MarcaRepository marcaRepository;
    private final CorRepository corRepository;
    private final AcabamentoRepository acabamentoRepository;

    // Injeção de dependências pelo construtor
    public EsmalteService(EsmalteRepository esmalteRepository,
                          UsuarioRepository usuarioRepository,
                          MarcaRepository marcaRepository,
                          CorRepository corRepository,
                          AcabamentoRepository acabamentoRepository) {

        this.esmalteRepository = esmalteRepository;
        this.usuarioRepository = usuarioRepository;
        this.marcaRepository = marcaRepository;
        this.corRepository = corRepository;
        this.acabamentoRepository = acabamentoRepository;
    }

    // =====================================================
    // CADASTRO DE ESMALTE
    // =====================================================

    /**
     * Cadastra um novo esmalte na coleção da usuária.
     */
    public Esmalte cadastrar(String nome,
                             String marcaId,
                             LocalDate dataAquisicao,
                             String corId,
                             String acabamentoId,
                             String nivelEsmalte,
                             String usuarioId) {

        // Verifica o preenchimento dos campos obrigatórios
        if (nome == null || nome.isBlank() ||
                marcaId == null || marcaId.isBlank() ||
                dataAquisicao == null ||
                corId == null || corId.isBlank() ||
                acabamentoId == null || acabamentoId.isBlank() ||
                nivelEsmalte == null || nivelEsmalte.isBlank() ||
                usuarioId == null || usuarioId.isBlank()) {

            throw new DadosInvalidosException(
                    "Preencha todos os campos obrigatórios."
            );
        }

        // Verifica o limite de caracteres definido no banco
        if (nome.trim().length() > 100) {
            throw new DadosInvalidosException(
                    "O nome do esmalte deve possuir no máximo 100 caracteres."
            );
        }

        // Converte o nível informado para o enum correspondente
        NivelEsmalte nivel = converterNivel(nivelEsmalte);

        // Busca os registros relacionados ao esmalte
        Usuario usuario = buscarUsuario(usuarioId);

        Marca marca = marcaRepository.findById(marcaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Marca não encontrada."
                ));

        Cor cor = buscarCor(corId);

        Acabamento acabamento = acabamentoRepository.findById(acabamentoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Acabamento não encontrado."
                ));

        // Cria o objeto esmalte
        Esmalte novoEsmalte = new Esmalte(
                nome.trim(),
                marca,
                dataAquisicao,
                cor,
                acabamento,
                nivel,
                usuario
        );

        // Salva o esmalte no banco de dados
        return esmalteRepository.save(novoEsmalte);
    }

    // =====================================================
    // LISTAGEM DA COLEÇÃO
    // =====================================================

    /**
     * Retorna todos os esmaltes da coleção da usuária.
     */
    public List<Esmalte> listarColecao(String usuarioId) {

        Usuario usuario = buscarUsuario(usuarioId);

        return esmalteRepository.findByUsuario(usuario);
    }

    // =====================================================
    // FAVORITOS
    // =====================================================

    /**
     * Retorna todos os esmaltes marcados como favoritos.
     */
    public List<Esmalte> listarFavoritos(String usuarioId) {

        Usuario usuario = buscarUsuario(usuarioId);

        return esmalteRepository.findByUsuarioAndFavoritoTrue(usuario);
    }

    /**
     * Alterna o estado de favorito do esmalte.
     */
    public Esmalte favoritar(String id) {

        Esmalte esmalte = esmalteRepository.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Esmalte não encontrado."
                ));

        // Inverte o estado atual do favorito
        esmalte.setFavorito(!esmalte.isFavorito());

        return esmalteRepository.save(esmalte);
    }

    // =====================================================
    // FILTROS E PESQUISA
    // =====================================================

    /**
     * Filtra os esmaltes da coleção pela cor principal.
     */
    public List<Esmalte> filtrarPorCor(String usuarioId, String corId) {

        Usuario usuario = buscarUsuario(usuarioId);
        Cor cor = buscarCor(corId);

        return esmalteRepository.findByUsuarioAndCorPrincipal(
                usuario,
                cor
        );
    }

    /**
     * Pesquisa esmaltes pelo nome, permitindo buscas
     * parciais e ignorando letras maiúsculas e minúsculas.
     */
    public List<Esmalte> buscarPorNome(String usuarioId, String nome) {

        if (nome == null || nome.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe um nome para realizar a pesquisa."
            );
        }

        Usuario usuario = buscarUsuario(usuarioId);

        return esmalteRepository.findByUsuarioAndNomeContainingIgnoreCase(
                usuario,
                nome.trim()
        );
    }

    // =====================================================
    // MÉTODOS AUXILIARES
    // =====================================================

    /**
     * Busca uma usuária pelo identificador.
     */
    private Usuario buscarUsuario(String usuarioId) {

        if (usuarioId == null || usuarioId.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o identificador da usuária."
            );
        }

        return usuarioRepository.findById(usuarioId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Usuária não encontrada."
                ));
    }

    /**
     * Busca uma cor pelo identificador.
     */
    private Cor buscarCor(String corId) {

        if (corId == null || corId.isBlank()) {
            throw new DadosInvalidosException(
                    "Informe o identificador da cor."
            );
        }

        return corRepository.findById(corId)
                .orElseThrow(() -> new RecursoNaoEncontradoException(
                        "Cor não encontrada."
                ));
    }

    /**
     * Converte o nível recebido em texto para o enum
     * NivelEsmalte e trata valores inválidos.
     */
    private NivelEsmalte converterNivel(String nivelEsmalte) {

        try {
            return NivelEsmalte.valueOf(
                    nivelEsmalte.trim().toUpperCase(Locale.ROOT)
            );

        } catch (IllegalArgumentException ex) {

            throw new DadosInvalidosException(
                    "Nível inválido. Utilize CHEIO, MEDIO ou ACABANDO."
            );
        }
    }
}