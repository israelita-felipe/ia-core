# RN-I18N-002

## Visão Geral
Define o suporte a múltiplos idiomas (pt_BR e en) para todos os módulos do ia-core que possuem arquivos de propriedades de tradução.

## Referência
- **CDU**: UC-064, UC-065
- **Service**: Todos os módulos de service-model com arquivos .properties
- **Módulo**: ia-core (todos)
- **Regra**: I18N-002

## Regra

### I18N-002 - Suporte a múltiplos idiomas
- **Nome**: Suporte a múltiplos idiomas (pt_BR e en)
- **Descrição**: Garante que todo módulo com arquivos de tradução possua tanto `_pt_BR.properties` quanto `_en.properties`, permitindo troca de idioma pelo usuário.
- **Critérios**:
  - Todo módulo com `translations_*_pt_BR.properties` deve ter `translations_*_en.properties`
  - As chaves devem ser idênticas entre os dois arquivos
  - Valores em português no arquivo pt_BR, valores em inglês no arquivo en
  - Termos técnicos ou nomes próprios podem ser mantidos em inglês em ambos os arquivos
  - O CoreTranslator deve carregar ambos os prefixos de bundle
- **Severidade**: ERRO
- **Referência CDU**: UC-064, UC-065

## Critérios
- Todo módulo com pt_BR deve ter en equivalente
- Chaves devem ser idênticas entre pt_BR e en
- Valores em português no pt_BR, valores em inglês no en
- CoreTranslator carrega ambos os prefixos de bundle

## Padrão de implementação
- Arquivo pt_BR: `src/main/resources/i18n/translations_<modulo>_pt_BR.properties`
- Arquivo en: `src/main/resources/i18n/translations_<modulo>_en.properties`
- CoreTranslator carrega ambos os basenames para suporte a troca de locale

## Referências
- ADR-003: Translator para i18n
- Classe: `com.ia.core.service.translator.CoreTranslator`
- Nível de confiança: 🟢 CONFIRMED

## Metadados
| Campo | Valor |
|-------|-------|
| Status | Approved |
| Versão | 1.0 |
| Linked OpenSpec change | 2026-12-07-revisao-tradutor-ia-core |
