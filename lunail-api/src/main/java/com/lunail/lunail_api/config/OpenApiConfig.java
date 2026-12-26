package com.lunail.lunail_api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MapSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Configuração centralizada da documentação
 * Swagger da API do Lunail.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenApiCustomizer configurarDocumentacao() {

        return openApi -> {

            // =====================================================
            // INFORMAÇÕES GERAIS DA API
            // =====================================================

            openApi.setInfo(
                    new Info()
                            .title("Lunail API")
                            .description("API de gerenciamento de coleções de esmaltes.")
                            .version("1.0.0")
            );

            // Cria os componentes caso ainda não existam
            if (openApi.getComponents() == null) {
                openApi.setComponents(new Components());
            }

            // =====================================================
            // MODELO PADRÃO DAS RESPOSTAS DE ERRO
            // =====================================================

            ObjectSchema respostaErro = new ObjectSchema();

            respostaErro.addProperty(
                    "dataHora",
                    new StringSchema()
                            .description("Data e hora do erro")
                            .example("2026-12-26T15:30:00")
            );

            respostaErro.addProperty(
                    "status",
                    new IntegerSchema()
                            .description("Código de status HTTP")
                            .example(400)
            );

            respostaErro.addProperty(
                    "erro",
                    new StringSchema()
                            .description("Categoria do erro")
                            .example("Bad Request")
            );

            respostaErro.addProperty(
                    "mensagem",
                    new StringSchema()
                            .description("Descrição do erro")
                            .example("Verifique os campos informados.")
            );

            // =====================================================
            // ERROS ESPECÍFICOS DOS CAMPOS
            // =====================================================

            MapSchema campos = new MapSchema();

            campos.setDescription(
                    "Mensagens de validação associadas aos campos inválidos."
            );

            campos.setAdditionalProperties(new StringSchema());

            campos.setExample(
                    Map.of(
                            "email", "Informe um e-mail válido.",
                            "senha", "Informe a senha."
                    )
            );

            respostaErro.addProperty("campos", campos);

            // Define os atributos obrigatórios da resposta
            respostaErro.setRequired(
                    List.of(
                            "dataHora",
                            "status",
                            "erro",
                            "mensagem"
                    )
            );

            // Registra o modelo de erro no Swagger
            openApi.getComponents().addSchemas(
                    "RespostaErro",
                    respostaErro
            );

            // =====================================================
            // DOCUMENTAÇÃO AUTOMÁTICA DOS ENDPOINTS
            // =====================================================

            if (openApi.getPaths() == null) {
                return;
            }

            // Percorre todas as rotas da API
            openApi.getPaths().forEach((rota, path) ->

                    path.readOperations().forEach(operation -> {

                        if (operation.getResponses() == null) {
                            return;
                        }

                        // Percorre as respostas de cada operação
                        operation.getResponses().forEach((codigo, resposta) -> {

                            // Identifica respostas HTTP 4xx e 5xx
                            if (!codigo.matches("[45][0-9]{2}")) {
                                return;
                            }

                            int status = Integer.parseInt(codigo);

                            HttpStatus httpStatus = HttpStatus.resolve(status);

                            if (httpStatus == null) {
                                return;
                            }

                            // Monta o exemplo da resposta de erro
                            Map<String, Object> exemplo = new LinkedHashMap<>();

                            exemplo.put(
                                    "dataHora",
                                    "2026-12-26T15:30:00"
                            );

                            exemplo.put("status", status);

                            exemplo.put(
                                    "erro",
                                    httpStatus.getReasonPhrase()
                            );

                            exemplo.put(
                                    "mensagem",
                                    resposta.getDescription() != null
                                            ? resposta.getDescription()
                                            : "Erro na requisição."
                            );

                            // Exemplos de erros de validação dos DTOs
                            if (status == 400 && operation == path.getPost()) {

                                Map<String, String> camposExemplo =
                                        obterCamposExemplo(rota);

                                if (!camposExemplo.isEmpty()) {

                                    exemplo.put(
                                            "mensagem",
                                            "Verifique os campos informados."
                                    );

                                    exemplo.put("campos", camposExemplo);
                                }
                            }

                            // Associa o modelo de erro à resposta
                            resposta.setContent(
                                    new Content().addMediaType(
                                            "application/json",
                                            new MediaType()
                                                    .schema(
                                                            new Schema<>()
                                                                    . $ref("#/components/schemas/RespostaErro")
                                                    )
                                                    .example(exemplo)
                                    )
                            );
                        });
                    })
            );
        };
    }

    // =====================================================
    // EXEMPLOS DE VALIDAÇÃO POR ENDPOINT
    // =====================================================

    /**
     * Retorna exemplos de campos inválidos
     * de acordo com a rota da API.
     */
    private Map<String, String> obterCamposExemplo(String rota) {

        return switch (rota) {

            case "/usuarios/cadastrar" -> Map.of(
                    "nomeCompleto", "Informe o nome completo.",
                    "email", "Informe um e-mail válido.",
                    "senha", "Informe a senha.",
                    "confirmarSenha", "Confirme a senha."
            );

            case "/usuarios/login" -> Map.of(
                    "email", "Informe um e-mail válido.",
                    "senha", "Informe a senha."
            );

            case "/marcas" -> Map.of(
                    "nome", "Informe o nome da marca.",
                    "tipo", "Tipo de esmalte inválido. Utilize ARTESANAL ou INDUSTRIAL."
            );

            case "/cores" -> Map.of(
                    "nomeCor", "Informe o nome da cor.",
                    "hexadecimal", "Código hexadecimal inválido. Utilize o formato #RRGGBB."
            );

            case "/acabamentos" -> Map.of(
                    "nomeAcabamento", "Informe o nome do acabamento.",
                    "descricao", "A descrição deve possuir no máximo 255 caracteres."
            );

            case "/esmaltes" -> Map.of(
                    "nome", "Informe o nome do esmalte.",
                    "marcaId", "Informe a marca do esmalte.",
                    "corId", "Informe a cor do esmalte.",
                    "acabamentoId", "Informe o acabamento do esmalte.",
                    "dataAquisicao", "Informe a data de aquisição.",
                    "nivelEsmalte", "Informe o nível do esmalte.",
                    "usuarioId", "Informe o identificador da usuária."
            );

            default -> Map.of();
        };
    }
}