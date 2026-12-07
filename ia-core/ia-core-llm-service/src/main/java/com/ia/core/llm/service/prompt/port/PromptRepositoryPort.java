package com.ia.core.llm.service.prompt.port;

import com.ia.core.llm.model.prompt.Prompt;
import com.ia.core.service.port.RepositoryPort;

/**
 * Porta de persistência para Prompt.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Prompt,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface PromptRepositoryPort extends RepositoryPort<Prompt, Long> {

}
