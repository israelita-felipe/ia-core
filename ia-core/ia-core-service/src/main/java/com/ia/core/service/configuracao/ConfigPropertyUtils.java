package com.ia.core.service.configuracao;

import com.ia.core.model.configuracao.TipoConfiguracao;
import com.ia.core.service.configuracao.dto.ConfiguracaoSistemaDTO;

import java.util.List;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Utilitário para simplificar a criação de providers de configuração.
 * <p>
 * Centraliza padrões repetidos como construção de DTOs de configuração,
 * conversão de valores e aplicação de propriedades.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class ConfigPropertyUtils {

    private ConfigPropertyUtils() {
    }

    /**
     * Cria um DTO de configuração com valores padrão.
     *
     * @param modulo         nome do módulo
     * @param chave          chave da configuração
     * @param valor          valor da configuração
     * @param tipo           tipo da configuração
     * @param categoria      categoria da configuração
     * @param descricao      descrição da configuração
     * @param somenteLeitura se a configuração é somente leitura
     * @return DTO de configuração criado
     */
    public static ConfiguracaoSistemaDTO<?> criarConfiguracao(
        String modulo, String chave, Object valor, TipoConfiguracao tipo,
        String categoria, String descricao, boolean somenteLeitura) {
        return ConfiguracaoSistemaDTO.builder()
            .modulo(modulo)
            .chave(chave)
            .valor(convertValue(valor))
            .tipo(tipo)
            .categoria(categoria)
            .descricao(descricao)
            .somenteLeitura(somenteLeitura)
            .build();
    }

    /**
     * Converte um valor para String, tratando null como string vazia.
     *
     * @param valor valor a ser convertido
     * @return string do valor ou string vazia se null
     */
    public static String convertValue(Object valor) {
        return valor != null ? String.valueOf(valor) : "";
    }

    /**
     * Aplica uma configuração em uma lista, atualizando se existir ou adicionando.
     *
     * @param configs lista de configurações
     * @param config  configuração a ser aplicada
     */
    public static void aplicarConfiguracao(List<ConfiguracaoSistemaDTO<?>> configs,
                                           ConfiguracaoSistemaDTO<?> config) {
        int index = configs.indexOf(config);
        if (index != -1) {
            configs.set(index, config);
        } else {
            configs.add(config);
        }
    }

    /**
     * Define uma propriedade em um Properties, tratando valores nulos.
     *
     * @param properties objeto Properties
     * @param key        chave da propriedade
     * @param value      valor da propriedade (pode ser null)
     */
    public static void setProperty(Properties properties, String key, String value) {
        if (value != null) {
            properties.setProperty(key, value);
        }
    }

    /**
     * Define uma propriedade booleana em um Properties.
     *
     * @param properties objeto Properties
     * @param key        chave da propriedade
     * @param value      valor booleano
     */
    public static void setBooleanProperty(Properties properties, String key, boolean value) {
        properties.setProperty(key, String.valueOf(value));
    }

    /**
     * Aplica uma lista de configurações em um objeto de propriedades,
     * usando um mapeamento de chave para setter.
     *
     * @param properties objeto Properties de destino
     * @param chave      chave da configuração
     * @param valor      valor da configuração
     * @paramSetter consumer que aplica o valor na propriedade
     */
    public static void aplicarPropriedade(Properties properties, String chave,
                                          String valor, Consumer<String> setter) {
        if (valor != null && !valor.isEmpty()) {
            setter.accept(valor);
        }
    }

    /**
     * Busca um valor de propriedade com fallback.
     *
     * @param supplier supplier que fornece o valor
     * @param fallback valor de fallback se supplier retornar null
     * @return valor ou fallback
     */
    public static String getValue(Supplier<String> supplier, String fallback) {
        String value = supplier.get();
        return value != null ? value : fallback;
    }

    /**
     * Valida se o valor é um boolean válido.
     *
     * @param valor valor a ser validado
     * @throws IllegalArgumentException se o valor não for um boolean válido
     */
    public static void requireBoolean(String valor) {
        if (valor != null && !valor.isEmpty()) {
            Boolean.parseBoolean(valor);
        }
    }

    /**
     * Valida se o valor é um inteiro dentro do intervalo especificado.
     *
     * @param valor valor a ser validado
     * @param min   valor mínimo permitido (inclusive)
     * @param max   valor máximo permitido (inclusive)
     * @param nome  nome do campo para mensagem de erro
     * @throws IllegalArgumentException se o valor não for um inteiro válido ou estiver fora do intervalo
     */
    public static void requireIntInRange(String valor, int min, int max, String nome) {
        if (valor != null && !valor.isEmpty()) {
            try {
                int value = Integer.parseInt(valor);
                if (value < min || value > max) {
                    throw new IllegalArgumentException(
                        "Valor deve estar entre " + min + " e " + max + ": " + valor);
                }
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException("Valor inválido para " + nome + ": " + valor);
            }
        }
    }
}
