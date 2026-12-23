-- VLLM20261221000400__rename_ontologia_to_llm_ontologia.sql (ia-core-llm-service)
-- Padroniza o nome da tabela da entidade Ontologia para o prefixo LLM_.
-- Plano de dados: ia-core-harness/openspec/changes/llm-dialogue-ontology-flows/data-plan-ontologia.md
-- A tabela antiga não tinha repositório/uso em runtime; os dados devem ser
-- exportados antes do deploy.

CREATE TABLE IF NOT EXISTS LARGE_LANGUAGE_MODEL.LLM_ONTOLOGIA (
    id BIGINT NOT NULL PRIMARY KEY,
    version BIGINT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    iri VARCHAR(500) NOT NULL,
    nome VARCHAR(200) NOT NULL,
    descricao VARCHAR(2000),
    versao VARCHAR(50),
    prefixo VARCHAR(100),
    namespace VARCHAR(500),
    formato VARCHAR(20),
    conteudo CLOB,
    consistente BOOLEAN DEFAULT TRUE,
    ultima_modificacao TIMESTAMP,
    data_criacao TIMESTAMP
);

DROP TABLE IF EXISTS LARGE_LANGUAGE_MODEL.ONTOLOGIA;
