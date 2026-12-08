# UC-064 - Arquivos de Propriedades (pt_BR e en)

## Identificador
UC-064

## Objetivo
Criar e atualizar arquivos `.properties` (pt_BR e en) para todas as novas chaves de tradução identificadas durante a revisão.

## Rastreabilidade
- Fonte: Revisão completa do mecanismo de tradução (ia-core)
- Artefato OpenSpec: change `2026-12-07-revisao-tradutor-ia-core`, task T-004
- Documento AUP: este arquivo
- RN vinculados: RN-I18N-002
- TC vinculados: TC-CDU064

## Atores
- Engenheiro de Software (cria/atualiza arquivos .properties)
- Tradutor/Localizador (revisa traduções para en)

## Pré-condições
- Chaves de tradução definidas nos códigos fonte (UC-062, UC-063)

## Pós-condições
- Cada chave de tradução tem entrada em `translations_*_pt_BR.properties`
- Cada chave de tradução tem entrada em `translations_*_en.properties`
- Arquivos .properties seguem o padrão de nomenclatura e formatação existente

## Fluxo principal
1. Para cada módulo modificado (UC-062, UC-063):
   a. Abrir/criar `translations_*_pt_BR.properties`
   b. Adicionar cada nova chave com tradução em português
   c. Abrir/criar `translations_*_en.properties`
   d. Adicionar cada nova chave com tradução em inglês
2. Verificar consistência de chaves entre pt_BR e en
3. Validar formatação dos arquivos .properties

## Fluxos alternativos
- AF-1 (Chave existente): Se a chave já existe no .properties, atualizar o valor se necessário

## Fluxos de exceção
- EX-1 (Chave ausente em um idioma): Se uma chave existe em pt_BR mas não em en, marcar para tradução

## Pós-condições
- Arquivos .properties completos e consistentes
- Suporte a pt_BR e em todos os módulos modificados

## Regras de negócio
- RN-I18N-002: Suporte a múltiplos idiomas (pt_BR e en)

## Casos de teste
- TC-CDU064: Validação de arquivos .properties

## Nível de confiança
🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Módulo | Todos os módulos modificados |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
