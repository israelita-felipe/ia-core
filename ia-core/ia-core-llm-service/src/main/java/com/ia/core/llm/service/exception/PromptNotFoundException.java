package com.ia.core.llm.service.exception;

import com.ia.core.service.exception.ServiceException;

/**
 * Exceção lançada quando um prompt não é encontrado no banco de dados.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class PromptNotFoundException extends ServiceException {

    private static final long serialVersionUID = 1L;

    public PromptNotFoundException(Long promptId) {
        super("PROMPT_NOT_FOUND", "Prompt não encontrado com id: " + promptId);
    }
}
