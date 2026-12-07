# Guia de Estudo e Arquitetura — Sistema de Gerenciamento de Torneios de Basquete 3x3

Este documento mapeia **cada critério da rubrica de avaliação (10,0 pontos)** diretamente para os arquivos do projeto, explica **como cada parte funciona na arquitetura** e traz os **comandos práticos para demonstrar e inspecionar tudo rodando na VM AWS EC2**.

---

## Visão Geral da Arquitetura

```mermaid
flowchart LR
    Dev["Desenvolvedor (Git Local)<br/>develop / staging / master"] -->|git push| GH["GitHub Repository"]
    GH -->|push staging ou master| GHA["GitHub Actions<br/>appleboy/ssh-action"]
    GHA -->|SSH porta 22 + git pull + docker compose| EC2

    User["Navegador (Qualquer Dispositivo)"] -->|HTTP :80| Front
    Postman["Postman (Testes e Docs)"] -->|HTTP :8080| Back
    User -->|HTTP :8081| ZbxWeb
    User -->|HTTP :3000| Graf

    subgraph EC2["AWS EC2 (t3.small Ubuntu + EBS + Elastic IP + Security Group)"]
        subgraph Net["Docker Network: app-network (bridge)"]
            Front["basquete-frontend<br/>Angular 19 + Nginx (:80)"] -->|/api/ proxy_pass| Back["basquete-backend<br/>Spring Boot + Java 21 (:8080)"]
            Back -->|JDBC :5432| DB[("basquete-db<br/>PostgreSQL 16<br/>Vol: postgres_data")]
            ZbxAgent["basquete-zabbix-agent<br/>zabbix-agent2 + docker.sock (:10050)"] -->|CPU/RAM + Docker| ZbxSrv["basquete-zabbix-server<br/>(:10051)"]
            ZbxSrv -->|SQL :5432| DB
            ZbxWeb["basquete-zabbix-web<br/>(:8081 -> :8080)"] --> ZbxSrv
            ZbxWeb --> DB
            Graf["basquete-grafana<br/>(:3000) Vol: grafana_data"] -->|API JSON-RPC| ZbxWeb
            Graf -->|SQL :5432| DB
        end
    end
```

### Mapa Rápido da Avaliação (10,0 pontos)

| Critério da Avaliação | Pontos | Principais Arquivos no Projeto |
| :--- | :---: | :--- |
| **1. Aplicação (GET/POST JSON, Back + Front)** | 2,0 | `backend/src/main/java/_x3play/main/controller/EquipeController.java`, `frontend/src/app/services/equipe.service.ts`, `frontend/nginx.conf` |
| **2. Base de Dados (Armazenar e Alterar)** | 1,0 | `backend/src/main/java/_x3play/main/model/Equipe.java`, `backend/src/main/java/_x3play/main/repository/EquipeRepository.java`, `setup.sql`, `backend/src/main/resources/db/migration/V1__create_equipes_table.sql` |
| **3. Docker (Front, Back, DB e Serviços)** | 1,0 | `docker-compose.yml`, `backend/Dockerfile`, `frontend/Dockerfile` |
| **4. GIT (3+ branches + GitHub)** | 1,0 | Branches `develop`, `staging`, `master` no GitHub (`AmorimRodrigoo/basquete-3x3-app`) |
| **5. Produção na Nuvem AWS** | 1,0 | AWS EC2 (`t3.small`), EBS, Elastic IP, Security Group — `GEMINI.md`, `README.md` |
| **6. CI/CD Automático (`staging` e `master`)** | 1,0 | `.github/workflows/deploy-staging.yml`, `.github/workflows/deploy-master.yml` |
| **7. Monitoramento (Zabbix Docker + Grafana)** | 2,0 | `docker-compose.yml`, `monitoring/grafana/provisioning/datasources/datasources.yml`, `monitoring/grafana/dashboards/basquete-3x3-overview.json` |
| **8. Postman (Testes + Documentação Pública)** | 1,0 | `postman/basquete-3x3.postman_collection.json`, `README.md` |

---

