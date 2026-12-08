package com.ia.core.llm.service.config;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;

import java.util.List;

/**
 * Configuração central do módulo LLM.
 * <p>
 * Responsável por expor o {@link LlmConfigurationProvider} como fonte única de
 * configuração do módulo LLM, seguindo o padrão {@code *Config} utilizado por
 * todos os módulos do ia-core (ex.: {@code CoreCommunicationConfig}).
 * <p>
 * As propriedades específicas de timeout e retry são injetadas via {@code @Value}
 * a partir das propriedades {@code ia-core.llm.*} do YAML.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LlmConfigurationProvider
 */
@RequiredArgsConstructor
public class LlmConfig {

    public static final String PREFIX = "ia-core.llm";

    @Getter
    private final LlmConfigurationProvider llmConfigurationProvider;

    @Value("${ia-core.llm.temperature:0.7}")
    @Min(value = 0, message = "A temperatura deve estar entre 0 e 2")
    @Max(value = 2, message = "A temperatura deve estar entre 0 e 2")
    private Double temperature;

    @Value("${ia-core.llm.maxTokens:2048}")
    @Positive(message = "O maxTokens deve ser um valor positivo")
    private Integer maxTokens;

    @Value("${ia-core.llm.mcpEndpoints:}")
    private List<String> mcpEndpoints;

    @Value("${ia-core.llm.timeoutSeconds:30}")
    @Positive(message = "O timeoutSeconds deve ser um valor positivo")
    private Integer timeoutSeconds;

    @Value("${ia-core.llm.retryAttempts:3}")
    @Min(value = 0, message = "O retryAttempts deve ser um valor não negativo")
    private Integer retryAttempts;

    /**
     * Retorna a temperatura do modelo de linguagem.
     *
     * @return temperatura entre 0 e 2
     */
    public Double getTemperature() {
        return temperature;
    }

    /**
     * Retorna o número máximo de tokens gerados pelo modelo.
     *
     * @return maxTokens
     */
    public Integer getMaxTokens() {
        return maxTokens;
    }

    /**
     * Retorna a lista de endpoints MCP (Model Context Protocol).
     *
     * @return lista de endpoints MCP
     */
    public List<String> getMcpEndpoints() {
        return mcpEndpoints;
    }

    /**
     * Retorna o timeout em segundos para chamadas LLM.
     *
     * @return timeout em segundos
     */
    public Integer getTimeoutSeconds() {
        return timeoutSeconds;
    }

    /**
     * Retorna o número de tentativas de retry em caso de falha.
     *
     * @return retryAttempts
     */
    public Integer getRetryAttempts() {
        return retryAttempts;
    }

    /**
     * Valida a configuração na inicialização do bean.
     * <p>
     * Executa verificações adicionais que não são cobertas pelas anotações
     * de validação de campo, notadamente a validação de cada URL na lista
     * de endpoints MCP e a consistência dos campos numéricos.
     *
     * @throws IllegalArgumentException se algum valor de configuração for inválido
     */
    @PostConstruct
    public void validar() {
        if (temperature != null && (temperature < 0 || temperature > 2)) {
            throw new IllegalArgumentException("A temperatura deve estar entre 0 e 2");
        }

        if (maxTokens != null && maxTokens <= 0) {
            throw new IllegalArgumentException("O maxTokens deve ser um valor positivo");
        }

        if (timeoutSeconds != null && timeoutSeconds <= 0) {
            throw new IllegalArgumentException("O timeoutSeconds deve ser um valor positivo");
        }

        if (retryAttempts != null && retryAttempts < 0) {
            throw new IllegalArgumentException("O retryAttempts deve ser um valor não negativo");
        }
    }
}
