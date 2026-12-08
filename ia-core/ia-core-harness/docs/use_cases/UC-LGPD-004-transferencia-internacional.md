# UC-LGPD-004 - Gerenciar Transferência Internacional de Dados

## Identificador
UC-LGPD-004

## Titulo
Gerenciar Transferência Internacional de Dados

## Descricao
Caso de uso para validação e registro de transferência internacional de dados pessoais, conforme Lei Geral de Proteção de Dados (LGPD - Lei 13.709/2018), Artigo 33.

## Rastreabilidade
- Fonte: change lgpd-spec (openspec/changes/lgpd-spec/)
- Regra de negocio: RN-LGPD-004 (Transferência internacional deve respeitar hipóteses do Art. 33)
- ADR vinculado: ADR-018 (Business Rule Chain Pattern)
- Change OpenSpec: lgpd-spec
- Documento AUP: este arquivo

## Atores
- Encarregado de Proteção de Dados (DPO)
- Controlador de Dados
- Destinatário em País Estrangeiro

## Pré-condições
- Módulo ia-core-lgpd-model compilado e disponível
- Anotação @LgpdInternationalTransfer definida
- Lista de países com nível de proteção adequado definida

## Pós-condições
- Transferência internacional só ocorre se houver uma das hipóteses do Art. 33
- Garantias de proteção de dados são verificadas antes da transferência
- Operação de transferência é registrada no log de auditoria
- Titular é informado sobre a transferência internacional

## Objetivo
Garantir que a transferência internacional de dados pessoais respeite as hipóteses e garantias previstas na LGPD, conforme Artigo 33.

## Fluxo principal
1. Controlador solicita transferência internacional de dados pessoais
2. Sistema verifica se o país de destino possui nível de proteção adequado
3. Sistema valida se há uma das hipóteses do Artigo 33 aplicável
4. Sistema verifica garantias contratuais (cláusulas padrão, BCR, selos)
5. Sistema registra a transferência no log de auditoria
6. Sistema autoriza ou rejeita a transferência

## Fluxos alternativos
- A1: País de destino não possui nível de proteção adequado
  1. Sistema identifica que o país não está na lista de adequação
  2. Sistema exige garantias contratuais adicionais (cláusulas contratuais padrão)
  3. Sistema submete a transferência para aprovação do DPO
  4. DPO aprova ou rejeita com base nas garantias apresentadas

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Regra de negocio | RN-LGPD-004 |
| Caso de teste vinculado | TC-LGPD-004 |
| Change OpenSpec | lgpd-spec |

---
*Este documento segue o padrao AI Unified Process (AIUP).*
