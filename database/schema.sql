-- ============================================================================
-- CESMAC — Apoio à aprendizagem (TDAH e Discalculia)
-- Modelagem e DDL PostgreSQL alinhada a ADR 0002, ADR 0003, ADR 0004 e Specs 0001–0005
-- ============================================================================

-- ============================================================================
-- 1. CONTAS, ROLES E SCHEMA DEDICADO (PRINCÍPIO DO MENOR PRIVILÉGIO)
-- ============================================================================

DO $$
BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'app_tdah_owner') THEN
        CREATE ROLE app_tdah_owner NOLOGIN;
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'app_tdah_user') THEN
        CREATE USER app_tdah_user WITH PASSWORD 'ALTERAR_SENHA_SEGURA_APP';
    END IF;

    IF NOT EXISTS (SELECT 1 FROM pg_roles WHERE rolname = 'app_tdah_readonly') THEN
        CREATE USER app_tdah_readonly WITH PASSWORD 'ALTERAR_SENHA_SEGURA_RO';
    END IF;
END
$$;

CREATE SCHEMA IF NOT EXISTS apoio AUTHORIZATION app_tdah_owner;

-- ============================================================================
-- 2. FUNÇÃO AUXILIAR DE AUDITORIA DE TIMESTAMPS (updated_at / atualizado_em)
-- ============================================================================

CREATE OR REPLACE FUNCTION apoio.fn_atualizar_timestamp()
RETURNS TRIGGER AS $$
BEGIN
    NEW.atualizado_em = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- 3. TABELAS NORMALIZADAS (4 INTEGRIDADES RELACIONAIS: PK, FK RESTRICT, CHECK, UNIQUE)
-- ============================================================================

-- Tabela base de autenticação e controle de acesso baseado em perfis (RS004)
CREATE TABLE apoio.usuario (
    id              BIGSERIAL PRIMARY KEY,
    email           VARCHAR(180) NOT NULL,
    senha_hash      VARCHAR(255) NOT NULL,
    perfil          VARCHAR(30) NOT NULL,
    status          SMALLINT NOT NULL DEFAULT 1, -- 1:Pendente de Aprovação, 2:Ativo, 3:Suspenso, 4:Cancelado
    criado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_usuario_email UNIQUE (email),
    CONSTRAINT ck_usuario_perfil CHECK (perfil IN ('PAIS', 'CRIANCA', 'EQUIPE_MULTIDISCIPLINAR', 'ADMIN')),
    CONSTRAINT ck_usuario_status CHECK (status IN (1, 2, 3, 4))
);

-- RF002: Perfil Pais / Responsável Legal (cadastro-responsavel.html)
CREATE TABLE apoio.responsavel (
    id                      BIGSERIAL PRIMARY KEY,
    usuario_id              BIGINT NOT NULL,
    cpf                     CHAR(14) NOT NULL,
    nome_completo           VARCHAR(160) NOT NULL,
    contato                 VARCHAR(15) NOT NULL,
    cep                     CHAR(9) NOT NULL,
    logradouro              VARCHAR(160) NOT NULL,
    numero                  VARCHAR(20) NOT NULL,
    bairro                  VARCHAR(100) NOT NULL,
    municipio               VARCHAR(100) NOT NULL,
    uf                      CHAR(2) NOT NULL,
    consentimento_lgpd_eca  BOOLEAN NOT NULL,
    status                  SMALLINT NOT NULL DEFAULT 1, -- 1:Pendente, 2:Ativo, 3:Suspenso, 4:Cancelado
    criado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_responsavel_usuario UNIQUE (usuario_id),
    CONSTRAINT uq_responsavel_cpf UNIQUE (cpf),
    CONSTRAINT fk_responsavel_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_responsavel_cpf_formato CHECK (cpf ~ '^\d{3}\.\d{3}\.\d{3}-\d{2}$'),
    CONSTRAINT ck_responsavel_cep_formato CHECK (cep ~ '^\d{5}-\d{3}$'),
    CONSTRAINT ck_responsavel_uf_formato CHECK (uf ~ '^[A-Z]{2}$'),
    CONSTRAINT ck_responsavel_consentimento CHECK (consentimento_lgpd_eca = TRUE),
    CONSTRAINT ck_responsavel_status CHECK (status IN (1, 2, 3, 4))
);

