package com.ia.core.llm.service.template.port;

import com.ia.core.llm.model.template.Template;
import com.ia.core.service.port.RepositoryPort;

/**
 * Porta de persistência para Template.
 * <p>
 * Define o contrato de persistência necessário pelos casos de uso de Template,
 * sem expor detalhes de JPA/Hibernate.
 * </p>
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public interface TemplateRepositoryPort extends RepositoryPort<Template, Long> {

}
