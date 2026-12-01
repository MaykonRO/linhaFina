# Aplicação Linha Fina

Aplicação MVC acadêmica para gestão de clientes e ordens de serviço de uma barbearia. O Spring Boot serve as páginas Thymeleaf e os arquivos estáticos; não existe frontend separado.

## Módulos

- `LoginController`: formulário e conferência das credenciais.
- `MenuController`: dashboard, CRUD de clientes e CRUD de ordens de serviço.
- Models: `Usuario`, `Cliente` e `OrdemServico`.
- Services: validações simples e chamadas aos DAOs.
- DAOs: SQL explícito com `JdbcTemplate`.

## Configuração

Copie `.env.example` para `.env` e informe os valores locais. O `.env` é ignorado pelo Git. Em produção, use as variáveis do Render, sem arquivo de segredos.

`application.yaml` utiliza:

- `${PORT:8080}`;
- `${DB_HOST:localhost}`;
- `${DB_PORT:5432}`;
- `${DB_NAME:linhafina}`;
- `${DB_USER:linhafina}`;
- `${DB_PASSWORD:}`.

As tabelas são criadas por `schema-postgres.sql`, sem operações destrutivas. O administrador deve ser criado manualmente no banco, sem senha versionada; veja o README principal.

## Executar e testar

```bash
mvn spring-boot:run
mvn clean test
```

Acesse `http://localhost:8080/login`. O teste de contexto utiliza `linhafina_test` e o mesmo usuário configurado no `.env`.

## Rotas MVC

| Método | Rota | Finalidade |
|---|---|---|
| GET/POST | `/login` | Formulário e autenticação |
| GET | `/` | Dashboard |
| GET/POST | `/cliente` | Formulário e gravação de cliente |
| GET | `/clientes` | Listar clientes |
| POST | `/cliente/editar` | Carregar cliente |
| POST | `/cliente/excluir` | Excluir cliente sem OS |
| GET/POST | `/ordem` | Formulário e gravação de OS |
| GET | `/ordens` | Listar ordens |
| POST | `/ordem/editar` | Carregar OS |
| POST | `/ordem/excluir` | Excluir OS |

A senha fica em texto simples e não há sessão/autorização. Isso é uma limitação do exercício, não uma configuração de segurança para produção.
