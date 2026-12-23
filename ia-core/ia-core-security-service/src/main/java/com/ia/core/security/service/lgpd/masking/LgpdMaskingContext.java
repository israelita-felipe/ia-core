package com.ia.core.security.service.lgpd.masking;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

/**
 * Contexto de execução que restringe o mascaramento de respostas REST às
 * operações de listagem.
 * <p>
 * O {@link com.ia.core.security.service.ListSecuredBaseService#findAll} ativa o
 * contexto antes de consultar e o desativa no {@code finally}. Como a
 * serialização da resposta HTTP acontece depois do retorno do serviço, a
 * ativação também é registrada como atributo da requisição (quando existe uma
 * requisição em andamento), que é descartado pelo container ao final da
 * requisição. Requisições de detalhe/edição e de escrita nunca ativam o
 * contexto, portanto permanecem completas.
 * <p>
 * O estado é mantido em {@link ThreadLocal} com contador de profundidade, de
 * forma que chamadas aninhadas não desativam o mascaramento antes do tempo.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class LgpdMaskingContext {

    /**
     * Nome do atributo de request que mantém o mascaramento ativo durante a
     * serialização da resposta de listagem.
     */
    static final String REQUEST_ATTRIBUTE = LgpdMaskingContext.class.getName() + ".MASKING_ACTIVE";

    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    private LgpdMaskingContext() {
        throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
    }

    /**
     * Ativa o mascaramento no thread atual (e na requisição em andamento, se
     * houver).
     */
    public static void activate() {
        DEPTH.set(depth() + 1);
        RequestAttributes attributes = requestAttributes();
        if (attributes != null) {
            attributes.setAttribute(REQUEST_ATTRIBUTE, Boolean.TRUE, RequestAttributes.SCOPE_REQUEST);
        }
    }

    /**
     * Indica se o mascaramento está ativo no thread atual ou na requisição em
     * andamento.
     *
     * @return {@code true} quando o mascaramento deve ser aplicado
     */
    public static boolean isActive() {
        if (depth() > 0) {
            return true;
        }
        RequestAttributes attributes = requestAttributes();
        return attributes != null
            && Boolean.TRUE.equals(attributes.getAttribute(REQUEST_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST));
    }

    /**
     * Desativa uma ativação do thread atual. O atributo da requisição (quando
     * presente) permanece até o fim da requisição para cobrir a serialização da
     * resposta.
     */
    public static void deactivate() {
        int current = depth();
        if (current <= 1) {
            DEPTH.remove();
        } else {
            DEPTH.set(current - 1);
        }
    }

    /**
     * Remove todo o estado do thread atual e da requisição em andamento.
     */
    public static void clear() {
        DEPTH.remove();
        RequestAttributes attributes = requestAttributes();
        if (attributes != null) {
            attributes.removeAttribute(REQUEST_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        }
    }

    private static int depth() {
        Integer value = DEPTH.get();
        return value == null ? 0 : value;
    }

    private static RequestAttributes requestAttributes() {
        return RequestContextHolder.getRequestAttributes();
    }
}
