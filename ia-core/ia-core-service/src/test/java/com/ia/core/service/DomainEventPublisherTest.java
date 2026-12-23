package com.ia.core.service;

import com.ia.core.model.BaseEntity;
import com.ia.core.model.operation.OperationType;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.event.BaseServiceEvent;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEvent;
import org.springframework.context.ApplicationEventPublisher;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * Testes para {@link DomainEventPublisher}.
 *
 * @author Israel Araújo
 */
@DisplayName("DomainEventPublisher")
class DomainEventPublisherTest {

    private ApplicationEventPublisher eventPublisher;
    private DomainEventPublisher<TestDTO> publisher;
    private TestDTO dto;

    @BeforeEach
    void setUp() {
        eventPublisher = mock(ApplicationEventPublisher.class);
        publisher = new DomainEventPublisher<>(eventPublisher);
        dto = new TestDTO();
        dto.setId(1L);
    }

    @Nested
    @DisplayName("isAvailable")
    class TestesIsAvailable {

        @Test
        @DisplayName("Deve retornar true quando event publisher configurado")
        void deveRetornarTrueQuandoConfigurado() {
            assertThat(publisher.isAvailable()).isTrue();
        }

        @Test
        @DisplayName("Deve retornar false quando event publisher for null")
        void deveRetornarFalseQuandoNull() {
            assertThat(new DomainEventPublisher<TestDTO>(null).isAvailable()).isFalse();
        }
    }

    @Nested
    @DisplayName("publishEvent")
    class TestesPublishEvent {

        @Test
        @DisplayName("Deve publicar evento quando publisher e DTO não forem null")
        void devePublicarEvento() {
            publisher.publishEvent(this, dto, () -> OperationType.INSERT);

            ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
            verify(eventPublisher).publishEvent(captor.capture());
            assertThat(captor.getValue()).isInstanceOf(BaseServiceEvent.class);
            BaseServiceEvent<?> event = (BaseServiceEvent<?>) captor.getValue();
            assertThat(event.getEventType().value()).isEqualTo(OperationType.INSERT);
            assertThat(event.getDto()).isSameAs(dto);
        }

        @Test
        @DisplayName("Não deve publicar evento quando DTO for null")
        void naoDevePublicarQuandoDtoNull() {
            publisher.publishEvent(this, null, () -> OperationType.INSERT);

            verify(eventPublisher, never()).publishEvent(any());
        }

        @Test
        @DisplayName("Não deve publicar evento quando publisher for null")
        void naoDevePublicarQuandoPublisherNull() {
            ApplicationEventPublisher mockPublisher = mock(ApplicationEventPublisher.class);
            DomainEventPublisher<TestDTO> semPublisher = new DomainEventPublisher<>(null);

            semPublisher.publishEvent(this, dto, () -> OperationType.INSERT);

            verify(mockPublisher, never()).publishEvent(any());
        }

        @Test
        @DisplayName("Deve publicar evento com dados adicionais")
        void devePublicarEventoComDados() {
            Object data = "dados";

            publisher.publishEvent(this, dto, () -> OperationType.UPDATE, data);

            ArgumentCaptor<ApplicationEvent> captor = ArgumentCaptor.forClass(ApplicationEvent.class);
            verify(eventPublisher).publishEvent(captor.capture());
            BaseServiceEvent<?> event = (BaseServiceEvent<?>) captor.getValue();
            assertThat(event.getEventType().value()).isEqualTo(OperationType.UPDATE);
            assertThat(event.getData()).isEqualTo(data);
        }

        @Test
        @DisplayName("Não deve publicar evento com dados quando DTO for null")
        void naoDevePublicarComDadosQuandoDtoNull() {
            publisher.publishEvent(this, null, () -> OperationType.UPDATE, "dados");

            verify(eventPublisher, never()).publishEvent(any());
        }
    }

    static class TestDTO implements DTO<TestEntity> {
        private Long id;

        public Long getId() {
            return id;
        }

        public void setId(Long id) {
            this.id = id;
        }

        @Override
        public DTO<TestEntity> cloneObject() {
            return this;
        }
    }

    static class TestEntity extends BaseEntity {
        private static final long serialVersionUID = 1L;
    }
}