## 1. Aplicação — GET, POST com JSON, Back-end e Front-end (2,0 pontos)

### 1.1. Back-end (Java 21 + Spring Boot — Arquitetura em Camadas)

O back-end segue a arquitetura em camadas clássica (**Controller → Service → Repository → Model/DB**) com **DTOs** para separar o contrato JSON da entidade de banco:

- **`backend/src/main/java/_x3play/main/controller/EquipeController.java`** — *Camada Web / REST:*
  - `@RestController` + `@RequestMapping("/api/equipes")` expõe a API REST e serializa/desserializa **JSON** automaticamente via biblioteca Jackson.
  - `@PostMapping`: recebe `@Valid @RequestBody EquipeRequest`, chama o service e devolve **HTTP `201 Created`** com o JSON da equipe salva.
  - `@GetMapping`: devolve **HTTP `200 OK`** com um array JSON de todas as equipes.
  - `@PutMapping("/{id}")`: recebe `@PathVariable Long id` e `@Valid @RequestBody EquipeRequest`, atualiza o registro no PostgreSQL e devolve **HTTP `200 OK`** (ou **HTTP `404 Not Found`** via `EquipeNotFoundException` se o ID não existir).
  - `@DeleteMapping("/{id}")`: remove a equipe do PostgreSQL e devolve **HTTP `204 No Content`** (ou **HTTP `404 Not Found`**).
- **`backend/src/main/java/_x3play/main/controller/ChaveamentoController.java`** e **`ChaveamentoService.java`** — *Playoffs (Chaves A e B):*
  - `POST /api/chaveamento/sortear` (**HTTP `201 Created`**): ordena as equipes por `id ASC`, realiza o pareamento `1º x último`, `2º x penúltimo`, divide alternadamente entre **Chave A** e **Chave B**, gera todas as rodadas até a **Grande Final** (com `BYE` automático se o total for ímpar) e persiste em `chaveamento_partidas` (migration `V2__create_chaveamento_partidas_table.sql`).
  - `GET /api/chaveamento` (**HTTP `200 OK`**): retorna o chaveamento salvo e calcula a flag `desatualizado` sempre que equipes forem adicionadas, editadas ou excluídas, permitindo refazer o sorteio.
- **`backend/src/main/java/_x3play/main/dto/EquipeRequest.java`** e **`EquipeResponse.java`** — *Camada de DTOs:*
  - Usam `record` do Java (imutáveis e concisos).
  - `EquipeRequest` valida o JSON de entrada com Bean Validation (`@NotBlank` e `@Size(max = 120)`).
  - `EquipeResponse` controla exatamente quais campos saem na resposta (`id`, `nomeTime`, `capitao`, `cidade`), sem expor detalhes internos da entidade JPA.
- **`backend/src/main/java/_x3play/main/service/EquipeService.java`** — *Camada de Regras de Negócio:*
  - `@Transactional` em `criar()` e `atualizar()` garante atomicidade na gravação/edição e limpa espaços extras com `.trim()`.
  - `@Transactional(readOnly = true)` em `listarTodas()` otimiza a leitura e ordena do cadastro mais recente para o mais antigo (`Sort.Direction.DESC, "id"`).
- **`backend/src/main/java/_x3play/main/exception/GlobalExceptionHandler.java`** e **`EquipeNotFoundException.java`** — *Tratamento Global de Erros:*
  - `@RestControllerAdvice` intercepta falhas de validação (`MethodArgumentNotValidException` → **HTTP `400`** com mapa `campos`) e registros inexistentes (`EquipeNotFoundException` → **HTTP `404`** com mensagem padronizada).
- **`backend/src/main/java/_x3play/main/config/CorsConfig.java`** — *Cross-Origin Resource Sharing:*
  - Libera chamadas de origens configuráveis (`app.cors.allowed-origin-patterns`) para `/api/**`.

### 1.2. Front-end (Angular 19 Standalone + Reverse Proxy Nginx)

