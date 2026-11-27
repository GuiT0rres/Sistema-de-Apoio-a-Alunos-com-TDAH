# ADR 0002: Estrutura do Banco de Dados PostgreSQL (DDL, Integridades, Trigger, Índice, Permissões e View)

- **Status:** Aceito
- **Data:** 2026-11-27

## Contexto

Para atender aos requisitos funcionais (`RF001`–`RF010`), não funcionais (`RNF01`–`RNF05`) e de segurança (`RS001`–`RS004`), o banco de dados PostgreSQL deve assegurar:

- As **4 integridades relacionais**:
  1. **Integridade de Entidade:** Chaves primárias (`PRIMARY KEY`) em todas as tabelas.
  2. **Integridade Referencial:** Chaves estrangeiras (`FOREIGN KEY`) impedindo registros órfãos.
  3. **Integridade de Domínio:** Restrições `CHECK`, `NOT NULL` e tipos adequados (ex.: `ano_escolar BETWEEN 5 AND 9`, códigos de status válidos, ausência de notas/métricas).
  4. **Integridade de Chave / Unicidade:** Restrições `UNIQUE` para CPF e e-mails (RS001).
- **Trigger** para garantia automática de regras de negócio e auditoria no nível do banco.
- **Campos indexados** para otimização das pesquisas previstas nos requisitos.
- **Contas e permissões** segregadas pelo princípio do menor privilégio.
- **View** para consulta segura sem exposição de dados sensíveis ou laudos.

## Decisão

Implementar o esquema relacional abaixo no PostgreSQL:

