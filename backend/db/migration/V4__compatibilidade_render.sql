-- Use somente em bancos antigos com usuarios.senha_hash, após backup; não exclui dados.

BEGIN;

ALTER TABLE usuarios RENAME COLUMN senha_hash TO senha;

ALTER TABLE ordens_servico
    ALTER COLUMN id SET DEFAULT nextval('ordem_servico_seq');

SELECT setval('ordem_servico_seq',
              (SELECT GREATEST(COALESCE(MAX(id), 0) + 1, 1) FROM ordens_servico),
              false);

COMMIT;

-- Atualize a senha do administrador separadamente, sem gravá-la neste arquivo.