- **`frontend/src/app/app.config.ts`**: registra `provideHttpClient()` para habilitar requisições HTTP em toda a aplicação.
- **`frontend/src/environments/environment.ts`**: define `apiUrl: '/api/equipes'` (caminho relativo, sem fixar o IP da EC2 no código compilado).
- **`frontend/src/app/models/equipe.model.ts`**: interfaces TypeScript `Equipe` e `NovaEquipe` espelhando o JSON da API.
- **`frontend/src/app/services/equipe.service.ts`**: camada HTTP com `listarEquipes()` (`GET`), `criarEquipe()` (`POST`) e `atualizarEquipe()` (`PUT /api/equipes/{id}`).
- **`frontend/src/app/components/equipe-form/equipe-form.component.ts`**: formulário com Reactive Forms suportando cadastro (`POST`) e modo de edição (`PUT`, com botão **Cancelar edição**), emitindo `@Output() equipeCadastrada` e `@Output() equipeAtualizada`.
- **`frontend/src/app/components/equipe-list/equipe-list.component.ts`**: tabela com carregamento via `ngOnInit()`, filtro em tempo real, botão **Editar** e botão **Excluir** (`DELETE /api/equipes/{id}`).
- **`frontend/src/app/components/chaveamento/chaveamento.component.ts`**: visualização gráfica de playoffs com **Chave A**, **Grande Final** ao centro e **Chave B** espelhada, botão **Sortear Chaveamento / Refazer Sorteio** e banner de aviso automático quando a lista de equipes muda.
- **`frontend/src/app/app.component.ts`** e **`app.component.html`**: orquestra formulário, listagem e contadores de resumo.
- **`frontend/nginx.conf`**: serve a SPA Angular (`try_files $uri $uri/ /index.html`) e atua como **Proxy Reverso** encaminhando `/api/` para `http://backend:8080/api/`.

### Comandos para testar GET/POST diretamente no terminal (ou na VM)

```bash
# Testar POST (cria uma equipe e retorna HTTP 201 + JSON)
curl -i -X POST http://localhost:8080/api/equipes \
  -H "Content-Type: application/json" \
  -d '{"nomeTime":"Quadra Sul 3x3","capitao":"Rafael Costa","cidade":"Curitiba"}'

# Testar GET (retorna HTTP 200 + lista JSON)
curl -i http://localhost:8080/api/equipes

# Testar PUT (atualiza uma equipe existente no PostgreSQL e retorna HTTP 200)
curl -i -X PUT http://localhost:8080/api/equipes/1 \
  -H "Content-Type: application/json" \
  -d '{"nomeTime":"Quadra Sul Pro","capitao":"Rafael Costa","cidade":"Florianópolis"}'

# Testar proxy reverso do Nginx (Front-end repassando para o Back-end na porta 80)
curl -i http://localhost/api/equipes
```

---

## 2. Base de Dados — Armazenar e Alterar Dados (1,0 ponto)

- **`backend/src/main/java/_x3play/main/model/Equipe.java`**: entidade JPA mapeada na tabela `equipes`, com chave primária auto-incremento (`IDENTITY`) e `@PrePersist` para `criado_em`.
- **`backend/src/main/java/_x3play/main/repository/EquipeRepository.java`**: estende `JpaRepository<Equipe, Long>`.
- **`backend/src/main/resources/application.properties`**: conexão JDBC via ENV VARS, Hibernate `validate` e Flyway habilitado.
- **`backend/src/main/resources/db/migration/V1__create_equipes_table.sql`** e **`setup.sql`**: criação idempotente da tabela `equipes`, índice `idx_equipes_cidade` e banco/role `zabbix`.
- **`docker-compose.yml`**: volume nomeado `postgres_data` persistido no disco EBS da EC2.

### Comandos para inspecionar o PostgreSQL rodando na VM EC2

```bash
docker exec -it basquete-db psql -U basquete -d basquete3x3 -c "\l"
docker exec -it basquete-db psql -U basquete -d basquete3x3 -c "\dt"
docker exec -it basquete-db psql -U basquete -d basquete3x3 -c "SELECT * FROM equipes ORDER BY id DESC;"
docker volume inspect basquete-3x3-app_postgres_data
```

---

## 3. Docker — Containerização e Orquestração (1,0 ponto)

