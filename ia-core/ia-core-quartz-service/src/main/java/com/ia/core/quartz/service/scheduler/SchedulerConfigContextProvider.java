package com.ia.core.quartz.service.scheduler;

import com.ia.core.model.filter.FieldType;
import com.ia.core.quartz.model.scheduler.SchedulerConfig;
import com.ia.core.security.service.context.AbstractContextProvider;
import com.ia.core.security.service.model.context.ContextDefinition;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigTranslator;
import com.ia.core.service.dto.filter.FilterRequestDTO;
import com.ia.core.service.dto.filter.OperatorDTO;
import com.ia.core.service.mapper.Mapper;
import com.ia.core.service.mapper.SearchRequestMapper;
import com.ia.core.service.repository.BaseEntityRepository;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Provider de contexto de autorização para {@code SchedulerConfig}.
 *
 * @author Israel Araújo
 * @since 1.0.0
 */
@Component
public class SchedulerConfigContextProvider extends AbstractContextProvider<SchedulerConfig, SchedulerConfigDTO> {

    public SchedulerConfigContextProvider(BaseEntityRepository<SchedulerConfig> repository, Mapper<SchedulerConfig, SchedulerConfigDTO> mapper, SearchRequestMapper searchRequestMapper) {
        super(repository, mapper, searchRequestMapper);
    }

    @Override
    public String getContextName() {
        return SchedulerConfigTranslator.SCHEDULER_CONFIG;
    }

    @Override
    public List<ContextDefinition<SchedulerConfigDTO>> getContextFilters() {
        return List.of(
            ContextDefinition.<SchedulerConfigDTO>builder()
                .filter(FilterRequestDTO.builder()
                    .key(SchedulerConfigDTO.CAMPOS.JOB_CLASS_NAME)
                    .fieldType(FieldType.STRING)
                    .operator(OperatorDTO.EQUAL)
                    .build())
                .extractor(SchedulerConfigDTO::getJobClassName)
                .build());
    }

}
