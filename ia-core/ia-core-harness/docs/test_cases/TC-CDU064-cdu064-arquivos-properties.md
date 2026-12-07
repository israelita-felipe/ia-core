# TC-CDU064 - CDU064-Arquivos-de-Propriedades

## Fonte
Este caso de teste é mantido no AI Unified Process (AUP). Baseado no CDU raiz:
- **CDU**: UC-064

## Metadados

| Campo | Valor |
|-------|-------|
| CDU vinculado | UC-064 |
| Módulo | Todos os módulos modificados |
| Versão | 1.0 |
| Status | Approved |
| RN vinculados | RN-I18N-002 |

## Cenários de Teste

### TC-CDU064-001: Consistência de chaves entre pt_BR e en

**Dado** que os arquivos .properties foram criados/atualizados
**Quando** o validador de consistência é executado
**Então** cada chave em pt_BR tem correspondente em en

**Pré-condições:**
- Arquivos .properties pt_BR e en existem
- Chaves de tradução definidas no código

**Passos:**
1. Extrair todas as chaves do arquivo pt_BR
2. Extrair todas as chaves do arquivo en
3. Comparar conjuntos de chaves
4. Reportar chaves ausentes em qualquer idioma

**Resultado Esperado:**
- Conjuntos de chaves idênticos entre pt_BR e en
- Nenhuma chave ausente

**Referência CDU:** UC-064
**Referência RN:** RN-I18N-002

---

### TC-CDU064-002: Valores traduzidos em ambos os idiomas

**Dado** que os arquivos .properties existem
**Quando** um valor é lido de cada arquivo
**Então** pt_BR tem valores em português e en tem valores em inglês

**Pré-condições:**
- Arquivos .properties pt_BR e en existem

**Passos:**
1. Ler valor de uma chave do arquivo pt_BR
2. Ler o mesmo valor do arquivo en
3. Verificar que estão em idiomas diferentes

**Resultado Esperado:**
- Valor em português no pt_BR
- Valor em inglês no en

**Referência CDU:** UC-064
**Referência RN:** RN-I18N-002