- **`backend/Dockerfile`**: multi-stage build (`eclipse-temurin:21-jdk-alpine` → `eclipse-temurin:21-jre-alpine` com usuário não-root `appuser`).
- **`frontend/Dockerfile`**: multi-stage build (`node:20-alpine` → `nginx:1.27-alpine`).
- **`docker-compose.yml`**: orquestra os 7 serviços na rede bridge `app-network` com `healthcheck`, `depends_on`, volumes persistentes e `restart: unless-stopped`.

### Comandos na VM EC2 para ver e inspecionar os containers rodando

```bash
cd ~/basquete-3x3-app
docker compose ps
docker ps -a
docker stats --no-stream
docker compose logs --tail=50 backend
docker network inspect basquete-3x3-app_app-network
docker images
docker volume ls
```

---

## 4. GIT — Controle de Versão com 3+ Branches e GitHub (1,0 ponto)

- 3 branches principais: `develop`, `staging` e `master` em `https://github.com/AmorimRodrigoo/basquete-3x3-app`.

```bash
git branch -a
git remote -v
git log --oneline --graph --decorate --all -n 15
```

---

## 5. Nuvem AWS — Máquina de Produção (1,0 ponto)

- **EC2 (`t3.small`, Ubuntu 24.04 LTS)** + **Swap 2 GB** + **EBS `gp3`** + **Elastic IP** + **Security Group (`22`, `80`, `8080`, `8081`, `3000`)** + **Key Pair RSA (`.pem`)** + **AWS Budgets**.

```bash
lsb_release -a
free -h
df -h
curl -s http://checkip.amazonaws.com
sudo ss -tulpn
```

---

## 6. Pipeline CI/CD — Deploy Automático em `staging` e `master` (1,0 ponto)

- **`.github/workflows/deploy-staging.yml`** e **`.github/workflows/deploy-master.yml`**: usam `appleboy/ssh-action@v1.2.0` com Secrets (`AWS_HOST`, `AWS_USERNAME`, `AWS_SSH_KEY`) para executar `git fetch`, `git checkout`, `git pull` e `docker compose up -d --build` na EC2.

---

## 7. Monitoramento — Zabbix (Docker) e Grafana (2,0 pontos)

- **Zabbix Docker (`docker-compose.yml`)**: `zabbix-server-pgsql`, `zabbix-web-nginx-pgsql` (`:8081`) e `zabbix-agent` (imagem `zabbix/zabbix-agent2:alpine-7.0-latest` com `pid: host` e `/var/run/docker.sock:ro` para coletar CPU/RAM da EC2 e métricas individuais de cada container via template **`Docker by Zabbix agent 2`**).
- **Grafana (`:3000`)**: provisionamento como código em `monitoring/grafana/provisioning/` e dashboard em `monitoring/grafana/dashboards/basquete-3x3-overview.json` com **11 painéis**:
  - 4 painéis do **PostgreSQL** (equipes, cidades, gráfico por cidade e tabela).
  - 2 painéis do **Host AWS EC2 via Zabbix** (CPU % e Memória RAM %).
  - 5 painéis de **Containers Docker via Zabbix Agent 2** (containers rodando, parados, total, CPU % por container e Memória por container).

```bash
docker compose logs --tail=30 zabbix-server-pgsql zabbix-agent grafana
docker exec basquete-zabbix-agent zabbix_agent2 -t system.cpu.util
docker exec basquete-zabbix-agent zabbix_agent2 -t vm.memory.utilization
docker exec basquete-zabbix-agent zabbix_agent2 -t docker.info
docker stats --no-stream
```

---

## 8. Postman — Testes Automatizados e Documentação Pública (1,0 ponto)

- **`postman/basquete-3x3.postman_collection.json`**: 5 requisições com scripts `pm.test` validando `POST 201`, `GET 200`, `PUT 200`, `PUT 404` e `POST 400`, além de contrato JSON e captura dinâmica de `ultimaEquipeId`.
- **Documentação Pública:** `https://documenter.getpostman.com/view/60182914/2sBYPwZYgc` (linkada no `README.md`).
