# Regras de Negócio - Módulo COM (Communication)

## Visão Geral
Este documento contém as regras de negócio relacionadas ao sistema de comunicação entre componentes do framework ia-core, garantindo que as mensagens sejam entregues de forma confiável e segura.

## Referência
- **CDU**: CDU001-Gerenciamento-Comunicacao
- **Service**: CommunicationService
- **Módulo**: ia-core-communication

## Regras de Negócio

### COM_001 - Roteamento Obrigatório de Mensagens
**Nome**: Roteamento Obrigatório de Mensagens  
**Descrição**: Todas as comunicações entre componentes do framework devem passar pelo CommunicationService, não podendo haver chamadas diretas entre módulos.  
**Critérios**:
- Verificar que nenhuma classe em um módulo chama diretamente uma classe de outro módulo
- Verificar que todas as comunicações usam CommunicationService.send() ou publish()
- Exceções: Classes de utilitários compartilhados (ex: Translator, TSID) podem acessar diretamente
**Severidade**: ERRO  
**Referência CDU**: [COM_001]

### COM_002 - Confirmação de Entrega para Mensagens Críticas
**Nome**: Confirmação de Entrega para Mensagens Críticas  
**Descrição**: Mensagens marcadas como críticas devem receber confirmação de entrega (ACK) do destinatário antes de serem consideradas entregues.  
**Critérios**:
- Mensagens com prioridade Alta devem aguardar ACK
- Timeout de 5 segundos para recebimento do ACK
- Retry até 3 vezes em caso de falha
**Severidade**: ERRO  
**Referência CDU**: [COM_002]

## Padrão de Implementação
As regras devem ser implementadas no CommunicationService usando o padrão Business Rule Chain (ADR-018):

```java
public class Com001RoteamentoObrigatorioRule implements BusinessRule<Message> {
    public static final String CODE = "COM_001";
    
    @Override
    public void validate(Message message, ValidationResult result) {
        if (message.getRemetente().getModulo().equals(message.getDestinatario().getModulo())) {
            return; // Mesmo módulo pode comunicação direta
        }
        if (!communicationService.isRegistered(message.getDestinatario())) {
            result.addError("Destinatário não registrado", getCode());
        }
    }
}
```

## Referências
- ADR-005: Domain Events
- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern