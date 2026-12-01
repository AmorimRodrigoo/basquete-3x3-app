-- Script de inicialização do PostgreSQL (executado no primeiro start do container db)
-- 1. Cria a tabela principal da aplicação no banco basquete3x3 (idempotente com Flyway)
CREATE TABLE IF NOT EXISTS equipes (
    id BIGSERIAL PRIMARY KEY,
    nome_time VARCHAR(120) NOT NULL,
    capitao VARCHAR(120) NOT NULL,
    cidade VARCHAR(120) NOT NULL,
    criado_em TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_equipes_cidade ON equipes (cidade);

-- 2. Cria usuário e banco de dados dedicados para o Zabbix Server
DO $$
BEGIN
    IF NOT EXISTS (SELECT FROM pg_catalog.pg_roles WHERE rolname = 'zabbix') THEN
        CREATE ROLE zabbix LOGIN PASSWORD 'zabbix_pass';
    END IF;
END
$$;

SELECT 'CREATE DATABASE zabbix OWNER zabbix'
WHERE NOT EXISTS (SELECT FROM pg_database WHERE datname = 'zabbix')\gexec
