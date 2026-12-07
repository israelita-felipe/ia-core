package com.ia.core.quartz.service;

import com.ia.core.quartz.model.periodicidade.ExclusaoRecorrencia;
import com.ia.core.quartz.model.periodicidade.IntervaloTemporal;
import com.ia.core.quartz.model.periodicidade.Periodicidade;
import com.ia.core.quartz.model.periodicidade.Recorrencia;
import com.ia.core.quartz.service.model.periodicidade.dto.IntervaloTemporalDTO;
import com.ia.core.quartz.service.model.periodicidade.dto.PeriodicidadeDTO;
import com.ia.core.quartz.service.model.recorrencia.dto.ExclusaoRecorrenciaDTO;
import com.ia.core.quartz.service.model.recorrencia.dto.RecorrenciaDTO;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.Month;
import java.util.LinkedHashSet;
import java.util.Set;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2026-10-13T14:35:12-0300",
    comments = "version: 1.6.3, compiler: javac, environment: Java 21.0.12.1 (Ubuntu)"
)
@Component
public class PeriodicidadeMapperImpl implements PeriodicidadeMapper {

    @Override
    public PeriodicidadeDTO toDTO(Periodicidade t) {
        if ( t == null ) {
            return null;
        }

        PeriodicidadeDTO.PeriodicidadeDTOBuilder<?, ?> periodicidadeDTO = PeriodicidadeDTO.builder();

        periodicidadeDTO.id( t.getId() );
        periodicidadeDTO.version( t.getVersion() );
        periodicidadeDTO.intervaloBase( intervaloTemporalToIntervaloTemporalDTO( t.getIntervaloBase() ) );
        periodicidadeDTO.regra( recorrenciaToRecorrenciaDTO( t.getRegra() ) );
        periodicidadeDTO.exclusaoRecorrencia( exclusaoRecorrenciaToExclusaoRecorrenciaDTO( t.getExclusaoRecorrencia() ) );
        periodicidadeDTO.zoneId( t.getZoneId() );
        Set<LocalDate> set = t.getExceptionDates();
        if ( set != null ) {
            periodicidadeDTO.exceptionDates( new LinkedHashSet<LocalDate>( set ) );
        }
        Set<LocalDate> set1 = t.getIncludeDates();
        if ( set1 != null ) {
            periodicidadeDTO.includeDates( new LinkedHashSet<LocalDate>( set1 ) );
        }
        periodicidadeDTO.ativo( t.getAtivo() );

        return periodicidadeDTO.build();
    }

    @Override
    public Periodicidade toModel(PeriodicidadeDTO dto) {
        if ( dto == null ) {
            return null;
        }

        Periodicidade.PeriodicidadeBuilder<?, ?> periodicidade = Periodicidade.builder();

        periodicidade.id( dto.getId() );
        periodicidade.version( dto.getVersion() );
        periodicidade.intervaloBase( intervaloTemporalDTOToIntervaloTemporal( dto.getIntervaloBase() ) );
        periodicidade.regra( recorrenciaDTOToRecorrencia( dto.getRegra() ) );
        periodicidade.exclusaoRecorrencia( exclusaoRecorrenciaDTOToExclusaoRecorrencia( dto.getExclusaoRecorrencia() ) );
        periodicidade.zoneId( dto.getZoneId() );
        Set<LocalDate> set = dto.getExceptionDates();
        if ( set != null ) {
            periodicidade.exceptionDates( new LinkedHashSet<LocalDate>( set ) );
        }
        Set<LocalDate> set1 = dto.getIncludeDates();
        if ( set1 != null ) {
            periodicidade.includeDates( new LinkedHashSet<LocalDate>( set1 ) );
        }
        periodicidade.ativo( dto.getAtivo() );

        return periodicidade.build();
    }

