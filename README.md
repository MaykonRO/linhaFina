# Linha Fina

O Linha Fina é um sistema acadêmico para gestão de clientes e ordens de serviço de uma barbearia. As páginas são renderizadas pelo Spring Boot com Thymeleaf e os dados são armazenados no PostgreSQL.

## Objetivo

O projeto foi desenvolvido para praticar Java, Spring MVC, JDBC e PostgreSQL em uma aplicação web com formulários, validações e operações de cadastro, consulta, edição e exclusão.

## Funcionalidades

- Login com conferência das credenciais no banco.
- Cadastro, listagem, edição e exclusão de clientes.
- Cadastro, listagem, edição e exclusão de ordens de serviço.
- Associação das ordens aos clientes.
- Validação dos campos e das datas.
- Bloqueio da exclusão de clientes com ordens vinculadas.
- Filtros de clientes e ordens em JavaScript.

## Tecnologias

- Java 21, Maven e Spring Boot 4.1.2.
- Spring MVC, Thymeleaf e JDBC com `JdbcTemplate`.
- PostgreSQL.
- HTML, CSS e JavaScript.
- Docker e Render.

## Como executar

São necessários JDK 21, Maven 3.9 ou superior e PostgreSQL 16 ou superior.

Crie o usuário e os bancos de desenvolvimento e testes, substituindo a senha do exemplo:

```sql
CREATE ROLE linhafina LOGIN PASSWORD 'SUBSTITUA_POR_UMA_SENHA_LOCAL';
CREATE DATABASE linhafina OWNER linhafina;
CREATE DATABASE linhafina_test OWNER linhafina;
```

Copie `backend/.env.example` para `backend/.env` e preencha os dados do PostgreSQL. O arquivo `.env` é ignorado pelo Git e não deve ser publicado.

Crie um administrador local com uma senha própria:

```sql
INSERT INTO usuarios(nome, email, senha, papel, ativo)
VALUES ('Administrador', 'admin@exemplo.local', 'SUBSTITUA_POR_UMA_SENHA_LOCAL', 'DONO', TRUE)
ON CONFLICT (email) DO NOTHING;
```

Na primeira execução, `schema-postgres.sql` cria as tabelas e a sequência sem apagar dados.

Para iniciar a aplicação:

```powershell
cd backend
mvn spring-boot:run
```

Acesse `http://localhost:8080/login`. Para usar outra porta, altere `PORT` no `.env`.

No ambiente local já preparado com as ferramentas em `.tools`, `.\INICIAR.ps1` inicia o PostgreSQL e a aplicação.

## Testes

Com o banco `linhafina_test` configurado, execute:

```powershell
cd backend
mvn clean test
```

No ambiente local preparado, `.\TESTAR.ps1` executa o mesmo teste com as ferramentas de `.tools`.

Os testes E2E opcionais usam Node.js, `playwright-core`, `axe-core` e Edge. Com a aplicação em execução e `LF_E2E_ADMIN_EMAIL` e `LF_E2E_ADMIN_PASSWORD` configurados no `.env`:

```powershell
$env:LF_E2E_URL = "http://localhost:8080"
node tests/e2e/refatoracao-mvc.cjs
node tests/e2e/layout.cjs
```

Os testes E2E criam e removem registros próprios. Use somente o ambiente local.

## Publicação

O `Dockerfile` e o `render.yaml` contêm a configuração usada no Render. As credenciais do PostgreSQL são fornecidas pelo serviço e não ficam no Git.

A aplicação está disponível em <https://linha-fina-api.onrender.com/login>. No plano gratuito, o primeiro acesso após inatividade pode demorar.

## Observação

Este projeto tem finalidade acadêmica. A autenticação usa senha em texto simples e não possui controle de sessão ou proteção das demais rotas; portanto, não representa um modelo de segurança para produção.
