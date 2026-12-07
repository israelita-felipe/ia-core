package com.ia.core.quartz.service;

import com.ia.core.quartz.model.scheduler.SchedulerConfigTrigger;
import com.ia.core.quartz.service.model.scheduler.dto.triggers.SchedulerConfigTriggerDTO;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-13T14:35:12-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.12.1 (Ubuntu)"
)
@Component
public class SchedulerConfigTriggerMapperImpl implements SchedulerConfigTriggerMapper {

    @Override
    public SchedulerConfigTriggerDTO toDTO(SchedulerConfigTrigger trigger) {
        if ( trigger == null ) {
            return null;
        }

        SchedulerConfigTriggerDTO.SchedulerConfigTriggerDTOBuilder<?, ?> schedulerConfigTriggerDTO = SchedulerConfigTriggerDTO.builder();

        if ( trigger.getTriggerStartTime() != null ) {
            schedulerConfigTriggerDTO.startTime( LocalDateTime.parse( trigger.getTriggerStartTime() ) );
        }
        if ( trigger.getTriggerName() != null ) {
            schedulerConfigTriggerDTO.triggerName( trigger.getTriggerName().toString() );
        }
        schedulerConfigTriggerDTO.schedulerName( trigger.getSchedulerName() );
        schedulerConfigTriggerDTO.triggerGroup( trigger.getTriggerGroup() );
        schedulerConfigTriggerDTO.jobName( trigger.getJobName() );
        schedulerConfigTriggerDTO.jobGroup( trigger.getJobGroup() );
        schedulerConfigTriggerDTO.description( trigger.getDescription() );
        if ( trigger.getNextFireTime() != null ) {
            schedulerConfigTriggerDTO.nextFireTime( LocalDateTime.parse( trigger.getNextFireTime() ) );
        }
        if ( trigger.getPrevFireTime() != null ) {
            schedulerConfigTriggerDTO.prevFireTime( LocalDateTime.parse( trigger.getPrevFireTime() ) );
        }
        if ( trigger.getPriority() != null ) {
            schedulerConfigTriggerDTO.priority( Long.parseLong( trigger.getPriority() ) );
        }
        schedulerConfigTriggerDTO.triggerState( trigger.getTriggerState() );
        schedulerConfigTriggerDTO.triggerType( trigger.getTriggerType() );
        if ( trigger.getEndTime() != null ) {
            schedulerConfigTriggerDTO.endTime( LocalDateTime.parse( trigger.getEndTime() ) );
        }
        schedulerConfigTriggerDTO.calendarName( trigger.getCalendarName() );
        if ( trigger.getMisFireInstr() != null ) {
            schedulerConfigTriggerDTO.misFireInstr( Long.parseLong( trigger.getMisFireInstr() ) );
        }
        schedulerConfigTriggerDTO.jobData( map( trigger.getJobData() ) );

        return schedulerConfigTriggerDTO.build();
    }

    @Override
    public SchedulerConfigTrigger toModel(SchedulerConfigTriggerDTO dto) {
        if ( dto == null ) {
            return null;
        }

        SchedulerConfigTrigger.SchedulerConfigTriggerBuilder<?, ?> schedulerConfigTrigger = SchedulerConfigTrigger.builder();

        if ( dto.getStartTime() != null ) {
            schedulerConfigTrigger.triggerStartTime( DateTimeFormatter.ISO_LOCAL_DATE_TIME.format( dto.getStartTime() ) );
        }
        if ( dto.getTriggerName() != null ) {
            schedulerConfigTrigger.triggerName( UUID.fromString( dto.getTriggerName() ) );
        }
        schedulerConfigTrigger.schedulerName( dto.getSchedulerName() );
        schedulerConfigTrigger.triggerGroup( dto.getTriggerGroup() );
        schedulerConfigTrigger.jobName( dto.getJobName() );
        schedulerConfigTrigger.jobGroup( dto.getJobGroup() );
        schedulerConfigTrigger.description( dto.getDescription() );
        if ( dto.getNextFireTime() != null ) {
            schedulerConfigTrigger.nextFireTime( DateTimeFormatter.ISO_LOCAL_DATE_TIME.format( dto.getNextFireTime() ) );
        }
        if ( dto.getPrevFireTime() != null ) {
            schedulerConfigTrigger.prevFireTime( DateTimeFormatter.ISO_LOCAL_DATE_TIME.format( dto.getPrevFireTime() ) );
        }
        if ( dto.getPriority() != null ) {
            schedulerConfigTrigger.priority( String.valueOf( dto.getPriority() ) );
        }
        schedulerConfigTrigger.triggerState( dto.getTriggerState() );
        schedulerConfigTrigger.triggerType( dto.getTriggerType() );
        if ( dto.getEndTime() != null ) {
            schedulerConfigTrigger.endTime( DateTimeFormatter.ISO_LOCAL_DATE_TIME.format( dto.getEndTime() ) );
        }
        schedulerConfigTrigger.calendarName( dto.getCalendarName() );
        if ( dto.getMisFireInstr() != null ) {
            schedulerConfigTrigger.misFireInstr( String.valueOf( dto.getMisFireInstr() ) );
        }
        schedulerConfigTrigger.jobData( map( dto.getJobData() ) );

        return schedulerConfigTrigger.build();
    }
}