-- RF001: Perfil Criança / Aluno e vínculo familiar obrigatório (cadastro-aluno.html)
-- Diretriz RNF02: nenhuma coluna de nota, pontuação ou ranking individual.
CREATE TABLE apoio.aluno (
    id                  BIGSERIAL PRIMARY KEY,
    usuario_id          BIGINT NOT NULL,
    responsavel_id      BIGINT NOT NULL,
    nome                VARCHAR(160) NOT NULL,
    data_nascimento     DATE NOT NULL,
    ano_escolar         SMALLINT NOT NULL,
    condicao_apoio      VARCHAR(20) NOT NULL DEFAULT 'NAO_INFORMADO',
    email_responsavel   VARCHAR(180) NOT NULL,
    status              SMALLINT NOT NULL DEFAULT 1, -- 1:Pendente, 2:Ativo, 3:Suspenso, 4:Cancelado
    criado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_aluno_usuario UNIQUE (usuario_id),
    CONSTRAINT fk_aluno_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_aluno_responsavel FOREIGN KEY (responsavel_id) REFERENCES apoio.responsavel(id) ON DELETE RESTRICT,
    CONSTRAINT ck_aluno_ano_escolar CHECK (ano_escolar BETWEEN 5 AND 9),
    CONSTRAINT ck_aluno_condicao CHECK (condicao_apoio IN ('TDAH', 'DISCALCULIA', 'AMBOS', 'NAO_INFORMADO')),
    CONSTRAINT ck_aluno_status CHECK (status IN (1, 2, 3, 4))
);

