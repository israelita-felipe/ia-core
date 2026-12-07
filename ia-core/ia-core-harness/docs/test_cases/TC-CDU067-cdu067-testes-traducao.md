# TC-CDU067 - CDU067-Testes-de-Traducao

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-067

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-067 |
| Módulo | Todos os módulos modificados |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-005 |

## Cenários de Teste

### TC-CDU067-001: Teste de chave de tradução retorna valor não-vazio

**Dado** que o módulo foi modificado com novas chaves
**Quando** um teste chama `getTranslator().getTranslation("chave")`
**Então** o retorno não é vazio nem igual à própria chave

**Pré-condições:**
- Arquivos .properties atualizados
- Classe de teste criada

**Passos:**
1. Executar teste JUnit 5 para cada chave de tradução
2. Verificar que o retorno não é nulo nem vazio
3. Verificar que o retorno não é igual à própria chave (indica chave não encontrada)

**Resultado Esperado:**
- Todas as chaves retornam valor traduzido
- Nenhuma chave retorna a própria chave como valor

**Referência CDU:** UC-067
**Referência RN:** RN-I18N-005

---

### TC-CDU067-002: Cobertura de testes de tradução ≥ 85%

**Dado** que os testes de tradução foram criados
**Quando** o relatório de cobertura JaCoCo é gerado
**Então** a cobertura de testes de tradução é ≥ 85%

**Pré-condições:**
- Testes de tradução criados e executados
- Plugin JaCoCo configurado

**Passos:**
1. Executar `mvn verify jacoco:report`
2. Ler o relatório de cobertura em `target/site/jacoco/index.html`
3. Verificar que a cobertura da camada de tradução é ≥ 85%

**Resultado Esperado:**
- Cobertura ≥ 85% nos módulos de tradução
- Relatórios gerados

**Referência CDU:** UC-067
**Referência RN:** RN-I18N-005
