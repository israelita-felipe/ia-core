package com.ia.core.flyway.service.flywayexecution;

import com.ia.core.flyway.model.FlywayExecution;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionDTO;
import com.ia.core.flyway.service.model.flywayexecution.dto.FlywayExecutionTranslator;
import com.ia.core.model.filter.FieldType;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;

import java.util.List;

/**
 * Provider de contexto de autorização para execuções do Flyway.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
public class FlywayExecutionContextProvider<T extends FlywayExecution, D extends FlywayExecutionDTO<T>> extends AbstractContextProvider<T,D> {

    public FlywayExecutionContextProvider(BaseEntityRepository<T> repository, Mapper<T, D> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return FlywayExecutionTranslator.FLYWAY_EXECUTION;
    }

    @Override
    public List<ContextDefinition<D>> getContextFilters() {
        return List.of(
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.ID)
                    .fieldType(FieldType.LONG)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getId)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.MIGRATION_VERSION)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getMigrationVersion)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.DESCRIPTION)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getDescription)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.TYPE)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getType)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.SCRIPT)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getScript)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.INSTALLED_BY)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getInstalledBy)
                .build(),
            ContextDefinition.<D>builder()
                .filter(FilterRequestDTO.builder()
                    .key(FlywayExecutionDTO.CAMPOS.SUCCESS)
                    .fieldType(FieldType.BOOLEAN)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(FlywayExecutionDTO::getSuccess)
                .build());
    }

}