-- RF003: Perfil Equipe Multidisciplinar (cadastro-profissional.html)
CREATE TABLE apoio.profissional (
    id                      BIGSERIAL PRIMARY KEY,
    usuario_id              BIGINT NOT NULL,
    nome_completo           VARCHAR(160) NOT NULL,
    cpf                     CHAR(14) NOT NULL,
    email_profissional      VARCHAR(180) NOT NULL,
    conselho_uf             VARCHAR(30) NOT NULL,
    registro_profissional   VARCHAR(40) NOT NULL,
    especialidade           SMALLINT NOT NULL, -- 1:Psicólogo, 2:Pediatra, 3:Outros Especialistas
    contato                 VARCHAR(15) NOT NULL,
    declaracao_veracidade   BOOLEAN NOT NULL,
    status                  SMALLINT NOT NULL DEFAULT 1, -- 1:Pendente, 2:Ativo, 3:Suspenso, 4:Cancelado
    criado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_profissional_usuario UNIQUE (usuario_id),
    CONSTRAINT uq_profissional_cpf UNIQUE (cpf),
    CONSTRAINT uq_profissional_email UNIQUE (email_profissional),
    CONSTRAINT uq_profissional_registro UNIQUE (registro_profissional),
    CONSTRAINT fk_profissional_usuario FOREIGN KEY (usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_profissional_cpf_formato CHECK (cpf ~ '^\d{3}\.\d{3}\.\d{3}-\d{2}$'),
    CONSTRAINT ck_profissional_especialidade CHECK (especialidade IN (1, 2, 3)),
    CONSTRAINT ck_profissional_veracidade CHECK (declaracao_veracidade = TRUE),
    CONSTRAINT ck_profissional_status CHECK (status IN (1, 2, 3, 4))
);

-- RF004 / ADR 0003: Custódia privada dos 3 documentos probatórios e etapa documental
-- Caminhos lógicos privados (UUID), nunca URLs públicas estáticas (RS002).
CREATE TABLE apoio.validacao_documental (
    id                          BIGSERIAL PRIMARY KEY,
    aluno_id                    BIGINT NOT NULL,
    profissional_validador_id   BIGINT,
    historico_escolar_path      VARCHAR(255),
    laudo_psicologico_path      VARCHAR(255),
    relatorio_orientacao_path   VARCHAR(255),
    documentos_enviados         SMALLINT NOT NULL DEFAULT 0,
    etapa_documental            VARCHAR(25) NOT NULL DEFAULT 'AGUARDANDO_DOCUMENTOS',
    data_submissao              TIMESTAMP,
    parecer_validacao           TEXT,
    aprovado                    BOOLEAN NOT NULL DEFAULT FALSE,
    bloqueado_edicao            BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em                   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_validacao_aluno UNIQUE (aluno_id),
    CONSTRAINT fk_validacao_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_validacao_profissional FOREIGN KEY (profissional_validador_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_validacao_qtd_docs CHECK (documentos_enviados BETWEEN 0 AND 3),
    CONSTRAINT ck_validacao_etapa CHECK (
        etapa_documental IN ('AGUARDANDO_DOCUMENTOS', 'PENDENTE', 'EM_ANALISE', 'APROVADO', 'REJEITADO', 'REAVALIACAO')
    )
);

-- RF004: Histórico normalizado de pareceres e decisões da equipe (equipe-analise-cadastro.html)
CREATE TABLE apoio.parecer_validacao_historico (
    id              BIGSERIAL PRIMARY KEY,
    validacao_id    BIGINT NOT NULL,
    profissional_id BIGINT NOT NULL,
    decisao         VARCHAR(20) NOT NULL,
    parecer_texto   TEXT NOT NULL,
    criado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_parecer_validacao FOREIGN KEY (validacao_id) REFERENCES apoio.validacao_documental(id) ON DELETE RESTRICT,
    CONSTRAINT fk_parecer_profissional FOREIGN KEY (profissional_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_parecer_decisao CHECK (decisao IN ('APROVADO', 'REJEITADO', 'REAVALIACAO'))
);

-- RF005: Catálogo de Conteúdos Didáticos Adaptados (sem métricas/notas - RNF02)
CREATE TABLE apoio.conteudo_adaptado (
    id                              BIGSERIAL PRIMARY KEY,
    titulo                          VARCHAR(200) NOT NULL,
    tipo_midia                      SMALLINT NOT NULL, -- 1:Vídeo, 2:PDF, 3:Jogo Educativo
    foco_conteudo                   SMALLINT NOT NULL, -- 1:TDAH, 2:Discalculia, 3:Geral
    recurso_reproducao              VARCHAR(255) NOT NULL,
    componente_assistivo_vinculado  VARCHAR(100),
    status                          SMALLINT NOT NULL DEFAULT 1, -- 1:Ativo, 2:Inativo
    criado_em                       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em                   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT ck_conteudo_tipo_midia CHECK (tipo_midia IN (1, 2, 3)),
    CONSTRAINT ck_conteudo_foco CHECK (foco_conteudo IN (1, 2, 3)),
    CONSTRAINT ck_conteudo_status CHECK (status IN (1, 2))
);

-- RF006: Preferências Individuais de Tecnologias Assistivas
CREATE TABLE apoio.preferencia_assistiva (
    id                          BIGSERIAL PRIMARY KEY,
    aluno_id                    BIGINT NOT NULL,
    alto_contraste              BOOLEAN NOT NULL DEFAULT FALSE,
    fonte_espacamento           SMALLINT NOT NULL DEFAULT 1, -- 1:Padrão, 2:Grande, 3:Maior
    leitor_texto_voz            BOOLEAN NOT NULL DEFAULT FALSE,
    suporte_visual_calculadora  BOOLEAN NOT NULL DEFAULT FALSE,
    criado_em                   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_assistiva_aluno UNIQUE (aluno_id),
    CONSTRAINT fk_assistiva_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT ck_assistiva_fonte CHECK (fonte_espacamento BETWEEN 1 AND 3)
);

-- RF007 / RS003: Atendimentos — Canal de Suporte Confidencial
CREATE TABLE apoio.chamado_suporte (
    id                          BIGSERIAL PRIMARY KEY,
    remetente_usuario_id        BIGINT NOT NULL,
    aluno_id                    BIGINT NOT NULL,
    especialidade_alvo          SMALLINT NOT NULL, -- 1:Psicologia, 2:Pediatria, 3:Outros Especialistas
    profissional_designado_id   BIGINT,
    assunto                     VARCHAR(200) NOT NULL,
    status                      SMALLINT NOT NULL DEFAULT 1, -- 1:Aberto, 2:Em Atendimento, 3:Concluído
    criado_em                   TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_chamado_remetente FOREIGN KEY (remetente_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_chamado_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_chamado_profissional FOREIGN KEY (profissional_designado_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_chamado_especialidade CHECK (especialidade_alvo IN (1, 2, 3)),
    CONSTRAINT ck_chamado_status CHECK (status IN (1, 2, 3))
);

CREATE TABLE apoio.mensagem_suporte (
    id                  BIGSERIAL PRIMARY KEY,
    chamado_id          BIGINT NOT NULL,
    autor_usuario_id    BIGINT NOT NULL,
    mensagem            TEXT NOT NULL,
    ficheiro_anexo_path VARCHAR(255), -- Caminho privado autenticado (RS002 / RS003)
    criado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_mensagem_chamado FOREIGN KEY (chamado_id) REFERENCES apoio.chamado_suporte(id) ON DELETE RESTRICT,
    CONSTRAINT fk_mensagem_autor FOREIGN KEY (autor_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT
);

-- RF008 / RS003 / RNF02: Agendamentos de Sessões Virtuais Orientativas
CREATE TABLE apoio.agendamento_sessao (
    id                      BIGSERIAL PRIMARY KEY,
    solicitante_usuario_id  BIGINT NOT NULL,
    aluno_id                BIGINT NOT NULL,
    profissional_id         BIGINT NOT NULL,
    data_hora_sessao        TIMESTAMP NOT NULL,
    link_sala_virtual       VARCHAR(255) NOT NULL,
    status                  SMALLINT NOT NULL DEFAULT 1, -- 1:Solicitado, 2:Confirmado, 3:Realizado, 4:Cancelado
    criado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_agendamento_solicitante FOREIGN KEY (solicitante_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT fk_agendamento_aluno FOREIGN KEY (aluno_id) REFERENCES apoio.aluno(id) ON DELETE RESTRICT,
    CONSTRAINT fk_agendamento_profissional FOREIGN KEY (profissional_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_agendamento_status CHECK (status IN (1, 2, 3, 4))
);

-- RF009: Notificações Adaptadas
CREATE TABLE apoio.notificacao (
    id                      BIGSERIAL PRIMARY KEY,
    destinatario_usuario_id BIGINT NOT NULL,
    categoria               SMALLINT NOT NULL, -- 1:Novo Conteúdo, 2:Resposta de Suporte, 3:Lembrete de Agendamento
    titulo                  VARCHAR(140) NOT NULL,
    mensagem_curta          VARCHAR(280) NOT NULL,
    status_leitura          BOOLEAN NOT NULL DEFAULT FALSE,
    ocultada                BOOLEAN NOT NULL DEFAULT FALSE,
    enviado_em              TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    criado_em               TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_notificacao_destinatario FOREIGN KEY (destinatario_usuario_id) REFERENCES apoio.usuario(id) ON DELETE RESTRICT,
    CONSTRAINT ck_notificacao_categoria CHECK (categoria IN (1, 2, 3))
);

-- RF010: Central de Guias e Orientações para Pais (equipe-editar-guia.html)
CREATE TABLE apoio.guia_orientativo (
    id                  BIGSERIAL PRIMARY KEY,
    codigo_exibicao     VARCHAR(20) NOT NULL,
    titulo              VARCHAR(200) NOT NULL,
    categoria_tema      SMALLINT NOT NULL, -- 1:Estratégias TDAH, 2:Discalculia no Lar, 3:Direitos e Acessibilidade
    conteudo_textual    TEXT NOT NULL,
    ficheiro_anexo_path VARCHAR(255), -- Caminho privado autenticado (RS002)
    autor_prof_id       BIGINT NOT NULL,
    status_publicacao   SMALLINT NOT NULL DEFAULT 1, -- 1:Rascunho, 2:Publicado, 3:Arquivado
    criado_em           TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em       TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uq_guia_codigo UNIQUE (codigo_exibicao),
    CONSTRAINT fk_guia_autor FOREIGN KEY (autor_prof_id) REFERENCES apoio.profissional(id) ON DELETE RESTRICT,
    CONSTRAINT ck_guia_categoria CHECK (categoria_tema IN (1, 2, 3)),
    CONSTRAINT ck_guia_status CHECK (status_publicacao IN (1, 2, 3))
);

-- ADR 0004: Trilha de Auditoria Imutável (somente INSERT)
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
-- 4. ÍNDICES PARA BUSCAS E FILTROS DAS TELAS
-- ============================================================================

CREATE INDEX idx_usuario_email_status ON apoio.usuario (email, status, perfil);
CREATE INDEX idx_responsavel_nome_cpf ON apoio.responsavel (nome_completo, cpf, status);
CREATE INDEX idx_aluno_nome_ano_status ON apoio.aluno (nome, ano_escolar, status);
CREATE INDEX idx_profissional_registro_esp_status ON apoio.profissional (registro_profissional, especialidade, status);
CREATE INDEX idx_validacao_etapa_submissao ON apoio.validacao_documental (etapa_documental, data_submissao);
CREATE INDEX idx_parecer_validacao_criado ON apoio.parecer_validacao_historico (validacao_id, criado_em DESC);
CREATE INDEX idx_conteudo_foco_midia_status ON apoio.conteudo_adaptado (foco_conteudo, tipo_midia, status);
CREATE INDEX idx_chamado_filtros ON apoio.chamado_suporte (status, especialidade_alvo, aluno_id, criado_em);
CREATE INDEX idx_agendamento_filtros ON apoio.agendamento_sessao (profissional_id, aluno_id, data_hora_sessao, status);
CREATE INDEX idx_notificacao_painel ON apoio.notificacao (destinatario_usuario_id, ocultada, status_leitura);
CREATE INDEX idx_guia_status_categoria_titulo ON apoio.guia_orientativo (status_publicacao, categoria_tema, titulo);
CREATE INDEX idx_auditoria_entidade_registro ON apoio.auditoria_historico (entidade, registro_id, ocorrido_em DESC);

-- ============================================================================
-- 5. TRIGGERS DE INTEGRIDADE, AUDITORIA E TIMESTAMP
-- ============================================================================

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
        FORMAT('Alteração cadastral do aluno ID %s: status %s -> %s, ano_escolar=%s', NEW.id, OLD.status, NEW.status, NEW.ano_escolar),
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

CREATE TRIGGER trg_usuario_atualizado_em BEFORE UPDATE ON apoio.usuario FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_responsavel_atualizado_em BEFORE UPDATE ON apoio.responsavel FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_aluno_atualizado_em BEFORE UPDATE ON apoio.aluno FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_profissional_atualizado_em BEFORE UPDATE ON apoio.profissional FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_validacao_atualizado_em BEFORE UPDATE ON apoio.validacao_documental FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_conteudo_atualizado_em BEFORE UPDATE ON apoio.conteudo_adaptado FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_assistiva_atualizado_em BEFORE UPDATE ON apoio.preferencia_assistiva FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_chamado_atualizado_em BEFORE UPDATE ON apoio.chamado_suporte FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_agendamento_atualizado_em BEFORE UPDATE ON apoio.agendamento_sessao FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();
CREATE TRIGGER trg_guia_atualizado_em BEFORE UPDATE ON apoio.guia_orientativo FOR EACH ROW EXECUTE FUNCTION apoio.fn_atualizar_timestamp();

-- ============================================================================
-- 6. VIEWS SEGURAS (SEM CAMINHOS DE LAUDOS, SENHAS OU DADOS CLÍNICOS - RS002/RNF03)
-- ============================================================================

CREATE OR REPLACE VIEW apoio.vw_painel_alunos_equipe AS
SELECT
    a.id AS aluno_id,
    a.nome AS aluno_nome,
    a.ano_escolar,
    a.status AS aluno_status,
    r.id AS responsavel_id,
    r.nome_completo AS responsavel_nome,
    u.email AS responsavel_email,
    v.etapa_documental,
    v.documentos_enviados,
    v.data_submissao,
    v.aprovado
FROM apoio.aluno a
INNER JOIN apoio.responsavel r ON r.id = a.responsavel_id
INNER JOIN apoio.usuario u ON u.id = r.usuario_id
LEFT JOIN apoio.validacao_documental v ON v.aluno_id = a.id;

CREATE OR REPLACE VIEW apoio.vw_fila_validacao_equipe AS
SELECT
    a.id AS aluno_id,
    a.nome AS aluno_nome,
    r.nome_completo AS responsavel_nome,
    a.ano_escolar,
    v.data_submissao,
    a.status AS status_conta,
    v.etapa_documental,
    v.documentos_enviados
FROM apoio.aluno a
INNER JOIN apoio.responsavel r ON r.id = a.responsavel_id
INNER JOIN apoio.validacao_documental v ON v.aluno_id = a.id
ORDER BY v.data_submissao ASC NULLS LAST;

CREATE OR REPLACE VIEW apoio.vw_guias_publicados_pais AS
SELECT
    g.id,
    g.codigo_exibicao,
    g.titulo,
    g.categoria_tema,
    g.conteudo_textual,
    p.nome_completo AS autor_nome,
    g.atualizado_em
FROM apoio.guia_orientativo g
INNER JOIN apoio.profissional p ON p.id = g.autor_prof_id
WHERE g.status_publicacao = 2;

-- ============================================================================
-- 7. PERMISSÕES ESTRITAS (SEM DELETE FÍSICO PARA app_tdah_user - ADR 0004)
-- ============================================================================

REVOKE ALL ON SCHEMA public FROM PUBLIC;
REVOKE ALL ON SCHEMA apoio FROM PUBLIC;
REVOKE ALL ON ALL TABLES IN SCHEMA apoio FROM PUBLIC;

GRANT USAGE ON SCHEMA apoio TO app_tdah_user;
GRANT SELECT, INSERT, UPDATE ON ALL TABLES IN SCHEMA apoio TO app_tdah_user;
GRANT SELECT ON apoio.vw_painel_alunos_equipe TO app_tdah_user;
GRANT SELECT ON apoio.vw_fila_validacao_equipe TO app_tdah_user;
GRANT SELECT ON apoio.vw_guias_publicados_pais TO app_tdah_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA apoio TO app_tdah_user;

GRANT USAGE ON SCHEMA apoio TO app_tdah_readonly;
GRANT SELECT ON apoio.vw_painel_alunos_equipe TO app_tdah_readonly;
GRANT SELECT ON apoio.vw_fila_validacao_equipe TO app_tdah_readonly;
GRANT SELECT ON apoio.vw_guias_publicados_pais TO app_tdah_readonly;
