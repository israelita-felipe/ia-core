package com.ia.core.service;

import com.ia.core.model.operation.OperationType;
import com.ia.core.service.dto.DTO;
import com.ia.core.service.event.BaseServiceEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;

import java.io.Serializable;

/**
 * Publicador de eventos de domínio.
 * <p>
 * Encapsula a lógica de publicação de eventos, incluindo
 * verificações de nulidade e delegação para o Spring
 * ApplicationEventPublisher.
 * </p>
 *
 * @param <D> Tipo de DTO {@link DTO}
 * @author Israel Araújo
 * @since 1.0.0
 */
@RequiredArgsConstructor
public class DomainEventPublisher<D extends DTO<?>> {

  private final ApplicationEventPublisher eventPublisher;

  /**
   * Publica um evento de domínio se o publisher estiver disponível.
   *
   * @param source     Origem do evento (normalmente o serviço)
   * @param dto        DTO afetado pela operação
   * @param eventType  Tipo de evento conforme {@link OperationType}
   */
  public void publishEvent(Object source, D dto, OperationType eventType) {
    if (eventPublisher != null && dto != null) {
      eventPublisher.publishEvent(new BaseServiceEvent<>(source, dto, eventType));
    }
  }

  /**
   * Publica um evento de domínio com dados adicionais se o publisher estiver disponível.
   *
   * @param source     Origem do evento
   * @param dto        DTO afetado
   * @param eventType  Tipo de evento conforme {@link OperationType}
   * @param data       Dados adicionais do evento
   */
  public void publishEvent(Object source, D dto, OperationType eventType, Object data) {
    if (eventPublisher != null && dto != null) {
      eventPublisher.publishEvent(new BaseServiceEvent<>(source, dto, eventType, data));
    }
  }

  /**
   * Verifica se o publisher está disponível.
   *
   * @return true se eventPublisher não for null
   */
  public boolean isAvailable() {
    return eventPublisher != null;
  }
}