    protected IntervaloTemporalDTO intervaloTemporalToIntervaloTemporalDTO(IntervaloTemporal intervaloTemporal) {
        if ( intervaloTemporal == null ) {
            return null;
        }

        IntervaloTemporalDTO.IntervaloTemporalDTOBuilder<?, ?> intervaloTemporalDTO = IntervaloTemporalDTO.builder();

        intervaloTemporalDTO.startDate( intervaloTemporal.getStartDate() );
        intervaloTemporalDTO.startTime( intervaloTemporal.getStartTime() );
        intervaloTemporalDTO.endDate( intervaloTemporal.getEndDate() );
        intervaloTemporalDTO.endTime( intervaloTemporal.getEndTime() );

        return intervaloTemporalDTO.build();
    }

    protected RecorrenciaDTO recorrenciaToRecorrenciaDTO(Recorrencia recorrencia) {
        if ( recorrencia == null ) {
            return null;
        }

        RecorrenciaDTO.RecorrenciaDTOBuilder<?, ?> recorrenciaDTO = RecorrenciaDTO.builder();

        recorrenciaDTO.frequency( recorrencia.getFrequency() );
        recorrenciaDTO.intervalValue( recorrencia.getIntervalValue() );
        Set<DayOfWeek> set = recorrencia.getByDay();
        if ( set != null ) {
            recorrenciaDTO.byDay( new LinkedHashSet<DayOfWeek>( set ) );
        }
        Set<Integer> set1 = recorrencia.getByMonthDay();
        if ( set1 != null ) {
            recorrenciaDTO.byMonthDay( new LinkedHashSet<Integer>( set1 ) );
        }
        Set<Month> set2 = recorrencia.getByMonth();
        if ( set2 != null ) {
            recorrenciaDTO.byMonth( new LinkedHashSet<Month>( set2 ) );
        }
        Set<Integer> set3 = recorrencia.getBySetPosition();
        if ( set3 != null ) {
            recorrenciaDTO.bySetPosition( new LinkedHashSet<Integer>( set3 ) );
        }
        recorrenciaDTO.untilDate( recorrencia.getUntilDate() );
        recorrenciaDTO.countLimit( recorrencia.getCountLimit() );
        recorrenciaDTO.weekStartDay( recorrencia.getWeekStartDay() );
        Set<Integer> set4 = recorrencia.getByYearDay();
        if ( set4 != null ) {
            recorrenciaDTO.byYearDay( new LinkedHashSet<Integer>( set4 ) );
        }
        Set<Integer> set5 = recorrencia.getByWeekNo();
        if ( set5 != null ) {
            recorrenciaDTO.byWeekNo( new LinkedHashSet<Integer>( set5 ) );
        }
        Set<Integer> set6 = recorrencia.getByHour();
        if ( set6 != null ) {
            recorrenciaDTO.byHour( new LinkedHashSet<Integer>( set6 ) );
        }
        Set<Integer> set7 = recorrencia.getByMinute();
        if ( set7 != null ) {
            recorrenciaDTO.byMinute( new LinkedHashSet<Integer>( set7 ) );
        }
        Set<Integer> set8 = recorrencia.getBySecond();
        if ( set8 != null ) {
            recorrenciaDTO.bySecond( new LinkedHashSet<Integer>( set8 ) );
        }

        return recorrenciaDTO.build();
    }

