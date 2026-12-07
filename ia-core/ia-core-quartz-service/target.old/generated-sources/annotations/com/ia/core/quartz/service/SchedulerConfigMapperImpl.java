package com.ia.core.quartz.service;

import com.ia.core.quartz.model.scheduler.SchedulerConfig;
import com.ia.core.quartz.service.model.scheduler.dto.SchedulerConfigDTO;
import javax.annotation.processing.Generated;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-13T14:35:12-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.12.1 (Ubuntu)"
)
@Component
public class SchedulerConfigMapperImpl implements SchedulerConfigMapper {

    @Autowired
    private PeriodicidadeMapper periodicidadeMapper;

    @Override
    public SchedulerConfigDTO toDTO(SchedulerConfig t) {
        if ( t == null ) {
            return null;
        }

        SchedulerConfigDTO.SchedulerConfigDTOBuilder<?, ?> schedulerConfigDTO = SchedulerConfigDTO.builder();

        schedulerConfigDTO.id( t.getId() );
        schedulerConfigDTO.version( t.getVersion() );
        schedulerConfigDTO.jobClassName( t.getJobClassName() );
        schedulerConfigDTO.periodicidade( periodicidadeMapper.toDTO( t.getPeriodicidade() ) );

        return schedulerConfigDTO.build();
    }

    @Override
    public SchedulerConfig toModel(SchedulerConfigDTO dto) {
        if ( dto == null ) {
            return null;
        }

        SchedulerConfig.SchedulerConfigBuilder<?, ?> schedulerConfig = SchedulerConfig.builder();

        schedulerConfig.id( dto.getId() );
        schedulerConfig.version( dto.getVersion() );
        schedulerConfig.jobClassName( dto.getJobClassName() );
        schedulerConfig.periodicidade( periodicidadeMapper.toModel( dto.getPeriodicidade() ) );

        return schedulerConfig.build();
    }
}
