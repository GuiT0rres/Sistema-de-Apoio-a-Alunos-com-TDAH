---
name: postgresql-boas-praticas
description: Boas práticas de PostgreSQL para este projeto. Use ao escrever ou revisar migrações Flyway, scripts DDL, consultas SQL, índices, triggers, views, permissões de contas e modelos de dados.
---

# Boas práticas de PostgreSQL

O projeto utiliza PostgreSQL com schema dedicado (`apoio`) e migrações versionadas via Flyway. Quando houver conflito, `docs/arquitetura.md` e o `ADR 0002` prevalecem sobre esta skill.

## Estilo e Nomes

- Use `snake_case` em letras minúsculas para schemas, tabelas, colunas, índices, triggers, functions e views.
- Use nomes no singular para tabelas (`usuario`, `responsavel`, `aluno`, `profissional`, `chamado_suporte`) e sufixos claros para objetos auxiliares:
  - Chaves primárias: `pk_<tabela>` (ou `id BIGSERIAL PRIMARY KEY`)
  - Chaves estrangeiras: `fk_<tabela>_<referencia>`
  - Restrições de domínio: `ck_<tabela>_<regra>`
  - Restrições de unicidade: `uq_<tabela>_<coluna>`
  - Índices: `idx_<tabela>_<colunas>`
  - Triggers e Functions: `trg_<tabela>_<momento>_<evento>` e `fn_<acao_descritiva>`
  - Views: `vw_<nome_descritivo>`
- Escreva palavras-chave SQL (`SELECT`, `CREATE TABLE`, `CONSTRAINT`, `REFERENCES`, `CHECK`, `WHERE`) em `MAIÚSCULAS` para facilitar a leitura.

## As 4 Integridades Relacionais (Obrigatório)

Toda tabela criada ou alterada deve garantir no nível do SGBD (`ADR 0002`):

1. **Integridade de Entidade:** Toda tabela deve possuir chave primária (`BIGSERIAL PRIMARY KEY`).
2. **Integridade Referencial:** Toda associação entre entidades deve usar `FOREIGN KEY ... REFERENCES ... ON DELETE RESTRICT`, impedindo registros órfãos.
3. **Integridade de Domínio:** Utilize tipos exatos (`SMALLINT`, `BOOLEAN`, `DATE`, `TIMESTAMP`, `CHAR(14)`, `VARCHAR`) acompanhados de `NOT NULL` e `CHECK` constraints para faixas e domínios fechados (ex.: `ano_escolar BETWEEN 5 AND 9`, códigos de `status`, `consentimento_lgpd_eca = TRUE`).
4. **Integridade de Chave / Unicidade:** Utilize `UNIQUE` em identificadores naturais críticos como `cpf` e `email` (`RS001`).

```sql
CREATE TABLE apoio.exemplo_entidade (
    id          BIGSERIAL PRIMARY KEY,
    aluno_id    BIGINT NOT NULL,
    status      SMALLINT NOT NULL DEFAULT 1,
    criado_em   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_exemplo_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT ck_exemplo_status CHECK (status IN (1, 2, 3, 4))
);
```

## Regras de Domínio e Política Sem Exclusão Física

- **Proibição de `DELETE`:** Nunca execute `DELETE` em tabelas de negócio (`ADR 0004`). Utilize inativação lógica atualizando a coluna `status`.
- **Ausência de Métricas (`RNF02`):** Nunca crie colunas, tabelas ou views que armazenem notas, pontuações de jogos, rankings ou indicadores de desempenho individual.
- **Imutabilidade de Auditoria:** A tabela `apoio.auditoria_historico` recebe apenas operações `INSERT`, preservando autor, entidade, ID do registro, operação e timestamp.

## Triggers e Functions (`PL/pgSQL`)

- Use triggers `BEFORE INSERT/UPDATE` para validar invariantes críticas que envolvam múltiplas tabelas (como bloquear a inativação de um responsável enquanto houver aluno ativo vinculado).
- Use triggers `AFTER INSERT/UPDATE` para registrar trilhas de auditoria automáticas de alterações sensíveis.
- Mantenha functions `PL/pgSQL` curtas, determinísticas e com mensagens de erro (`RAISE EXCEPTION`) claras citando a regra violada.

## Índices e Desempenho

- Crie índices compostos alinhados aos filtros de pesquisa especificados nos requisitos funcionais (ex.: `idx_aluno_nome_ano_status`, `idx_conteudo_foco_midia_status`, `idx_chamado_filtros`).
- Evite `SELECT *` em consultas da aplicação e em views; especifique explicitamente apenas as colunas necessárias.
- Analise consultas críticas de listagem e filtragem com `EXPLAIN (ANALYZE, BUFFERS)` antes de concluir alterações complexas.

## Views e Segurança de Dados (`RS002`, `RS003`, `RNF03`)

- Utilize `VIEW`s para expor consultas consolidadas sem incluir caminhos de arquivos privados (`laudo_psicologico_pdf`, `historico_escolar_pdf`, `relatorio_orientacao_pdf`) ou mensagens confidenciais de suporte.
- Nunca armazene senhas em texto puro; armazene apenas o hash (`senha_hash`).
- Nunca exponha dados clínicos ou pessoais sensíveis em mensagens de `RAISE NOTICE` ou logs de erro do banco.

## Contas, Privilégios e Migrações

- **Separação de Roles (`ADR 0002`):**
  - `app_tdah_owner`: proprietária do schema `apoio`, usada exclusivamente para executar migrações DDL via Flyway.
  - `app_tdah_user`: conta utilizada pela aplicação Java em tempo de execução, restrita a `SELECT`, `INSERT` e `UPDATE` (sem `DELETE` físico e sem permissão de DDL).
  - `app_tdah_readonly`: conta restrita a `SELECT` apenas nas views seguras autorizadas.
- Nunca altere migrações Flyway já aplicadas; crie sempre um novo arquivo versionado (`V<numero>__<descricao>.sql`).

## Antes de concluir

- [ ] A tabela possui as 4 integridades (PK, FK com `ON DELETE RESTRICT`, `CHECK`/`NOT NULL` e `UNIQUE` onde aplicável).
- [ ] Não há comandos `DELETE` nem concessão de `GRANT DELETE` para `app_tdah_user`.
- [ ] Não existem colunas de nota, pontuação ou ranking.
- [ ] Os filtros de pesquisa previstos no requisito possuem índices adequados.
- [ ] Nenhuma view expõe caminhos de laudos ou dados confidenciais.