    protected ExclusaoRecorrenciaDTO exclusaoRecorrenciaToExclusaoRecorrenciaDTO(ExclusaoRecorrencia exclusaoRecorrencia) {
        if ( exclusaoRecorrencia == null ) {
            return null;
        }

        ExclusaoRecorrenciaDTO.ExclusaoRecorrenciaDTOBuilder<?, ?> exclusaoRecorrenciaDTO = ExclusaoRecorrenciaDTO.builder();

        exclusaoRecorrenciaDTO.frequency( exclusaoRecorrencia.getFrequency() );
        exclusaoRecorrenciaDTO.intervalValue( exclusaoRecorrencia.getIntervalValue() );
        Set<DayOfWeek> set = exclusaoRecorrencia.getByDay();
        if ( set != null ) {
            exclusaoRecorrenciaDTO.byDay( new LinkedHashSet<DayOfWeek>( set ) );
        }
        Set<Integer> set1 = exclusaoRecorrencia.getByMonthDay();
        if ( set1 != null ) {
            exclusaoRecorrenciaDTO.byMonthDay( new LinkedHashSet<Integer>( set1 ) );
        }
        Set<Month> set2 = exclusaoRecorrencia.getByMonth();
        if ( set2 != null ) {
            exclusaoRecorrenciaDTO.byMonth( new LinkedHashSet<Month>( set2 ) );
        }
        exclusaoRecorrenciaDTO.bySetPosition( exclusaoRecorrencia.getBySetPosition() );
        exclusaoRecorrenciaDTO.untilDate( exclusaoRecorrencia.getUntilDate() );
        exclusaoRecorrenciaDTO.countLimit( exclusaoRecorrencia.getCountLimit() );
        exclusaoRecorrenciaDTO.weekStartDay( exclusaoRecorrencia.getWeekStartDay() );
        Set<Integer> set3 = exclusaoRecorrencia.getByYearDay();
        if ( set3 != null ) {
            exclusaoRecorrenciaDTO.byYearDay( new LinkedHashSet<Integer>( set3 ) );
        }
        Set<Integer> set4 = exclusaoRecorrencia.getByWeekNo();
        if ( set4 != null ) {
            exclusaoRecorrenciaDTO.byWeekNo( new LinkedHashSet<Integer>( set4 ) );
        }
        Set<Integer> set5 = exclusaoRecorrencia.getByHour();
        if ( set5 != null ) {
            exclusaoRecorrenciaDTO.byHour( new LinkedHashSet<Integer>( set5 ) );
        }
        Set<Integer> set6 = exclusaoRecorrencia.getByMinute();
        if ( set6 != null ) {
            exclusaoRecorrenciaDTO.byMinute( new LinkedHashSet<Integer>( set6 ) );
        }
        Set<Integer> set7 = exclusaoRecorrencia.getBySecond();
        if ( set7 != null ) {
            exclusaoRecorrenciaDTO.bySecond( new LinkedHashSet<Integer>( set7 ) );
        }

        return exclusaoRecorrenciaDTO.build();
    }

    protected IntervaloTemporal intervaloTemporalDTOToIntervaloTemporal(IntervaloTemporalDTO intervaloTemporalDTO) {
        if ( intervaloTemporalDTO == null ) {
            return null;
        }

        IntervaloTemporal intervaloTemporal = new IntervaloTemporal();

        intervaloTemporal.setStartDate( intervaloTemporalDTO.getStartDate() );
        intervaloTemporal.setStartTime( intervaloTemporalDTO.getStartTime() );
        intervaloTemporal.setEndDate( intervaloTemporalDTO.getEndDate() );
        intervaloTemporal.setEndTime( intervaloTemporalDTO.getEndTime() );

        return intervaloTemporal;
    }

    protected Recorrencia recorrenciaDTOToRecorrencia(RecorrenciaDTO recorrenciaDTO) {
        if ( recorrenciaDTO == null ) {
            return null;
        }

        Recorrencia.RecorrenciaBuilder recorrencia = Recorrencia.builder();

        recorrencia.frequency( recorrenciaDTO.getFrequency() );
        recorrencia.intervalValue( recorrenciaDTO.getIntervalValue() );
        Set<DayOfWeek> set = recorrenciaDTO.getByDay();
        if ( set != null ) {
            recorrencia.byDay( new LinkedHashSet<DayOfWeek>( set ) );
        }
        Set<Integer> set1 = recorrenciaDTO.getByMonthDay();
        if ( set1 != null ) {
            recorrencia.byMonthDay( new LinkedHashSet<Integer>( set1 ) );
        }
        Set<Month> set2 = recorrenciaDTO.getByMonth();
        if ( set2 != null ) {
            recorrencia.byMonth( new LinkedHashSet<Month>( set2 ) );
        }
        Set<Integer> set3 = recorrenciaDTO.getBySetPosition();
        if ( set3 != null ) {
            recorrencia.bySetPosition( new LinkedHashSet<Integer>( set3 ) );
        }
        recorrencia.untilDate( recorrenciaDTO.getUntilDate() );
        recorrencia.countLimit( recorrenciaDTO.getCountLimit() );
        recorrencia.weekStartDay( recorrenciaDTO.getWeekStartDay() );
        Set<Integer> set4 = recorrenciaDTO.getByYearDay();
        if ( set4 != null ) {
            recorrencia.byYearDay( new LinkedHashSet<Integer>( set4 ) );
        }
        Set<Integer> set5 = recorrenciaDTO.getByWeekNo();
        if ( set5 != null ) {
            recorrencia.byWeekNo( new LinkedHashSet<Integer>( set5 ) );
        }
        Set<Integer> set6 = recorrenciaDTO.getByHour();
        if ( set6 != null ) {
            recorrencia.byHour( new LinkedHashSet<Integer>( set6 ) );
        }
        Set<Integer> set7 = recorrenciaDTO.getByMinute();
        if ( set7 != null ) {
            recorrencia.byMinute( new LinkedHashSet<Integer>( set7 ) );
        }
        Set<Integer> set8 = recorrenciaDTO.getBySecond();
        if ( set8 != null ) {
            recorrencia.bySecond( new LinkedHashSet<Integer>( set8 ) );
        }

        return recorrencia.build();
    }

