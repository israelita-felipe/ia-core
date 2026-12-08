# Test-Case: EventoReportFactory - Service Layer

## Visão Geral

**Classe**: `EventoReportFactory` (extraída de EventoPageViewModel)
**Camada**: Service/Report Layer
**Conformidade ADR-012**:
- **Classe de Teste Base**: `AbstractServiceTest` (ia-core-test)
- **Referências CDU**: CDU100-RefatorarComponentesVaadinMVVM
- **Tipo de Teste**: Unitário + Integração
- **Padrões**: JasperReports, Factory pattern, Locale handling

## Cenários de Teste

### 1. Cenário: createReport Gera EventoReport Com Dados Corretos

**Dado** que EventoDTO válido com todos campos preenchidos
**Quando** factory.createReport(evento) chamado
**Então**
- Retorna EventoReport não-null
- Report contém dados do evento: título, descrição, data, local, conta, calendário
- Report compilável (JasperCompileManager.compileReport)
- Dados do report via JRBeanCollectionDataSource corretos

**Referência RN**: RVW_003

---

### 2. Cenário: createCalendarioReport Consolida Múltiplos Eventos

**Dado** que Collection<EventoDTO> com 3 eventos em datas diferentes
**Quando** factory.createCalendarioReport(eventos) chamado
**Então**
- Retorna CalendarioReport não-null
- Report mostra eventos agrupados por mês/dia
- Cada evento com título, horário, local
- Ordenação cronológica

**Referência RN**: RVW_003

---

### 3. Cenário: createIntencoesEventoReport Gera Relatório De Intenções

**Dado** que EventoDTO com intenções associadas
**Quando** factory.createIntencoesEventoReport(evento) chamado
**Então**
- Retorna IntencoesEventoReport não-null
- Lista intenções do evento: descrição, responsável, status
- Agrupamento por tipo de intenção se aplicável

**Referência RN**: RVW_003

---

### 4. Cenário: gerarPrestacao Gera Prestação De Contas Com Locale

**Dado** que EventoDTO com ID válido, Locale pt_BR
**Quando** factory.gerarPrestacao(eventoId, locale) chamado
**Então**
- Retorna PrestacaoContasReport não-null
- Valores monetários formatados para pt_BR (R$ 1.234,56)
- Datas em formato brasileiro
- Textos traduzidos via Translator para locale

**Referência RN**: RVW_003, ADR-003

---

### 5. Cenário: Factory Injetada No ViewModel Config Funciona

**Dado** que EventoPageViewModelConfig tem @Autowired EventoReportFactory
**Quando** config.createViewModel() → viewModel.createReport(evento)
**Então**
- Factory injetada corretamente (não null)
- Delegação funciona: viewModel.createReport() → factory.createReport()
- ViewModel NÃO instancia EventoReport diretamente

**Referência RN**: RVW_002, RVW_003

---

### 6. Cenário: Factory Trata Evento Sem Dados Opcionais

**Dado** que EventoDTO mínimo (apenas ID e título)
**Quando** factory.createReport(evento) chamado
**Então**
- Report gerado sem erros
- Campos opcionais mostram "Não informado" ou similar
- Não lança NullPointerException

**Referência RN**: RVW_003

---

### 7. Cenário: Factory Performance - Relatório Grande

**Dado** que 100 eventos para CalendarioReport
**Quando** factory.createCalendarioReport(eventos) executado
**Então**
- Completa em < 5 segundos
- Memória razoável (< 100MB heap)
- Report gerado corretamente

**Referência RN**: RVW_003 (performance)

---

## Fluxo do Teste

### Teste Unitário (Mockito)
1. Mock datasource/repository se factory acessa banco
2. Instanciar EventoReportFactory real
3. Criar EventoDTOs de teste (builders)
4. Chamar cada método createXxxReport
5. Verificar report não-null, compila, dados corretos
6. Verificar formatação locale (pt_BR, en_US)
7. Testar caso edge: evento mínimo, lista vazia

### Teste de Integração (JasperReports)
1. @SpringBootTest com factory real
2. Compilar report template (.jrxml) → .jasper
3. Preencher com dados reais → exportar PDF
4. Verificar PDF gerado (tamanho > 0, não corrompido)
5. Opcional: PDFBox para extrair texto e validar conteúdo

### Teste de Contrato (ViewModel)
1. Testar EventoPageViewModel.createReport() delega para factory
2. Mock factory, verify chamada com evento correto
3. Verificar que ViewModel não tem `new EventoReport()` no código