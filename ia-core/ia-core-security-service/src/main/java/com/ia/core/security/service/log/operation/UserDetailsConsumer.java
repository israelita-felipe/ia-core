package com.ia.core.security.service.log.operation;

import java.util.Map;

/**
 * Interface funcional que define os parâmetros que serão inseridos no mapa de
 * parâmetros para utilização do log de operação.
 * <p>
 * Este consumidor é usado para preencher o mapa de detalhes do usuário
 * ({@code AuditContext#getUserDetails()}) com o código e o nome do usuário
 * autenticado, extraídos do mecanismo de segurança em uso (ex.: token JWT).
 * A implementação concreta do resolvedor fica na configuração de cada
 * mecanismo de autenticação (ex.: {@code CoreRestSecurityConfig} para REST/JWT),
 * de modo que trocar o mecanismo não exige tocar nos handlers de auditoria.
 *
 * @param <ignored> parâmetro de tipo não utilizado (interface funcional)
 * @author Israel Araújo
 * @since 1.0.0
 * @see LogOperationService#setUserDetails(UserDetailsConsumer)
 * @see com.ia.core.security.service.lgpd.ContextBuilder#setUserDetails(UserDetailsConsumer)
 * @see com.ia.core.security.service.lgpd.DefaultContextBuilder
 */
@FunctionalInterface
public interface UserDetailsConsumer {

    /**
     * Aceita os dados do usuário autenticado e os deposita no mapa fornecido,
     * usando os rótulos de parâmetro informados.
     *
     * @param userCodeLabel rótulo para o parâmetro de código do usuário
     * @param userNameLabel rótulo para o parâmetro de nome do usuário
     * @param map           mapa de parâmetros a ser populado
     */
    void accept(String userCodeLabel, String userNameLabel,
                Map<String, Object> map);
}
