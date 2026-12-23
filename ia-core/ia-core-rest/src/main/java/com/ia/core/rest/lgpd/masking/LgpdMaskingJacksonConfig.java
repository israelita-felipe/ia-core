package com.ia.core.rest.lgpd.masking;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração que registra o {@link LgpdMaskingJacksonModule} no contexto.
 * <p>
 * O Spring Boot incorpora automaticamente ao mapper os beans do tipo
 * {@code tools.jackson.databind.JacksonModule}, de forma que o mascaramento
 * vale para as respostas REST sem alterar a configuração padrão de Jackson.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Configuration
public class LgpdMaskingJacksonConfig {

    /**
     * Disponibiliza o módulo de mascaramento LGPD para o mapper do Spring Boot.
     *
     * @return módulo de mascaramento LGPD
     */
    @Bean
    public LgpdMaskingJacksonModule lgpdMaskingJacksonModule() {
        return new LgpdMaskingJacksonModule();
    }
}
