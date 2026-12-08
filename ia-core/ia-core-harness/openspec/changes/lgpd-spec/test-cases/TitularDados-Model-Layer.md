# Caso de Teste: TitularDados - Model Layer

## Descrição
Testa a entidade `TitularDados`, validando a pseudonimização de contato, o hash determinístico por paróquia, a criptografia reversível e o estado de anonimização.

## Classe Testada
`com.ia.biblia.model.lgpd.TitularDados`

## Tipo de Teste
Unitário (JUnit 5)

## Referência
- **CDU**: CDU046-Manter Titular de Dados
- **RN**: `TIT_001` a `TIT_009` (RN/Manter-Titular-Dados)
- **OpenSpec**: `lgpd-protecao-dados-fieis`
- **ADR-007**: BaseEntity
- **ADR-020**: SuperBuilder
- **ADR-015**: TSID

## Cenários

### Cenário: Constrói TitularDados válido
- **Dado** pessoa, e-mail, telefone, paróquia
- **Quando** instancia com `@SuperBuilder`
- **Então** `emailCriptografado` e `emailHash` devem ser preenchidos
- **E** `telefoneCriptografado` e `telefoneHash` devem ser preenchidos
- **E** `anonimizado` deve ser `false`

### Cenário: Hash determinístico por paróquia
- **Dado** mesmo e-mail em duas paróquias diferentes
- **Quando** calcula hash
- **Então** `emailHash` deve ser diferente entre as paróquias
- **E** mesmo e-mail na mesma paróquia deve gerar mesmo hash

### Cenário: Normalização antes do hash
- **Dado** telefone `(11) 98765-4321` e `11987654321`
- **Quando** normaliza e calcula hash
- **Então** ambos devem gerar o mesmo `telefoneHash`

### Cenário: Criptografia AES-GCM com versão de chave
- **Dado** e-mail informado
- **Quando** cifra
- **Então** `emailCriptografado` deve conter versão da chave no payload
- **E** descriptografia deve usar a chave correta pela versão

### Cenário: Anonimização destrói contato
- **Dado** titular com dados de contato
- **Quando** anonimiza
- **Então** `emailCriptografado`, `telefoneCriptografado`, `emailHash`, `telefoneHash` devem ser destruídos
- **E** `anonimizado` deve ser `true`
- **E** `pseudonimo` deve ser gerado (HMAC do TSID)

### Cenário: Pseudônimo determinístico
- **Dado** mesmo titular anonimizado duas vezes
- **Quando** gera `pseudonimo`
- **Então** deve ser o mesmo valor (determinístico)
- **E** deve permitir agregação contábil estável

### Cenário: equals e hashCode por ID
- **Dado** dois TitularDados com mesmo ID
- **Quando** compara
- **Então** são iguais e têm mesmo `hashCode`

## Critérios de Aceitação
- Hash determinístico por paróquia (HMAC-SHA-256)
- Criptografia reversível com rotação de chave
- Anonimização irreversível e terminal
- Cobertura mínima de 85% da entidade (ADR-012)