```sql
-- ============================================================================
-- 1. CRIAÇÃO DE CONTAS E PERMISSÕES (PRINCÍPIO DO MENOR PRIVILÉGIO)
-- ============================================================================

-- Role proprietária do esquema (usada apenas em migrações/DDL)
CREATE ROLE app_tdah_owner NOLOGIN;

-- Conta da aplicação Java (acesso DML restrito, sem permissão de DROP/ALTER)
CREATE USER app_tdah_user WITH PASSWORD 'ALTERAR_SENHA_SEGURA_APP';

-- Conta somente leitura para auditoria/consulta institucional segura
CREATE USER app_tdah_readonly WITH PASSWORD 'ALTERAR_SENHA_SEGURA_RO';

CREATE SCHEMA IF NOT EXISTS apoio AUTHORIZATION app_tdah_owner;

-- ============================================================================
-- 2. CRIAÇÃO DAS TABELAS (DDL MANTENDO AS 4 INTEGRIDADES)
-- ============================================================================

-- Tabela base de autenticação e controle de perfil (RS004)
CREATE TABLE apoio.usuario (
    id              BIGSERIAL PRIMARY KEY,                          -- Integridade de Entidade
    email           VARCHAR(180) NOT NULL UNIQUE,                   -- Integridade de Unicidade e Domínio
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(30) NOT NULL,
    status          SMALLINT NOT NULL DEFAULT 1,
    criado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('PAIS', 'CRIANCA', 'EQUIPE_MULTIDISCIPLINAR', 'ADMIN')),
    CONSTRAINT ck_usuario_status CHECK (status IN (1, 2, 3, 4))     -- 1:Pendente, 2:Ativo, 3:Suspenso, 4:Cancelado
);

-- RF002: Perfil Pais / Responsável Legal
CREATE TABLE apoio.responsavel (
    id                      BIGSERIAL PRIMARY KEY,
    usuario_id              BIGINT NOT NULL UNIQUE,
    cpf                     CHAR(14) NOT NULL UNIQUE,               -- RS001: Identificação única
    nome_completo           VARCHAR(150) NOT NULL,
    contato                 VARCHAR(15) NOT NULL,
    cep                     CHAR(9) NOT NULL,
    logradouro              VARCHAR(150) NOT NULL,
    numero                  VARCHAR(20) NOT NULL,
    bairro                  VARCHAR(100) NOT NULL,
    municipio               VARCHAR(100) NOT NULL,
    uf                      CHAR(2) NOT NULL,
    consentimento_lgpd_eca  BOOLEAN NOT NULL,                       -- RNF03: Consentimento explícito obrigatório
    status                  SMALLINT NOT NULL DEFAULT 1,
    CONSTRAINT fk_responsavel_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_responsavel_cpf_formato CHECK (cpf ~ '^\d{3}\.\d{3}\.\d{3}-\d{2}$'),
    CONSTRAINT ck_responsavel_consentimento CHECK (consentimento_lgpd_eca = TRUE),
    CONSTRAINT ck_responsavel_status CHECK (status IN (1, 2, 3, 4))
);

-- RF001: Perfil Criança / Aluno
CREATE TABLE apoio.aluno (
    id                                  BIGSERIAL PRIMARY KEY,
    usuario_id                          BIGINT NOT NULL UNIQUE,
    responsavel_id                      BIGINT NOT NULL,            -- Vínculo obrigatório com Pais
    nome                                VARCHAR(150) NOT NULL,
    data_nascimento                     DATE NOT NULL,
    ano_escolar                         SMALLINT NOT NULL,
    email_responsavel                   VARCHAR(180) NOT NULL,
    historico_escolar_path              VARCHAR(255),
    laudo_psicologico_path              VARCHAR(255),
    relatorio_orientacao_path           VARCHAR(255),
    status                              SMALLINT NOT NULL DEFAULT 1,
    CONSTRAINT fk_aluno_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_aluno_responsavel FOREIGN KEY (responsavel_id) REFERENCES apoio.responsavel(id) ON DELETE RESTRICT,
    CONSTRAINT ck_aluno_ano_escolar CHECK (ano_escolar BETWEEN 5 AND 9), -- Domínio: 5º ao 9º ano
    CONSTRAINT ck_aluno_status CHECK (status IN (1, 2, 3, 4))
);

-- RF003: Perfil Equipe Multidisciplinar
CREATE TABLE apoio.profissional (
    id                      BIGSERIAL PRIMARY KEY,
    usuario_id              BIGINT NOT NULL UNIQUE,
    nome_completo           VARCHAR(150) NOT NULL,
    cpf                     CHAR(14) NOT NULL UNIQUE,               -- RS001
    email_profissional      VARCHAR(180) NOT NULL UNIQUE,
    registro_profissional   VARCHAR(40) NOT NULL UNIQUE,            -- Ex: CRP, CRM
    especialidade           SMALLINT NOT NULL,                      -- 1:Psicólogo, 2:Pediatra, 3:Outros
    contato                 VARCHAR(15) NOT NULL,
    status                  SMALLINT NOT NULL DEFAULT 1,
    CONSTRAINT fk_profissional_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_profissional_cpf_formato CHECK (cpf ~ '^\d{3}\.\d{3}\.\d{3}-\d{2}$'),
    CONSTRAINT ck_profissional_especialidade CHECK (especialidade IN (1, 2, 3)),
    CONSTRAINT ck_profissional_status CHECK (status IN (1, 2, 3, 4))
);

-- RF004: Submissão e Análise Probatória de Documentos
CREATE TABLE apoio.validacao_documental (
    id                          BIGSERIAL PRIMARY KEY,
    aluno_id                    BIGINT NOT NULL UNIQUE,
    profissional_validador_id   BIGINT,
    historico_escolar_pdf       VARCHAR(255) NOT NULL,
    laudo_psicologico_pdf       VARCHAR(255) NOT NULL,
    relatorio_orientacao_pdf    VARCHAR(255) NOT NULL,
    data_submissao              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    etapa_documental            VARCHAR(20) NOT NULL DEFAULT 'EM_ANALISE',
    parecer_validacao           TEXT,
    aprovado                    BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_validacao_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_validacao_prof FOREIGN KEY (profissional_validador_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_validacao_etapa CHECK (etapa_documental IN ('PENDENTE', 'EM_ANALISE', 'APROVADO', 'REJEITADO'))
);

-- RF005: Conteúdos Didáticos Adaptados (Sem colunas de nota/pontuação - RNF02)
CREATE TABLE apoio.conteudo_adaptado (
    id                              BIGSERIAL PRIMARY KEY,
    titulo                          VARCHAR(200) NOT NULL,
    tipo_midia                      SMALLINT NOT NULL,              -- 1:Vídeo, 2:PDF, 3:Jogo Educativo
    foco_conteudo                   SMALLINT NOT NULL,              -- 1:TDAH, 2:Discalculia, 3:Geral
    recurso_reproducao              VARCHAR(255) NOT NULL,
    componente_assistivo_vinculado  VARCHAR(100),
    status                          SMALLINT NOT NULL DEFAULT 1,    -- 1:Ativo, 2:Inativo
    CONSTRAINT ck_conteudo_tipo_midia CHECK (tipo_midia IN (1, 2, 3)),
    CONSTRAINT ck_conteudo_foco CHECK (foco_conteudo IN (1, 2, 3)),
    CONSTRAINT ck_conteudo_status CHECK (status IN (1, 2))
);

-- RF006: Tecnologias Assistivas
CREATE TABLE apoio.preferencia_assistiva (
    id                          BIGSERIAL PRIMARY KEY,
    aluno_id                    BIGINT NOT NULL UNIQUE,
    alto_contraste              BOOLEAN NOT NULL DEFAULT FALSE,
    fonte_espacamento           SMALLINT NOT NULL DEFAULT 1,
    leitor_texto_voz            BOOLEAN NOT NULL DEFAULT FALSE,
    suporte_visual_calculadora  BOOLEAN NOT NULL DEFAULT FALSE,
    atualizado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assistiva_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT ck_assistiva_fonte CHECK (fonte_espacamento BETWEEN 1 AND 3)
);

-- RF007: Canal de Suporte Confidencial
CREATE TABLE apoio.chamado_suporte (
    id                          BIGSERIAL PRIMARY KEY,
    remetente_usuario_id        BIGINT NOT NULL,
    aluno_id                    BIGINT NOT NULL,
    especialidade_alvo          SMALLINT NOT NULL,                  -- 1:Psicologia, 2:Pediatria, 3:Outros
    profissional_designado_id   BIGINT,
    assunto                     VARCHAR(200) NOT NULL,
    status                      SMALLINT NOT NULL DEFAULT 1,        -- 1:Aberto, 2:Em Atendimento, 3:Concluído
    criado_em                   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chamado_remetente FOREIGN KEY (remetente_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_chamado_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_chamado_prof FOREIGN KEY (profissional_designado_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_chamado_especialidade CHECK (especialidade_alvo IN (1, 2, 3)),
    CONSTRAINT ck_chamado_status CHECK (status IN (1, 2, 3))
);

CREATE TABLE apoio.mensagem_suporte (
    id                  BIGSERIAL PRIMARY KEY,
    chamado_id          BIGINT NOT NULL,
    autor_usuario_id    BIGINT NOT NULL,
    mensagem            TEXT NOT NULL,
    ficheiro_anexo      VARCHAR(255),
    criado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_msg_chamado FOREIGN KEY (chamado_id) REFERENCES apoio.chamado_suporte(id) ON DELETE RESTRICT,
    CONSTRAINT fk_msg_autor FOREIGN KEY (autor_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT
);

-- RF008: Agendamento de Sessões Virtuais
CREATE TABLE apoio.agendamento_sessao (
    id                      BIGSERIAL PRIMARY KEY,
    solicitante_usuario_id  BIGINT NOT NULL,
    aluno_id                BIGINT NOT NULL,
    profissional_id         BIGINT NOT NULL,
    data_hora_sessao        TIMESTAMP NOT NULL,
    link_sala_virtual       VARCHAR(255) NOT NULL,
    status                  SMALLINT NOT NULL DEFAULT 1,            -- 1:Solicitado, 2:Confirmado, 3:Realizado, 4:Cancelado
    CONSTRAINT fk_agendamento_solicitante FOREIGN KEY (solicitante_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_agendamento_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_agendamento_prof FOREIGN KEY (profissional_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_agendamento_status CHECK (status IN (1, 2, 3, 4))
);

-- RF009: Notificações Adaptadas
CREATE TABLE apoio.notificacao (
    id                      BIGSERIAL PRIMARY KEY,
    destinatario_usuario_id BIGINT NOT NULL,
    categoria               SMALLINT NOT NULL,                      -- 1:Novo Conteúdo, 2:Resposta Suporte, 3:Lembrete Agendamento
    titulo                  VARCHAR(140) NOT NULL,
    mensagem_curta          VARCHAR(280) NOT NULL,
    status_leitura          BOOLEAN NOT NULL DEFAULT FALSE,         -- FALSE:Não Lida, TRUE:Lida
    ocultada                BOOLEAN NOT NULL DEFAULT FALSE,
    enviado_em              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notificacao_dest FOREIGN KEY (destinatario_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_notificacao_categoria CHECK (categoria IN (1, 2, 3))
);

-- RF010: Central de Guias e Orientações para Pais
CREATE TABLE apoio.guia_orientativo (
    id                  BIGSERIAL PRIMARY KEY,
    titulo              VARCHAR(200) NOT NULL,
    categoria_tema      SMALLINT NOT NULL,                          -- 1:Rotina TDAH, 2:Discalculia no Lar, 3:Direitos e Acessibilidade
    conteudo_textual    TEXT NOT NULL,
    ficheiro_anexo      VARCHAR(255),
    autor_prof_id       BIGINT NOT NULL,
    status_publicacao   SMALLINT NOT NULL DEFAULT 1,                -- 1:Rascunho, 2:Publicado, 3:Arquivado
    atualizado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_guia_autor FOREIGN KEY (autor_prof_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_guia_categoria CHECK (categoria_tema IN (1, 2, 3)),
    CONSTRAINT ck_guia_status CHECK (status_publicacao IN (1, 2, 3))
);

-- Tabela de Auditoria Imutável (Histórico exigido em RF001, RF002, RF003, RF005, RF007, RF008)
CREATE TABLE apoio.auditoria_historico (
    id                  BIGSERIAL PRIMARY KEY,
    entidade            VARCHAR(60) NOT NULL,
    registro_id         BIGINT NOT NULL,
    operacao            VARCHAR(30) NOT NULL,
    descricao           TEXT NOT NULL,
    autor_usuario_id    BIGINT,
    ocorrido_em         TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_auditoria_usuario FOREIGN KEY (autor_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT
);

-- ============================================================================
-- 3. CRIAÇÃO DE CAMPOS INDEXADOS (OTIMIZAÇÃO DE CONSULTAS E FILTROS)
-- ============================================================================

CREATE INDEX idx_aluno_nome_ano_status ON apoio.aluno (nome, ano_escolar, status);
CREATE INDEX idx_responsavel_nome ON apoio.responsavel (nome_completo);
CREATE INDEX idx_profissional_especialidade_status ON apoio.profissional (especialidade, status);
CREATE INDEX idx_conteudo_foco_midia_status ON apoio.conteudo_adaptado (foco_conteudo, tipo_midia, status);
CREATE INDEX idx_chamado_filtros ON apoio.chamado_suporte (status, especialidade_alvo, aluno_id, criado_em);
CREATE INDEX idx_agendamento_filtros ON apoio.agendamento_sessao (profissional_id, aluno_id, data_hora_sessao, status);
CREATE INDEX idx_notificacao_painel ON apoio.notificacao (destinatario_usuario_id, ocultada, status_leitura);

-- ============================================================================
-- 4. CRIAÇÃO DE TRIGGER NO BANCO
-- ============================================================================
-- Garante no banco de dados as regras de negócio de RF002 e RF001:
-- (a) Impede inativação de Responsável se houver Aluno com status Ativo (2).
-- (b) Registra automaticamente na auditoria qualquer alteração de status ou dados do Aluno.

CREATE OR REPLACE FUNCTION apoio.fn_validar_inativacao_responsavel()
RETURNS TRIGGER AS $$
BEGIN
    IF NEW.status <> 2 AND OLD.status = 2 THEN
        IF EXISTS (
            SELECT 1 FROM apoio.aluno
            WHERE responsavel_id = NEW.id AND status = 2
        ) THEN
            RAISE EXCEPTION 'Não é permitido inativar o responsável ID % enquanto houver aluno ativo vinculado (RF002).', NEW.id;
        END IF;
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_responsavel_antes_update
BEFORE UPDATE ON apoio.responsavel
FOR EACH ROW
EXECUTE FUNCTION apoio.fn_validar_inativacao_responsavel();

CREATE OR REPLACE FUNCTION apoio.fn_auditar_alteracao_aluno()
RETURNS TRIGGER AS $$
BEGIN
    INSERT INTO apoio.auditoria_historico (entidade, registro_id, operacao, descricao, autor_usuario_id, ocorrido_em)
    VALUES (
        'ALUNO',
        NEW.id,
        'UPDATE',
        FORMAT('Alteração no aluno ID %s: status anterior=%s, novo status=%s, ano_escolar=%s', NEW.id, OLD.status, NEW.status, NEW.ano_escolar),
        NEW.usuario_id,
        CURRENT_TIMESTAMP
    );
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER trg_aluno_depois_update
AFTER UPDATE ON apoio.aluno
FOR EACH ROW
EXECUTE FUNCTION apoio.fn_auditar_alteracao_aluno();

-- ============================================================================
-- 5. CRIAÇÃO DE VIEW (CONSULTA SEGURA SEM EXPOSIÇÃO DE LAUDOS/DADOS SENSÍVEIS)
-- ============================================================================

CREATE OR REPLACE VIEW apoio.vw_painel_alunos_equipe AS
SELECT
    a.id AS aluno_id,
    a.nome AS aluno_nome,
    a.ano_escolar,
    a.status AS aluno_status,
    r.id AS responsavel_id,
    r.nome_completo AS responsavel_nome,
    r.email AS responsavel_email,
    v.etapa_documental,
    v.data_submissao,
    v.aprovado
FROM apoio.aluno a
INNER JOIN apoio.responsavel r ON r.id = a.responsavel_id
LEFT JOIN apoio.validacao_documental v ON v.aluno_id = a.id;

-- ============================================================================
-- 6. APLICAÇÃO DAS PERMISSÕES ÀS CONTAS
-- ============================================================================

REVOKE ALL ON SCHEMA public FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA apoio FROM PUBLIC;

-- Permissões da conta da aplicação Java (apenas SELECT, INSERT, UPDATE - sem DELETE físico)
GRANT USAGE ON SCHEMA apoio TO app_tdah_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA apoio TO app_tdah_user;
GRANT SELECT ON apoio.vw_painel_alunos_equipe TO app_tdah_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA apoio TO app_tdah_user;

-- Permissões da conta somente leitura (acesso restrito à View segura)
GRANT USAGE ON SCHEMA apoio TO app_tdah_readonly;
GRANT SELECT ON apoio.vw_painel_alunos_equipe TO app_tdah_readonly;
```

## Consequências

- **Positivas:** Todas as 4 integridades (entidade, referencial, domínio e unicidade) são garantidas no próprio SGBD; a ausência de `GRANT DELETE` na conta `app_tdah_user` reforça no nível de banco a política de não exclusão física; triggers protegem invariantes críticos mesmo fora da camada Java.
- **Negativas:** Alterações estruturais futuras exigem migrações versionadas via Flyway executadas pela role proprietária (`app_tdah_owner`).
