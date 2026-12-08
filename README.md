# Vértice Motors

Projeto final da disciplina de Desenvolvimento Web para a Nuvem. Sistema de uma loja de veículos com catálogo, cadastro de usuários, autenticação, agendamento de test drives, gerenciamento de veículos e registro de logs.

## Tecnologias

- Java 17, Spring Boot e Maven
- Angular e TypeScript
- MySQL e RabbitMQ
- Spring Security, JWT e BCrypt
- JUnit, Mockito, JaCoCo e Selenium

## Requisitos

- JDK 17 ou superior
- IntelliJ IDEA
- MySQL e RabbitMQ em execução local
- Node.js 22.12 ou superior da linha 22 e npm

## 1. Banco de dados

Crie o banco no MySQL:

```sql
CREATE DATABASE IF NOT EXISTS giulio;
```

As tabelas são criadas automaticamente pelo Hibernate ao iniciar as APIs.

## 2. Configuração das APIs

Abra `carros-api` e `logs-api` no IntelliJ como projetos Maven. Em **Run > Edit Configurations > Environment variables**, configure as variáveis abaixo nos dois serviços de acordo com as credenciais locais:

| Variável | Valor local de exemplo |
| --- | --- |
| `DB_USERNAME` | `root` |
| `DB_PASSWORD` | Senha do seu MySQL |
| `RABBITMQ_HOST` | `localhost` |
| `RABBITMQ_USERNAME` | `guest` |
| `RABBITMQ_PASSWORD` | `guest` (padrão local, se mantido) |
| `JWT_SECRET` | Chave Base64 gerada localmente |

O nome padrão do banco é `giulio` e a fila padrão do RabbitMQ é `giulio`. Mantenha os mesmos nomes de filas e a mesma chave JWT nos dois módulos.

Para gerar a chave JWT, execute no PowerShell:

```powershell
$bytes = New-Object byte[] 32; [System.Security.Cryptography.RandomNumberGenerator]::Create().GetBytes($bytes); [Convert]::ToBase64String($bytes)
```

Copie o resultado para a variável `JWT_SECRET` de ambos os serviços. Não publique senhas nem chaves secretas no repositório.

## 3. Executar o backend

No IntelliJ, execute as classes principais:

- `CarrosApplication.java` — http://localhost:8080
- `LogsApplication.java` — http://localhost:8081

Mantenha os dois serviços em execução.

## 4. Executar o frontend

Abra o terminal na pasta `frontend` e execute:

```bash
npm ci
npm start
```

Acesse http://localhost:4200. O proxy do Angular encaminha as requisições para a API de carros.

## 5. Usuário administrador

Cadastre um usuário pela interface. Para promover essa conta a administrador no ambiente local, execute no MySQL (substitua o e-mail pelo e-mail cadastrado):

```sql
USE giulio;
UPDATE usuario SET perfil = 'ADMIN' WHERE email = 'email-da-conta';
```

Faça login novamente após alterar o perfil.

## 6. Testes

Para executar os testes unitários e de integração, abra cada API no IntelliJ, clique com o botão direito em `src/test/java` e selecione **Run 'All Tests'**. Para verificar a cobertura, utilize **Run 'All Tests' with Coverage**.

Para gerar o relatório JaCoCo, execute a fase `test` pelo Maven. O relatório estará em `target/site/jacoco/index.html`.

Para os testes Selenium, execute `E2eApplication.java` no módulo `carros-api`. Na pasta `frontend`, inicie `npm run start:e2e` e, em outro terminal na mesma pasta, execute:

```bash
python -m pip install -r e2e/requirements.txt
npm run test:e2e
```

Os testes Selenium requerem Python e Chrome/Chromium.
