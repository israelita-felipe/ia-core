# RN-LGPD-001 - Consentimento deve ser livre, informado e inequívoco

## Visão Geral
Regra de negócio que define os requisitos para validação de consentimento do titular de dados pessoais, conforme Artigo 7º e Artigo 11 da LGPD (Lei 13.709/2018).

## Referência
- CDU: UC-LGPD-001 (Gerenciar Consentimento do Titular)
- Módulo: ia-core-lgpd-service
- Change: lgpd-spec

## Regras de Negócio

### RN-LGPD-001.1 - Consentimento Livre
O consentimento do titular não pode ser obtido mediante coação, condicionamento ou oferta de vantagens indevidas. Qualquer indício de condicionamento invalida o consentimento.

**Critério:** O campo `condicionado` deve ser falso e o campo `livre` deve ser verdadeiro no registro de consentimento.

### RN-LGPD-001.2 - Consentimento Informado
O titular deve receber informações claras, adequadas e ostensivas sobre a finalidade do tratamento, o tipo de dados coletados, o uso que será feito e os eventuais compartilhamentos antes de manifestar consentimento.

**Critério:** O campo `informacoes_fornecidas` deve ser verdadeiro e o campo `versao_termos` deve estar preenchido.

### RN-LGPD-001.3 - Consentimento Inequívoco
O consentimento deve ser manifestação clara e positiva da vontade do titular. Aceitação tácita ou silêncio não constituem consentimento válido.

**Critério:** O campo `manifestacao_positiva` deve ser verdadeiro. Aceitações por omissão são rejeitadas.

### RN-LGPD-001.4 - Revogação a Qualquer Momento
O titular pode revogar o consentimento a qualquer momento, com facilidade equivalente à da manifestação inicial. A revogação não compromete a legalidade do tratamento realizado antes da revogação.

**Critério:** O endpoint de revogação deve estar disponível e a operação deve ser registrada com timestamp.

## Padrão de Implementação
Implementar via Business Rule Chain (ADR-018) com regras sequenciais: validar livre → validar informado → validar inequívoco → permitir revogação. Usar Service Validator (ADR-019) para registro dinâmico de validadores. Todas as mensagens via Translator (ADR-003) com chaves `lgpd.consentimento.*`.

## Referências
- Lei 13.709/2018 (LGPD), Art. 7º, inciso I e Art. 11
- Change OpenSpec: lgpd-spec
- CDU vinculado: UC-LGPD-001