    protected ExclusaoRecorrencia exclusaoRecorrenciaDTOToExclusaoRecorrencia(ExclusaoRecorrenciaDTO exclusaoRecorrenciaDTO) {
        if ( exclusaoRecorrenciaDTO == null ) {
            return null;
        }

        ExclusaoRecorrencia.ExclusaoRecorrenciaBuilder exclusaoRecorrencia = ExclusaoRecorrencia.builder();

        exclusaoRecorrencia.frequency( exclusaoRecorrenciaDTO.getFrequency() );
        exclusaoRecorrencia.intervalValue( exclusaoRecorrenciaDTO.getIntervalValue() );
        Set<DayOfWeek> set = exclusaoRecorrenciaDTO.getByDay();
        if ( set != null ) {
            exclusaoRecorrencia.byDay( new LinkedHashSet<DayOfWeek>( set ) );
        }
        Set<Integer> set1 = exclusaoRecorrenciaDTO.getByMonthDay();
        if ( set1 != null ) {
            exclusaoRecorrencia.byMonthDay( new LinkedHashSet<Integer>( set1 ) );
        }
        Set<Month> set2 = exclusaoRecorrenciaDTO.getByMonth();
        if ( set2 != null ) {
            exclusaoRecorrencia.byMonth( new LinkedHashSet<Month>( set2 ) );
        }
        exclusaoRecorrencia.bySetPosition( exclusaoRecorrenciaDTO.getBySetPosition() );
        exclusaoRecorrencia.untilDate( exclusaoRecorrenciaDTO.getUntilDate() );
        exclusaoRecorrencia.countLimit( exclusaoRecorrenciaDTO.getCountLimit() );
        exclusaoRecorrencia.weekStartDay( exclusaoRecorrenciaDTO.getWeekStartDay() );
        Set<Integer> set3 = exclusaoRecorrenciaDTO.getByYearDay();
        if ( set3 != null ) {
            exclusaoRecorrencia.byYearDay( new LinkedHashSet<Integer>( set3 ) );
        }
        Set<Integer> set4 = exclusaoRecorrenciaDTO.getByWeekNo();
        if ( set4 != null ) {
            exclusaoRecorrencia.byWeekNo( new LinkedHashSet<Integer>( set4 ) );
        }
        Set<Integer> set5 = exclusaoRecorrenciaDTO.getByHour();
        if ( set5 != null ) {
            exclusaoRecorrencia.byHour( new LinkedHashSet<Integer>( set5 ) );
        }
        Set<Integer> set6 = exclusaoRecorrenciaDTO.getByMinute();
        if ( set6 != null ) {
            exclusaoRecorrencia.byMinute( new LinkedHashSet<Integer>( set6 ) );
        }
        Set<Integer> set7 = exclusaoRecorrenciaDTO.getBySecond();
        if ( set7 != null ) {
            exclusaoRecorrencia.bySecond( new LinkedHashSet<Integer>( set7 ) );
        }

        return exclusaoRecorrencia.build();
    }
}
