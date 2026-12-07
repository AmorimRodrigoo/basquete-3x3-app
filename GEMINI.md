# Especificação de Projeto: Sistema de Gerenciamento de Torneios de Basquete 3x3

## 1. Visão Geral do Projeto
Desenvolvimento de uma aplicação web full-stack para gerenciamento de torneios amadores de Basquete 3x3. O sistema deve contemplar Front-end, Back-end, Banco de Dados, Infraestrutura containerizada, Pipeline de CI/CD em nuvem (AWS) e Monitoramento.

## 2. Stack Tecnológico
- **Front-end:** Angular (TypeScript, HTML, CSS/SCSS).
- **Back-end:** Java com Spring Boot (Spring Web, Spring Data JPA).
- **Banco de Dados:** PostgreSQL.
- **Infraestrutura/Containers:** Docker e Docker Compose.
- **Nuvem de Produção:** Amazon Web Services (AWS) - EC2 (Ubuntu, instância única com EBS, Elastic IP e Security Group).
- **CI/CD:** GitHub Actions (Deploy automatizado via SSH).
- **Monitoramento:** Zabbix (Server, Web, Agent) e Grafana.
- **Testes/Documentação de API:** Postman.

## 3. Estrutura de Diretórios Esperada
O projeto deve seguir a arquitetura de monorepo para facilitar a orquestração via Docker.

```text
/basquete-3x3-app
│
├── /backend                 # Aplicação Spring Boot
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
│
├── /frontend                # Aplicação Angular
│   ├── src/
│   ├── package.json
│   └── Dockerfile
│
├── /.github
│   └── /workflows
│       ├── deploy-staging.yml
│       └── deploy-master.yml
│
├── docker-compose.yml       # Orquestração geral (DB, API, Front, Monitoramento)
├── README.md                # Documentação e link do Postman
└── setup.sql                # (Opcional) Script de inicialização do DB
```

## 4. Especificações do Back-end (Spring Boot)
A API deve ser RESTful, recebendo e retornando dados no formato JSON.
- **Entidade Principal:** `Equipe`
  - Campos: `id` (UUID ou Long, PK), `nomeTime` (String), `capitao` (String), `cidade` (String).
- **Endpoints Exigidos:**
  - `POST /api/equipes`: Recebe um JSON da `Equipe`, salva no banco de dados e retorna HTTP 201 com o objeto salvo.
  - `GET /api/equipes`: Retorna HTTP 200 com uma lista (JSON) de todas as equipes cadastradas.
- **Configurações:** O `application.properties` ou `application.yml` deve estar configurado para ler variáveis de ambiente (ENV VARS) injetadas pelo Docker Compose para a conexão com o PostgreSQL.

## 5. Especificações do Front-end (Angular)
- **Componentes:**
  - `EquipeFormComponent`: Contém um formulário HTML para os campos Nome do Time, Capitão e Cidade. Deve fazer um POST para o Back-end.
  - `EquipeListComponent`: Contém uma tabela que exibe as equipes cadastradas, alimentada por um GET no Back-end no momento da inicialização (`ngOnInit`).
- **Serviços:** `EquipeService` para gerenciar as chamadas HTTP (HttpClient) para a API.
- O Dockerfile do Front-end deve compilar o projeto Angular e servi-lo utilizando o **Nginx**.

## 6. Especificações de Docker (docker-compose.yml)
O arquivo `docker-compose.yml` na raiz deve definir os seguintes serviços em uma mesma rede (`app-network`):
1. **db:** Imagem oficial do PostgreSQL.
2. **backend:** Build a partir do `./backend/Dockerfile`. Depende do `db`. Expõe a porta 8080.
3. **frontend:** Build a partir do `./frontend/Dockerfile`. Expõe a porta 80.
4. **zabbix-server-pgsql:** Servidor do Zabbix.
5. **zabbix-web-nginx-pgsql:** Interface Web do Zabbix (expor porta 8081).
6. **zabbix-agent:** Agente de monitoramento.
7. **grafana:** Imagem oficial do Grafana (expor porta 3000).

## 7. Pipeline CI/CD (GitHub Actions)
- O projeto utilizará Git com 3 branches principais: `develop`, `staging`, e `master`.
- O workflow (`deploy-master.yml` e `deploy-staging.yml`) deve reagir ao evento de `push` nas respectivas branches.
- O Action usará `appleboy/ssh-action` para conectar na instância EC2 da AWS usando Secrets (`AWS_HOST`, `AWS_USERNAME`, `AWS_SSH_KEY`).
- Comandos a serem executados na máquina: `git pull`, seguido de `docker-compose up -d --build`.

## 8. Monitoramento (Zabbix e Grafana)
- O Zabbix coletará métricas do host da instância EC2 da AWS (CPU, RAM).
- O Grafana conectará à API do Zabbix (através de plugin) e ao PostgreSQL para criar dashboards visuais que demonstram a saúde da aplicação.

## 9. Requisitos do Postman
- Criar uma Collection para testar os endpoints de GET e POST.
- Adicionar scripts de teste em cada requisição validando o Status Code (ex: `pm.response.to.have.status(200);`).
- Exportar a documentação pública e inserir o link no `README.md`.