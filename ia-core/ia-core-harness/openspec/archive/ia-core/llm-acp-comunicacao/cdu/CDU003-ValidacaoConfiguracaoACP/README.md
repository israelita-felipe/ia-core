# CDU003 — Validação de Configuração ACP

## Metadados

| Campo | Valor |
|-------|-------|
| Nome do CDU | CDU003-ValidacaoConfiguracaoACP |
| Versão | 1.0 |
| Data | 2026-12-05 |
| Autor | Kilo (codificador) |
| Status | Rascunho |
| Change vinculada | `llm-acp-comunicacao` |
| Linked ADRs | ADR-018 (Business Rule Chain), ADR-019 (Service Validator), ADR-003 (Translator) |

---

## 2. Descrição do Caso de Uso

**Descrição breve:** Valida a configuração ACP de um agente antes de permitir a execução via ACP, garantindo que os campos obrigatórios estejam preenchidos, a URI seja válida e provider/apiType estejam consistentes, sem expor a chave de API.

**Objetivos:**
- Garantir que `acpApiKey` seja obrigatório quando `acpProvider` ou `acpBaseUrl` estiver informado (RN `AGENTE_ACP_001`).
- Garantir que `acpBaseUrl` seja uma URI válida quando informado (RN `AGENTE_ACP_002`).
- Garantir que `acpProvider` e `acpApiType` sejam preenchidos conjuntamente (RN `AGENTE_ACP_003`).
- Garantir que `acpApiKey` não seja exposto em DTOs de resposta nem logado (RN `LLM_ACP_006`).

**Escopo:**
- Incluído: validação de DTO `AgenteDTO` via regras de negócio (Business Rule Chain / Service Validator).
- Excluído: validação em tempo de execução da conectividade com o endpoint ACP (pertence ao CDU001).

---

## 3. Atores

| Ator | Descrição | Tipo |
|------|-----------|------|
| Usuário / Cliente REST | Cadastra ou atualiza um agente com configuração ACP | Primário |
| Service Validator | Executa a cadeia de regras de negócio sobre o DTO | Secundário |

---

## 4. Pré-condições

- O DTO `AgenteDTO` está sendo submetido via endpoint REST de agente.
- As regras de negócio `AGENTE_ACP_001/002/003` estão registradas no `AgenteValidator` (ou Service Validator).

---

## 5. Pós-condições

**Pós-condição de sucesso:** O agente é persistido com configuração ACP válida; `acpApiKey` não é retornado na resposta.

**Pós-condição de falha:** A operação é rejeitada com erro 400 contendo os campos inválidos e mensagens traduzidas (Translator).

---

## 6. Fluxo Principal (Basic Flow)

**Trigger:** O cliente envia uma requisição para criar ou atualizar um agente com campos `acp_*`.

1. **Dado** um `AgenteDTO` com campos de configuração ACP (alguns ou todos preenchidos).
2. **Quando** o `AgenteService` (ou controller) invoca o `AgenteValidator` / Service Validator.
3. **Então** a regra `AGENTE_ACP_001` verifica: se `acpProvider` ou `acpBaseUrl` informado, `acpApiKey` deve estar preenchido.
4. **Então** a regra `AGENTE_ACP_002` verifica: se `acpBaseUrl` informado, deve ser URI válida.
5. **Então** a regra `AGENTE_ACP_003` verifica: `acpProvider` e `acpApiType` preenchidos conjuntamente.
6. **Então** se todas as regras passam, o agente é persistido.
7. **Então** a resposta de retorno exclui `acpApiKey` (RN `LLM_ACP_006`).
8. **Então** o sistema retorna status 200/201 com o DTO do agente (sem chave de API).

---

## 7. Fluxos Alternativos

**Fluxo Alternativo A — Agente sem configuração ACP**
1. **Dado** um `AgenteDTO` sem campos `acp_*` preenchidos.
2. **Quando** as regras `AGENTE_ACP_001/002/003` são executadas.
3. **Então** nenhuma violação é registrada (regras condicionais não se aplicam); o agente pode ser persistido sem ACP.

