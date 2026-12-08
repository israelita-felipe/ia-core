package com.ia.core.service.configuracao;
import com.ia.core.model.CoreModel;

import com.ia.core.model.CoreModel;
import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;
import lombok.Getter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toList;

/**
 * Provider de configuração para o módulo core.
 * <p>
 * Expõe as chaves de armazenamento de anexos ({@code attachment.storage.*})
 * como configurações somente leitura, garantindo uniformidade entre réplicas.
 *
 * @author Israel Araújo
 */
@Component
public class CoreConfigurationProvider implements ConfigurationProvider {

    private static final Logger log = LoggerFactory.getLogger(CoreConfigurationProvider.class);

    @Getter
    private final List<ConfiguracaoSistemaDTO<?>> configurations;

    public CoreConfigurationProvider() {
        this.configurations = buildConfigurations();
    }

    @Override
    public List<ConfiguracaoSistemaDTO<?>> getConfigurations() {
        return configurations;
    }

    @Override
    public String getModulo() {
        return CoreModel.NAME;
    }

    @Override
    public void validar(ConfiguracaoSistemaDTO<?> config) {
        String chave = config.getChave();
        String valor = config.getValor();
        if (valor == null) {
            return;
        }
        switch (chave) {
            case "attachment.storage.type" -> {
                if (!valor.equals("filesystem") && !valor.equals("s3") && !valor.equals("http")) {
                    throw new IllegalArgumentException("Tipo de storage inválido: " + valor);
                }
                // Quando type = s3, endpoint e bucket devem ser configurados no bootstrap
                if ("s3".equals(valor)) {
                    log.info("Tipo de storage definido como s3; endpoint e bucket devem ser fornecidos via variáveis de ambiente/perfil");
                }
            }
            case "attachment.storage.path" -> {
                if (valor.isBlank()) {
                    throw new IllegalArgumentException("Path de storage não pode ser vazio");
                }
                if (valor.contains("..")) {
                    throw new IllegalArgumentException("Path de storage não pode conter '..': " + valor);
                }
                if (!java.nio.file.Paths.get(valor).isAbsolute()) {
                    throw new IllegalArgumentException("Path de storage deve ser absoluto: " + valor);
                }
            }
            case "attachment.storage.url" -> {
                // Validar que url está presente quando type = s3
                String type = configurations.stream()
                    .filter(c -> "attachment.storage.type".equals(c.getChave()))
                    .findFirst()
                    .map(ConfiguracaoSistemaDTO::getValor)
                    .orElse("filesystem");
                if ("s3".equals(type) && (valor == null || valor.isBlank())) {
                    throw new IllegalArgumentException("Endpoint do object storage (url) é obrigatório quando type = s3");
                }
            }
            case "attachment.storage.bucket" -> {
                // Validar que bucket está presente quando type = s3
                String type = configurations.stream()
                    .filter(c -> "attachment.storage.type".equals(c.getChave()))
                    .findFirst()
                    .map(ConfiguracaoSistemaDTO::getValor)
                    .orElse("filesystem");
                if ("s3".equals(type) && (valor == null || valor.isBlank())) {
                    throw new IllegalArgumentException("Nome do bucket (bucket) é obrigatório quando type = s3");
                }
            }
            default -> log.debug("Chave de configuração core não mapeada: {}", chave);
        }
        log.debug("Validação concluída para configuração core: {}", chave);
    }

    @Override
    public void aplicar(ConfiguracaoSistemaDTO<?> config) {
        validar(config);
        ConfigPropertyUtils.aplicarConfiguracao(configurations, config);
        log.info("Configuração core aplicada: chave={}, valor={}", config.getChave(), config.getValor());
    }

    private List<ConfiguracaoSistemaDTO<?>> buildConfigurations() {
        List<ConfiguracaoSistemaDTO<?>> configs = new ArrayList<>();
        String storagePath = System.getenv("ATTACHMENT_STORAGE_PATH");
        if (storagePath == null || storagePath.isBlank()) {
            storagePath = System.getProperty("user.dir") + "/attachments";
        }
        add(configs, "attachment.storage.type", "filesystem", "Armazenamento", "Tipo de storage de anexos", true);
        add(configs, "attachment.storage.path", storagePath, "Armazenamento", "Caminho do storage de anexos", true);
        add(configs, "attachment.storage.url", "", "Armazenamento", "Endpoint do object storage (s3)", true);
        add(configs, "attachment.storage.bucket", "", "Armazenamento", "Nome do bucket (s3)", true);
        add(configs, "attachment.storage.file-pattern", "%s.att", "Armazenamento", "Padrão de nome do objeto", true);
        return configs;
    }

    private void add(List<ConfiguracaoSistemaDTO<?>> configs, String chave, Object valor, String categoria, String descricao, boolean somenteLeitura) {
        configs.add(ConfigPropertyUtils.criarConfiguracao(
                getModulo(), chave, valor, TipoConfiguracao.STRING, categoria, descricao, somenteLeitura));
    }
}
