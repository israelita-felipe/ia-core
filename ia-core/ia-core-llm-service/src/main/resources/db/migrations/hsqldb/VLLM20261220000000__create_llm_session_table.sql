-- VLLM20261220000000__create_llm_session_table.sql (ia-core-llm-service)
-- Cria a tabela da entidade LlmSession, que não existia nas migrations
-- (o schema só tinha LLM_CONTEXTO_CONVERSAO, legada).
-- Dependencies: VLLM20250210130000__create_agente_table.sql

CREATE TABLE IF NOT EXISTS LARGE_LANGUAGE_MODEL.LLM_SESSION (
    id BIGINT NOT NULL PRIMARY KEY,
    version BIGINT,
    created_at TIMESTAMP,
    updated_at TIMESTAMP,
    created_by VARCHAR(255),
    updated_by VARCHAR(255),
    session_id VARCHAR(100) NOT NULL,
    tipo_sessao VARCHAR(30) NOT NULL,
    status VARCHAR(20) NOT NULL,
    usuario_id VARCHAR(100) NOT NULL,
    agente_id BIGINT,
    contexto_inicial CLOB,
    contexto_ontologia CLOB,
    contexto_entendimento CLOB,
    dominio VARCHAR(200),
    historico CLOB,
    data_inicio TIMESTAMP WITH TIME ZONE NOT NULL,
    data_fim TIMESTAMP WITH TIME ZONE,
    ultima_atividade TIMESTAMP WITH TIME ZONE,
    total_axiomas_extraidos INTEGER DEFAULT 0,
    ontologia_consistente BOOLEAN DEFAULT TRUE,
    inconsistencias_corrigidas INTEGER DEFAULT 0,
    CONSTRAINT uq_llm_session_session_id UNIQUE (session_id),
    CONSTRAINT fk_llm_session_agente FOREIGN KEY (agente_id)
        REFERENCES LARGE_LANGUAGE_MODEL.LLM_AGENTE(id)
);
