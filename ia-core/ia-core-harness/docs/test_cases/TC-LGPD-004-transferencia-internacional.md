# TC-LGPD-004 - Transferência Internacional de Dados

## Identificador
TC-LGPD-004

## Título
Transferência Internacional de Dados

## CDU Relacionado
UC-079 - Gerenciar Transferência Internacional de Dados

## RN Relacionada
RN-LGPD-004 - Transferência internacional deve respeitar hipóteses do Art. 33

## Descrição
Verificar se o sistema valida hipóteses do Artigo 33 da LGPD antes de autorizar transferência internacional de dados pessoais.

## Pré-condições
- Módulo ia-core-lgpd-service em execução
- Lista de países com nível de proteção adequado configurada
- Dados pessoais do titular para transferência

## Dados de Teste
- País de destino: "Estados Unidos"
- Nível de proteção: "adequado" (ou não)
- Hipótese do Artigo 33: "garantias contratuais"
- Titular: "Carlos Oliveira", CPF: "111.222.333-44"
- Dados: "nome, email, historico de compras"

## Flogo de Teste

### Cenário de Sucesso - País com Proteção Adequada
1. Enviar POST para `/lgpd/transferencia-internacional` com país de destino com proteção adequada
2. Sistema deve verificar que o país está na lista de adequação
3. Sistema deve autorizar a transferência
4. Sistema deve retornar status 200 OK
5. Operação deve ser registrada em log de auditoria

### Cenário de Sucesso - País sem Proteção Adequada com Garantias
1. Enviar POST para `/lgpd/transferencia-internacional` com país sem proteção adequada
2. Enviar cláusulas contratuais padrão como garantia
3. Sistema deve validar as garantias contratuais
4. Sistema deve autorizar a transferência com garantias
5. Sistema deve retornar status 200 OK

### Cenário de Erro - Sem Hipótese do Artigo 33
1. Enviar POST sem especificar hipótese do Artigo 33
2. Sistema deve rejeitar a transferência
3. Sistema deve retornar status 400 Bad Request
4. Mensagem de erro deve indicar que nenhuma hipótese foi atendida

### Cenário de Erro - País sem Proteção e sem Garantias
1. Enviar POST para país sem proteção adequada sem garantias contratuais
2. Sistema deve rejeitar a transferência
3. Sistema deve retornar status 403 Forbidden
4. Mensagem de erro deve indicar que garantias são obrigatórias

## Cenário de Teste

**Passos:**
1. Executar a operação descrita.
2. Verificar o resultado.

**Resultado Esperado:**
A operação é executada com sucesso.

## Validações Esperadas
- [ ] País com proteção adequada autoriza transferência (RN-LGPD-004.1)
- [ ] País sem proteção requer garantias contratuais (RN-LGPD-004.2)
- [ ] Titular é informado sobre transferência internacional (RN-LGPD-004.3)
- [ ] Transferência é registrada em log de auditoria (RN-LGPD-004.4)
- [ ] Transferências sem hipótese válida são rejeitadas



## Rastreabilidade

Este caso de teste realiza o caso de uso **UC-079** e valida a regra de negócio **RN-LGPD-004**.

## Resultado Esperado
Todos os cenários de teste passam com status esperado e validações do Artigo 33 aplicadas.

---
*Este documento segue o padrao AI Unified Process (AIUP).*


## Metadados

| Campo | Valor |
|-------|-------|
| Status | Approved |

