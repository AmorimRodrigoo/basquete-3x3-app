CREATE TABLE IF NOT EXISTS chaveamento_partidas (
    id BIGSERIAL PRIMARY KEY,
    chave VARCHAR(10) NOT NULL,
    rodada INTEGER NOT NULL,
    nome_rodada VARCHAR(60) NOT NULL,
    ordem INTEGER NOT NULL,
    codigo_jogo VARCHAR(20) NOT NULL,
    equipe1_id BIGINT,
    equipe1_nome VARCHAR(120),
    equipe1_seed INTEGER,
    equipe2_id BIGINT,
    equipe2_nome VARCHAR(120),
    equipe2_seed INTEGER,
    bye BOOLEAN NOT NULL DEFAULT FALSE,
    gerado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_chaveamento_chave_rodada ON chaveamento_partidas (chave, rodada, ordem);
