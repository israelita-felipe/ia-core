package com.ia.core.security.service.lgpd;

import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Escopo de execução da auditoria de leitura LGPD.
 * <p>
 * Guarda duas informações:
 * <ul>
 *   <li><b>Profundidade</b> (ThreadLocal): apenas a chamada de leitura mais
 *       externa audita. Quando um serviço seguro chama outro serviço seguro
 *       durante a mesma leitura, a chamada aninhada não gera registro extra.</li>
 *   <li><b>Deduplicação por requisição</b>: a mesma leitura (chave
 *       operação + tipo + ids) repetida na mesma requisição gera um único
 *       registro. Durante uma requisição HTTP o conjunto fica nos atributos da
 *       requisição (descartado pelo container ao final); fora dela, fica em um
 *       ThreadLocal limpo quando a profundidade volta a zero.</li>
 * </ul>
 * Uso obrigatório em try-finally:
 * <pre>
 * boolean outermost = ReadAuditScope.enter();
 * try {
 *     // leitura e, se outermost, auditoria
 * } finally {
 *     ReadAuditScope.close();
 * }
 * </pre>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public final class ReadAuditScope {

    /**
     * Nome do atributo de requisição que mantém as chaves de leitura já
     * auditadas na requisição.
     */
    static final String REQUEST_SEEN_ATTRIBUTE = ReadAuditScope.class.getName() + ".SEEN";

    private static final ThreadLocal<Integer> DEPTH = new ThreadLocal<>();

    private static final ThreadLocal<Set<String>> THREAD_SEEN = new ThreadLocal<>();

    private ReadAuditScope() {
        throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
    }

    /**
     * Entra no escopo de leitura no thread atual.
     *
     * @return {@code true} quando esta é a leitura mais externa (deve auditar)
     */
    public static boolean enter() {
        int depth = depth();
        DEPTH.set(depth + 1);
        return depth == 0;
    }

    /**
     * Sai do escopo de leitura no thread atual. Deve ser chamado no
     * {@code finally} de cada {@link #enter()}.
     */
    public static void close() {
        int depth = depth();
        if (depth <= 1) {
            DEPTH.remove();
            if (requestAttributes() == null) {
                THREAD_SEEN.remove();
            }
        } else {
            DEPTH.set(depth - 1);
        }
    }

    /**
     * Marca uma chave de leitura como auditada.
     *
     * @param key chave que identifica a leitura (operação + tipo + ids)
     * @return {@code true} quando a chave ainda não havia sido auditada nesta
     * requisição (deve auditar); {@code false} quando é repetida
     */
    public static boolean markIfAbsent(String key) {
        if (key == null || key.isBlank()) {
            return true;
        }
        return seen().add(key);
    }

    /**
     * Indica a profundidade atual do escopo no thread.
     *
     * @return profundidade ({@code 0} fora de qualquer leitura)
     */
    public static int currentDepth() {
        return depth();
    }

    /**
     * Remove todo o estado do thread atual e da requisição em andamento
     * (usado principalmente por testes).
     */
    public static void clear() {
        DEPTH.remove();
        THREAD_SEEN.remove();
        RequestAttributes attributes = requestAttributes();
        if (attributes != null) {
            attributes.removeAttribute(REQUEST_SEEN_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
        }
    }

    private static int depth() {
        Integer value = DEPTH.get();
        return value == null ? 0 : value;
    }

    private static Set<String> seen() {
        RequestAttributes attributes = requestAttributes();
        if (attributes != null) {
            Object current = attributes.getAttribute(REQUEST_SEEN_ATTRIBUTE, RequestAttributes.SCOPE_REQUEST);
            if (current instanceof Set<?> set) {
                @SuppressWarnings("unchecked")
                Set<String> typed = (Set<String>) set;
                return typed;
            }
            Set<String> created = ConcurrentHashMap.newKeySet();
            attributes.setAttribute(REQUEST_SEEN_ATTRIBUTE, created, RequestAttributes.SCOPE_REQUEST);
            return created;
        }
        Set<String> set = THREAD_SEEN.get();
        if (set == null) {
            set = new HashSet<>();
            THREAD_SEEN.set(set);
        }
        return set;
    }

    private static RequestAttributes requestAttributes() {
        return RequestContextHolder.getRequestAttributes();
    }
}
