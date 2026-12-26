package com.lunail.lunail_api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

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

            // Informações gerais da API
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

            // Define a estrutura padrão das respostas de erro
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
                            .example("Dados inválidos.")
            );

            respostaErro.setRequired(
                    List.of("dataHora", "status", "erro", "mensagem")
            );

            // Registra o modelo de erro no Swagger
            openApi.getComponents().addSchemas(
                    "RespostaErro",
                    respostaErro
            );

            // Evita erros caso não existam rotas cadastradas
            if (openApi.getPaths() == null) {
                return;
            }

            // Percorre todos os endpoints documentados
            openApi.getPaths().values().forEach(path ->
                    path.readOperations().forEach(operation -> {

                        if (operation.getResponses() == null) {
                            return;
                        }

                        // Identifica as respostas de erro
                        operation.getResponses().forEach((codigo, resposta) -> {

                            if (!codigo.matches("[45][0-9]{2}")) {
                                return;
                            }

                            int status = Integer.parseInt(codigo);

                            HttpStatus httpStatus = HttpStatus.resolve(status);

                            if (httpStatus == null) {
                                return;
                            }

                            // Cria um exemplo adequado ao código HTTP
                            Map<String, Object> exemplo = Map.of(
                                    "dataHora", "2026-12-26T15:30:00",
                                    "status", status,
                                    "erro", httpStatus.getReasonPhrase(),
                                    "mensagem", resposta.getDescription() != null
                                            ? resposta.getDescription()
                                            : "Erro na requisição."
                            );

                            // Associa o modelo de erro à resposta
                            resposta.setContent(
                                    new Content().addMediaType(
                                            "application/json",
                                            new MediaType()
                                                    .schema(
                                                            new Schema<>()
                                                                    .$ref("#/components/schemas/RespostaErro")
                                                    )
                                                    .example(exemplo)
                                    )
                            );
                        });
                    })
            );
        };
    }
}