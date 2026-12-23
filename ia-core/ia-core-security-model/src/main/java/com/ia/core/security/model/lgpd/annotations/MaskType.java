package com.ia.core.security.model.lgpd.annotations;

/**
 * Estratégias de mascaramento de exibição para dados pessoais marcados com
 * {@link LgpdPersonalData}.
 * <p>
 * O mascaramento é aplicado apenas nas bordas de saída (listagens Vaadin,
 * respostas REST de listagem e JSON da trilha de auditoria); o dado persistido,
 * o formulário de edição e as requisições de escrita permanecem com o valor
 * real. O default {@link #NONE} preserva o comportamento de todos os usos
 * anteriores da anotação.
 *
 * @author Israel Araújo
 * @since 1.0.0
 * @see LgpdPersonalData#mask()
 */
public enum MaskType {

    /**
     * Sem mascaramento: o valor é exibido integralmente.
     * <p>
     * É o default da anotação e mantém a retrocompatibilidade total.
     */
    NONE,

    /**
     * Oculta todo o conteúdo, preservando apenas o tamanho do valor
     * (ex.: {@code joao@x.com} → {@code **********}).
     * <p>
     * Indicado para senhas, tokens e segredos.
     */
    FULL,

    /**
     * Preserva os dois primeiros e os dois últimos caracteres
     * (ex.: {@code João Silva} → {@code Jo******va}).
     * <p>
     * Indicado para nomes. Valores com menos de cinco caracteres caem para
     * {@link #FULL}.
     */
    PARTIAL,

    /**
     * Preserva a primeira letra da parte local e o domínio inteiro
     * (ex.: {@code joao@exemplo.com} → {@code j***@exemplo.com}).
     * <p>
     * Indicado para e-mails. Valores sem {@code @} válido caem para
     * {@link #FULL}.
     */
    EMAIL,

    /**
     * Preserva apenas os dois últimos dígitos, mantendo a pontuação de
     * documentos (ex.: {@code 12345678901} → {@code ***.***.***-01}).
     * <p>
     * Indicado para CPF/CNPJ e documentos de identificação.
     */
    DOCUMENT,

    /**
     * Preserva apenas os quatro últimos caracteres
     * (ex.: {@code 4111111111111234} → {@code ************1234}).
     * <p>
     * Indicado para cartões, telefones e identificadores longos. Valores com
     * até quatro caracteres caem para {@link #FULL}.
     */
    LAST4
}
