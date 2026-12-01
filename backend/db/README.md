# Banco PostgreSQL

A aplicação executa `src/main/resources/schema-postgres.sql` na inicialização. O script cria as tabelas e a sequência quando elas não existem, sem apagar dados.

Para configurar os bancos de desenvolvimento e de testes e criar o administrador local, siga o README principal.

## Banco de testes

`mvn clean test` utiliza o banco `linhafina_test` e o usuário configurado em `backend/.env`.

## Compatibilidade com bancos antigos

O arquivo `migration/V4__compatibilidade_render.sql` serve somente para bancos antigos que ainda tenham a coluna `usuarios.senha_hash`. Ele não é executado automaticamente pela aplicação.

Faça um backup antes de usar o script e não o execute se a coluna `senha` já existir. A senha do administrador deve ser atualizada separadamente, sem ser gravada no arquivo SQL.

No Render, as credenciais são fornecidas pelo banco `linha-fina-db` por meio de `render.yaml` e não ficam no Git.