**Fluxo Alternativo B — Provider sem ApiType (ou vice-versa)**
1. **Dado** um `AgenteDTO` com `acpProvider` preenchido mas `acpApiType` vazio.
2. **Quando** a regra `AGENTE_ACP_003` é executada.
3. **Então** o sistema retorna erro 400 indicando que ambos devem ser preenchidos juntos.

**Fluxo Alternativo C — Base URL inválida**
1. **Dado** um `AgenteDTO` com `acpBaseUrl` com formato inválido.
2. **Quando** a regra `AGENTE_ACP_002` é executada.
3. **Então** o sistema retorna erro 400 indicando URI inválida.

---

## 8. Fluxos de Exceção

**Fluxo de Exceção 1 — Provider/Base URL informado sem chave de API**
1. **Dado** um `AgenteDTO` com `acpProvider` preenchido mas sem `acpApiKey`.
2. **Quando** a regra `AGENTE_ACP_001` é executada.
3. **Então** o sistema retorna erro 400 com campo `acpApiKey` marcado como obrigatório.

**Fluxo de Exceção 2 — Erro inesperado na validação**
1. **Dado** uma exceção inesperada durante a execução das regras.
2. **Quando** o validador falha.
3. **Então** o sistema retorna erro 500 (exceção tratada pelo `@RestControllerAdvice` / RFC 9457).

---

## 9. Regras de Negócio

| ID | Regra de Negócio | Tipo | Aplicação |
|----|------------------|------|-----------|
| AGENTE_ACP_001 | Chave de API obrigatória quando ACP configurado. | Validação | `AgenteChaveApiObrigatoriaAcpRule` |
| AGENTE_ACP_002 | Base URL válida quando informada. | Validação | `AgenteBaseUrlValidaAcpRule` |
| AGENTE_ACP_003 | Provider e ApiType informados juntos. | Validação | `AgenteProviderApiTypeJuntosAcpRule` |
| LLM_ACP_006 | `acpApiKey` nunca exposto em resposta nem logado. | Segurança | DTOs de resposta, logs |

---

## 10. Estrutura de Dados

```mermaid
erDiagram
    AgenteDTO {
        Long id
        String identificador
        String acpProvider
        String acpApiType
        String acpBaseUrl
        String acpApiKey (sensível, não retornado)
        String acpModel
        String acpSessionMode
    }
    ValidationError {
        String campo
        String mensagem
        Severidade severidade
    }
```

---

## 11. Contratos de Interface

**Interface REST (Agente):**
| Método | Endpoint | Descrição | Parâmetros | Retorno |
|--------|----------|-----------|------------|---------|
| POST | `/api/llm/agentes` | Cadastra agente com validação ACP | `AgenteDTO` | `AgenteDTO` (sem `acpApiKey`) |
| PUT | `/api/llm/agentes/{id}` | Atualiza agente com validação ACP | `AgenteDTO` | `AgenteDTO` (sem `acpApiKey`) |

---

## 12. Requisitos Especiais

- **Internacionalização:** mensagens de validação via `Translator` (ADR-003), nunca hardcoded.
- **Segurança:** `acpApiKey` mascarado em logs e ausente de DTOs de resposta.

---

## 13. Pontos de Extensão

- **Extensão 1:** Adicionar regra para validar reachability do endpoint ACP (ping) no momento do cadastro (opcional, pode ser assíncrono).

---

## 14. Referências

- ADR-018: Business Rule Chain Pattern
- ADR-019: Service Validator Pattern
- ADR-003: Translator para internacionalização
- Classes existentes: `AgenteChaveApiObrigatoriaAcpRule`, `AgenteBaseUrlValidaAcpRule`, `AgenteProviderApiTypeJuntosAcpRule`
- Change `llm-acp-comunicacao` (TASK-007)

STATUS: DONE

## SUMMARY: CDU003-ValidacaoConfiguracaoACP — caso de uso para validação de configuração ACP de agente, com regras AGENTE_ACP_001/002/003, fluxo de validação e segurança da chave de API.
