# Sistema de Gerenciamento de Torneios de Basquete 3x3

Aplicação web full-stack em arquitetura monorepo para cadastro e gerenciamento de equipes de torneios amadores de **Basquete 3x3**, com infraestrutura containerizada via Docker Compose, pipeline de CI/CD para Amazon Web Services (AWS) com GitHub Actions e observabilidade completa com Zabbix e Grafana.

## Stack Tecnológico

- **Front-end:** Angular 19 (TypeScript, HTML, SCSS) servido via **Nginx**
- **Back-end:** Java 21 + Spring Boot (Spring Web MVC, Spring Data JPA, Validation, Flyway)
- **Banco de Dados:** PostgreSQL 16
- **Containers / Orquestração:** Docker & Docker Compose
- **Nuvem (Produção / Staging):** Amazon Web Services (AWS EC2 — Ubuntu, instância única com EBS, Elastic IP e Security Group)
- **CI/CD:** GitHub Actions (`appleboy/ssh-action`)
- **Monitoramento:** Zabbix (Server, Web Nginx, Agent) + Grafana
- **Testes / Documentação de API:** Postman

---

## Estrutura do Projeto

```text
/
├── backend/                              # API REST Spring Boot (Java 21)
│   ├── src/
│   ├── pom.xml
│   └── Dockerfile
├── frontend/                             # SPA Angular + Reverse Proxy Nginx
│   ├── src/
│   ├── package.json
│   ├── nginx.conf
│   └── Dockerfile
├── monitoring/
│   └── grafana/
│       ├── dashboards/                   # Dashboard inicial do torneio (PostgreSQL)
│       └── provisioning/                 # Datasources (PostgreSQL + Zabbix) e plugin Zabbix
├── postman/
│   └── basquete-3x3.postman_collection.json
├── .github/
│   └── workflows/
│       ├── deploy-staging.yml            # Deploy automático da branch staging
│       └── deploy-master.yml             # Deploy automático da branch master
├── docker-compose.yml                    # Orquestração completa na rede app-network
├── setup.sql                             # Inicialização do PostgreSQL (equipes + banco zabbix)
├── .env.example                          # Modelo de variáveis de ambiente
└── README.md
```

---

## Como Executar com Docker Compose

1. *(Opcional)* Copie o arquivo de variáveis de ambiente caso deseje personalizar credenciais:
   ```bash
   cp .env.example .env
   ```
2. Suba toda a stack na raiz do repositório:
   ```bash
   docker compose up -d --build
   ```
   *(Ou `docker-compose up -d --build` em ambientes com Compose v1).*

### Serviços e Portas Expostas

| Serviço | URL / Porta | Descrição |
| :--- | :--- | :--- |
| **Front-end (Angular + Nginx)** | `http://localhost` (porta `80`) | Interface web de inscrição e listagem de equipes |
| **Back-end (Spring Boot API)** | `http://localhost:8080` | API REST `/api/equipes` |
| **PostgreSQL** | `localhost:5432` | Banco `basquete3x3` (app) e banco `zabbix` |
| **Zabbix Web** | `http://localhost:8081` | Interface web Zabbix (`Admin` / `zabbix`) |
| **Grafana** | `http://localhost:3000` | Dashboards (`admin` / `admin`) |

---

## Endpoints da API REST

### `POST /api/equipes`
Cadastra uma nova equipe e retorna **HTTP 201 Created** com o registro salvo.

```bash
curl -X POST http://localhost:8080/api/equipes \
  -H "Content-Type: application/json" \
  -d '{
    "nomeTime": "Street Kings 3x3",
    "capitao": "Lucas Silva",
    "cidade": "São Paulo"
  }'
```

**Resposta (`201 Created`):**
```json
{
  "id": 1,
  "nomeTime": "Street Kings 3x3",
  "capitao": "Lucas Silva",
  "cidade": "São Paulo"
}
```

### `GET /api/equipes`
Retorna **HTTP 200 OK** com a lista JSON de todas as equipes cadastradas.

```bash
curl http://localhost:8080/api/equipes
```

### `PUT /api/equipes/{id}`
Atualiza os dados de uma equipe existente no PostgreSQL e retorna **HTTP 200 OK** (ou **HTTP 404 Not Found** caso o ID não exista).

```bash
curl -X PUT http://localhost:8080/api/equipes/1 \
  -H "Content-Type: application/json" \
  -d '{
    "nomeTime": "Street Kings 3x3 Pro",
    "capitao": "Lucas Silva",
    "cidade": "Campinas"
  }'
```

### `DELETE /api/equipes/{id}`
Remove uma equipe cadastrada do PostgreSQL e retorna **HTTP 204 No Content** (ou **HTTP 404 Not Found**).

