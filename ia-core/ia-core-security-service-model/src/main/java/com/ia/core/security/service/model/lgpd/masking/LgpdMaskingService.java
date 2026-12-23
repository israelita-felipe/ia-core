package com.ia.core.security.service.model.lgpd.masking;

import com.ia.core.security.model.lgpd.annotations.MaskType;

/**
 * Algoritmos de mascaramento de valores textuais para exibição de dados
 * pessoais marcados com {@link com.ia.core.security.model.lgpd.annotations.LgpdPersonalData}.
 * <p>
 * Regras transversais:
 * <ul>
 *   <li>{@code null} retorna {@code null};</li>
 *   <li>valor vazio ou em branco retorna {@code ""} (exceto {@link MaskType#NONE});</li>
 *   <li>valores curtos demais para preservar as pontas caem para {@link MaskType#FULL};</li>
 *   <li>nenhuma entrada de usuário provoca exceção.</li>
 * </ul>
 * O resultado é determinístico e apenas de exibição: o valor original nunca é
 * alterado no objeto de origem.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see MaskType
 */
public final class LgpdMaskingService {

    private static final String MASK_CHARACTER = "*";

    private LgpdMaskingService() {
        throw new IllegalStateException("Classe utilitária - não deve ser instanciada");
    }

    /**
     * Mascara um valor conforme a estratégia informada.
     *
     * @param maskType estratégia de mascaramento; {@code null} equivale a
     *                 {@link MaskType#NONE}
     * @param value    valor original, pode ser {@code null}
     * @return valor mascarado, {@code null} quando a entrada é {@code null}
     */
    public static String mask(MaskType maskType, String value) {
        MaskType type = maskType == null ? MaskType.NONE : maskType;
        if (value == null) {
            return null;
        }
        if (type == MaskType.NONE) {
            return value;
        }
        if (value.isBlank()) {
            return "";
        }
        return switch (type) {
            case NONE -> value;
            case FULL -> maskFull(value);
            case PARTIAL -> maskPartial(value);
            case EMAIL -> maskEmail(value);
            case DOCUMENT -> maskDocument(value);
            case LAST4 -> maskLast4(value);
        };
    }

    /**
     * Oculta todo o conteúdo preservando o tamanho do valor.
     *
     * @param value valor original não nulo
     * @return valor com todos os caracteres substituídos
     */
    private static String maskFull(String value) {
        return MASK_CHARACTER.repeat(value.length());
    }

    /**
     * Preserva os dois primeiros e os dois últimos caracteres.
     * <p>
     * Valores com menos de cinco caracteres não têm pontas seguras para
     * preservar e caem para {@link #maskFull(String)}.
     *
     * @param value valor original não nulo
     * @return valor parcialmente mascarado
     */
    private static String maskPartial(String value) {
        int length = value.length();
        if (length < 5) {
            return maskFull(value);
        }
        int middle = length - 4;
        return value.substring(0, 2)
            + MASK_CHARACTER.repeat(middle)
            + value.substring(length - 2);
    }

    /**
     * Preserva a primeira letra da parte local e o domínio inteiro.
     * <p>
     * Valores sem {@code @}, com parte local vazia ou domínio vazio caem para
     * {@link #maskFull(String)}.
     *
     * @param value valor original não nulo
     * @return e-mail mascarado
     */
    private static String maskEmail(String value) {
        int at = value.lastIndexOf('@');
        if (at <= 0 || at == value.length() - 1) {
            return maskFull(value);
        }
        String local = value.substring(0, at);
        String domain = value.substring(at + 1);
        return local.charAt(0)
            + MASK_CHARACTER.repeat(local.length() - 1)
            + '@' + domain;
    }

    /**
     * Preserva apenas os dois últimos dígitos de um documento.
     * <p>
     * CPF (11 dígitos) e CNPJ (14 dígitos) sem pontuação são devolvidos na
     * máscara pontuada equivalente ({@code ***.***.***-01},
     * {@code **.***.***\/****-01}); nos demais formatos, separadores são
     * mantidos e todo caractere alfanumérico, exceto os dois últimos dígitos,
     * é substituído.
     *
     * @param value valor original não nulo
     * @return documento mascarado
     */
    private static String maskDocument(String value) {
        String digits = value.replaceAll("\\D", "");
        if (digits.length() <= 2) {
            return maskFull(value);
        }
        String kept = digits.substring(digits.length() - 2);
        if (digits.length() == value.length()) {
            if (value.length() == 11) {
                return "***.***.***-" + kept;
            }
            if (value.length() == 14) {
                return "**.***.***/****-" + kept;
            }
        }
        StringBuilder masked = new StringBuilder(value.length());
        int remaining = 2;
        for (int i = value.length() - 1; i >= 0; i--) {
            char current = value.charAt(i);
            if (Character.isLetterOrDigit(current) && remaining > 0) {
                masked.append(current);
                remaining--;
            } else if (Character.isLetterOrDigit(current)) {
                masked.append(MASK_CHARACTER);
            } else {
                masked.append(current);
            }
        }
        return masked.reverse().toString();
    }

    /**
     * Preserva apenas os quatro últimos caracteres.
     * <p>
     * Valores com até quatro caracteres caem para {@link #maskFull(String)}.
     *
     * @param value valor original não nulo
     * @return valor com os quatro últimos caracteres preservados
     */
    private static String maskLast4(String value) {
        int length = value.length();
        if (length <= 4) {
            return maskFull(value);
        }
        return MASK_CHARACTER.repeat(length - 4) + value.substring(length - 4);
    }
}
