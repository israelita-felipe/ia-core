# UC-062 - Substituição de Strings na Camada Service

## Identificador
UC-062

## Objetivo
Substituir strings hardcoded em exceções e validações da camada service (security-service, service) por chamadas ao mecanismo Translator.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-002
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-001
- TC vinculados: TC-CDU062

## Atores
- Engenheiro de Software (implementa substituições)

## Pré-condições
- Inventário de strings hardcoded concluído (UC-061)
- Classes Translator existentes nos módulos service-model

## Pós-condições
- Todas as exceções de serviço usam `getTranslator().getTranslation("chave")`
- Nenhuma string hardcoded de erro permanece na camada service revisada

## Fluxo principal
1. Para cada string hardcoded identificada no inventário (UC-061):
   a. Criar chave de tradução no arquivo .properties do módulo
   b. Substituir `throw new Exception("string hardcoded")` por `throw new Exception(getTranslator().getTranslation("chave"))`
2. Verificar compilação dos módulos alterados
3. Executar testes existentes para garantir não regressão

## Fluxos alternativos
- AF-1 (Exceção sem Translator disponível): Se a classe de serviço não implementa HasTranslator, injetar Translator via construtor ou campo

## Fluxos de exceção
- EX-1 (Chave duplicada): Se a chave já existe no .properties, reutilizar em vez de criar nova

## Pós-condições
- Exceções de serviço traduzidas
- Compilação bem-sucedida
- Sem regressão de testes

## Regras de negócio
- RN-I18N-001: Todas as strings visíveis ao usuário devem ser traduzidas

## Casos de teste
- TC-CDU062: Validação de substituição de strings na camada service

## Nível de confiança
🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | ia-core-security-service, ia-core-service |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