```bash
curl -X DELETE http://localhost:8080/api/equipes/1
```

### `POST /api/chaveamento/sortear`
Gera (ou refaz) o sorteio do chaveamento em formato de **playoffs**, dividindo em **Chave A** e **Chave B** com pareamento por ordem de inscrição (`1º inscrito x último inscrito`, `2º x penúltimo`, etc., com suporte automático a `BYE` para número ímpar de times) e persiste os confrontos no PostgreSQL, retornando **HTTP 201 Created**.

```bash
curl -X POST http://localhost:8080/api/chaveamento/sortear
```

### `GET /api/chaveamento`
Retorna **HTTP 200 OK** com o chaveamento atual salvo no banco (`chaveA`, `chaveB`, `grandeFinal`) e a flag `desatualizado` indicando se houve adição, edição ou exclusão de equipes desde o último sorteio.

```bash
curl http://localhost:8080/api/chaveamento
```

---

## Documentação e Testes da API (Postman)

A collection pronta com scripts automatizados de validação (`pm.response.to.have.status(201)`, `pm.response.to.have.status(200)` e validação de contrato JSON) está disponível em:

- Arquivo da Collection: [`postman/basquete-3x3.postman_collection.json`](postman/basquete-3x3.postman_collection.json)
- **Link da Documentação Pública no Postman:** [Basquete 3x3 - API de Equipes (Postman Docs)](https://documenter.getpostman.com/view/60182914/2sBYPwZYgc)

### Como executar os testes no Postman
1. Importe `postman/basquete-3x3.postman_collection.json` no Postman.
2. Configure a variável `baseUrl` da Collection para `http://localhost:8080` (ou para `http://<ELASTIC_IP>:8080` na instância EC2 da AWS).
3. Execute o **Collection Runner** para validar todos os testes automatizados (`POST 201`, `GET 200`, `PUT 200`, `PUT 404`, `POST 400`, `POST /chaveamento/sortear 201`, `GET /chaveamento 200` e `DELETE 204`).

---

## Pipeline CI/CD (GitHub Actions + AWS EC2)

O fluxo Git utiliza 3 branches principais:
- `develop`: desenvolvimento contínuo e integração de funcionalidades.
- `staging`: homologação — cada `push` aciona `.github/workflows/deploy-staging.yml`.
- `master`: produção — cada `push` aciona `.github/workflows/deploy-master.yml`.

### Secrets obrigatórios no GitHub (`Settings -> Secrets and variables -> Actions`)
- `AWS_HOST`: Elastic IP (ou IP público) da instância EC2 (Ubuntu).
- `AWS_USERNAME`: Usuário SSH da instância EC2 (padrão no Ubuntu: `ubuntu`).
- `AWS_SSH_KEY`: Conteúdo completo da chave privada SSH (`.pem`) do Key Pair associado à EC2.

*(Opcional)* Defina as variáveis de repositório `AWS_STAGING_DIR` e `AWS_PROD_DIR` caso o projeto esteja clonado fora de `~/basquete-3x3-app`.

### Regras de Entrada (Security Group na AWS EC2)
Libere no Security Group da instância EC2 as portas TCP: `22` (SSH), `80` (Frontend), `8080` (API), `8081` (Zabbix Web) e `3000` (Grafana).

---

## Monitoramento (Zabbix + Grafana)

1. **Zabbix (`http://<HOST>:8081`):**
   - Login padrão: `Admin` / `zabbix`.
   - O `zabbix-agent` (`zabbix-agent2`) conecta ao `zabbix-server-pgsql` utilizando o host `Zabbix server` com `pid: host` e `/var/run/docker.sock:ro` para coletar métricas de **CPU e RAM da EC2** e **métricas individuais dos containers Docker**.
   - Em **Data collection -> Hosts -> `Zabbix server`**, configure a interface para DNS `zabbix-agent:10050` e vincule o template oficial **`Docker by Zabbix agent 2`**.
2. **Grafana (`http://<HOST>:3000`):**
   - Login padrão: `admin` / `admin`.
   - O container já instala automaticamente o plugin oficial `alexanderzobnin-zabbix-app` e provisiona:
     - Datasource **PostgreSQL-Basquete3x3** (conectado ao banco da aplicação).
     - Datasource **Zabbix** (conectado à API JSON-RPC `http://zabbix-web-nginx-pgsql:8080/api_jsonrpc.php`).
     - Dashboard **Basquete 3x3 - Visão Geral do Torneio** (métricas de equipes/cidades do PostgreSQL, CPU e RAM do host EC2 via Zabbix, contagem de containers Docker e gráficos de CPU/Memória por container).
