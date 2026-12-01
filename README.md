# Vértice Motors — Loja de Carros

## Stack

- Frontend: Angular 21, TypeScript, HTML e CSS.
- Backend: Java 17, Spring Boot 3.5.7, Spring Data JPA, Spring Security, JWT e Maven.
- Banco de dados: MySQL.
- Microserviço de logs: Spring Boot e RabbitMQ.
- Testes: JUnit 5, Mockito, Spring Boot Test, MockMvc, H2 e Selenium (Python).
- Cobertura de código: JaCoCo.

## Pré-requisitos

JDK 17 ou 21, IntelliJ IDEA, Node.js 22.12+ (linha 22) ou 24, MySQL, RabbitMQ, Python 3.10+ e Google Chrome.

## Banco de dados

Inicie o MySQL e execute:

```sql
CREATE DATABASE IF NOT EXISTS loja_carros;
CREATE DATABASE IF NOT EXISTS loja_logs;
```

Configure `spring.datasource.username` e `spring.datasource.password` no `application.properties` de cada API, conforme o MySQL local.

## Backend — carros-api (8080)

1. Abra `carros-api` como projeto Maven no IntelliJ.
2. Gere uma chave JWT no PowerShell:

```powershell
$bytes = New-Object byte[] 32
$rng = [System.Security.Cryptography.RandomNumberGenerator]::Create()
$rng.GetBytes($bytes)
[Convert]::ToBase64String($bytes)
$rng.Dispose()
```

3. Em **Run > Edit Configurations > CarrosApplication > Environment variables**, configure `JWT_SECRET` com a chave gerada e `IMG_DIR` com o caminho absoluto da pasta `IMG` do projeto.
4. Configure a conexão com o RabbitMQ no `application.properties`.
5. Execute `CarrosApplication`.

API: http://localhost:8080

## Logs — logs-api (8081)

1. Abra `logs-api` como projeto Maven no IntelliJ.
2. Configure o host, porta, usuário, senha e virtual host do RabbitMQ no `application.properties` das duas APIs. Use a mesma fila em `app.rabbitmq.fila`.
3. Para ativar a mensageria completa, configure `spring.rabbitmq.listener.simple.auto-startup=true` nas duas APIs e mantenha `app.audit.enabled=true` no `carros-api`.
4. Com MySQL e RabbitMQ disponíveis, execute `LogsApplication`.

API: http://localhost:8081

## Frontend (4200)

No terminal da pasta `frontend`:

```bash
npm ci
npm start
```

Acesse http://localhost:4200.

## Testes de backend

No IntelliJ, abra `carros-api/src/test/java` e execute as classes com o botão direito > **Run**.

Unitários (18):
- `CarroServiceTest`
- `AuthServiceTest`
- `TestDriveServiceTest`

Integração (10):
- `TestDriveIntegrationTest`

Para executar todos pelo Maven no Windows, dentro de `carros-api`, com `JAVA_HOME` configurado:

```powershell
.\mvnw.cmd clean test
```

Cobertura: `carros-api/target/site/jacoco/index.html`.

## Testes de frontend — Selenium (7)

1. No IntelliJ, execute `E2eApplication`, em `carros-api/src/test/java`, para iniciar a API de teste na porta 18080.
2. Em um terminal na pasta `frontend`, execute:

```powershell
npm ci
npm run start:e2e
```

3. Em outro terminal na mesma pasta, execute:

```powershell
python -m pip install --user -r e2e/requirements.txt
npm run test:e2e
```

Frontend de teste: http://127.0.0.1:14200. O Chrome abrirá automaticamente para executar os cenários. As capturas ficam em `frontend/e2e/evidencias`.

Os testes não exigem MySQL, RabbitMQ, logs-api ou chave JWT manual. Os testes de integração e Selenium utilizam H2 em memória. Reinicie `E2eApplication` antes de repetir os testes Selenium para limpar os dados de teste.
