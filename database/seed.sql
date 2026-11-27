-- ============================================================================
-- CESMAC — Apoio à aprendizagem (TDAH e Discalculia)
-- Dados fictícios de demonstração compatíveis com as telas HTML (seed.sql)
-- Nota: hashes BCrypt abaixo são ilustrativos de demonstração (não usar em produção).
-- ============================================================================

BEGIN;

-- 1. Usuários base (hash BCrypt válido para desenvolvimento local: Cesmac@2026)
INSERT INTO apoio.usuario (id, email, senha_hash, perfil, status) VALUES
    (1, 'beatriz.lima@cesmac.exemplo.br', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'EQUIPE_MULTIDISCIPLINAR', 2),
    (2, 'rafael.costa@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'EQUIPE_MULTIDISCIPLINAR', 1),
    (3, 'camila.nunes@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'EQUIPE_MULTIDISCIPLINAR', 3),
    (4, 'mariana.santos@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 2),
    (5, 'diego.barros@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 4),
    (6, 'ana.clara.aluno@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'CRIANCA', 1),
    (7, 'carla.ferreira@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 1),
    (8, 'lucas.ferreira.aluno@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'CRIANCA', 1),
    (9, 'joao.mendes@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 1),
    (10, 'sofia.mendes.aluno@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'CRIANCA', 1),
    (11, 'luiza.araujo@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 1),
    (12, 'pedro.araujo.aluno@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'CRIANCA', 1),
    (13, 'paulo.rocha@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'PAIS', 1),
    (14, 'helena.rocha.aluno@exemplo.com', '$2a$10$MVOyoZr5I/CA39AbC1NRMeHla2a6IcvxSAbPvqX/nBfi9rc6Kt5A2', 'CRIANCA', 1);

-- 2. Responsáveis
INSERT INTO apoio.responsavel (id, usuario_id, cpf, nome_completo, contato, cep, logradouro, numero, bairro, municipio, uf, consentimento_lgpd_eca, status) VALUES
    (1, 4, '111.222.333-44', 'Mariana Oliveira Santos', '(82) 90000-0000', '57000-000', 'Rua das Acácias', '120', 'Farol', 'Maceió', 'AL', TRUE, 2),
    (2, 5, '222.333.444-55', 'Diego Barros', '(82) 90000-0001', '57020-000', 'Av. Fernandes Lima', '450', 'Farol', 'Maceió', 'AL', TRUE, 4),
    (3, 7, '333.444.555-66', 'Carla Ferreira', '(82) 90000-0003', '57035-000', 'Rua Ponta Verde', '88', 'Ponta Verde', 'Maceió', 'AL', TRUE, 1),
    (4, 9, '444.555.666-77', 'João Mendes', '(82) 90000-0004', '57050-000', 'Rua Jatiúca', '210', 'Jatiúca', 'Maceió', 'AL', TRUE, 1),
    (5, 11, '555.666.777-88', 'Luiza Araújo', '(82) 90000-0005', '57060-000', 'Rua Gruta de Lourdes', '315', 'Gruta', 'Maceió', 'AL', TRUE, 1),
    (6, 13, '666.777.888-99', 'Paulo Rocha', '(82) 90000-0006', '57070-000', 'Rua Serraria', '52', 'Serraria', 'Maceió', 'AL', TRUE, 1);

-- 3. Alunos (5º ao 9º ano)
INSERT INTO apoio.aluno (id, usuario_id, responsavel_id, nome, data_nascimento, ano_escolar, condicao_apoio, email_responsavel, status) VALUES
    (14, 6, 1, 'Ana Clara Santos', '2014-03-18', 6, 'TDAH', 'mariana.santos@exemplo.com', 1),
    (15, 8, 3, 'Lucas Ferreira', '2013-07-12', 7, 'DISCALCULIA', 'carla.ferreira@exemplo.com', 1),
    (16, 10, 4, 'Sofia Mendes', '2015-02-24', 5, 'TDAH', 'joao.mendes@exemplo.com', 1),
    (17, 12, 5, 'Pedro Araújo', '2012-11-05', 8, 'AMBOS', 'luiza.araujo@exemplo.com', 1),
    (18, 14, 6, 'Helena Rocha', '2011-09-19', 9, 'DISCALCULIA', 'paulo.rocha@exemplo.com', 1);

-- 4. Equipe Multidisciplinar
INSERT INTO apoio.profissional (id, usuario_id, nome_completo, cpf, email_profissional, conselho_uf, registro_profissional, especialidade, contato, declaracao_veracidade, status) VALUES
    (1, 1, 'Beatriz Lima', '777.888.999-00', 'beatriz.lima@cesmac.exemplo.br', 'CRP / AL', 'CRP 15/00000', 1, '(82) 90000-0010', TRUE, 2),
    (2, 2, 'Rafael Costa Almeida', '888.999.000-11', 'rafael.costa@exemplo.com', 'CRM / AL', 'CRM/AL 00000', 2, '(82) 90000-0002', TRUE, 1),
    (3, 3, 'Camila Nunes', '999.000.111-22', 'camila.nunes@exemplo.com', 'CRP / AL', 'CRP 15/00003', 1, '(82) 90000-0011', TRUE, 3);

-- 5. Validação Documental (caminhos privados em UUID simulados - ADR 0003)
INSERT INTO apoio.validacao_documental (
    id, aluno_id, profissional_validador_id,
    historico_escolar_path, laudo_psicologico_path, relatorio_orientacao_path,
    documentos_enviados, etapa_documental, data_submissao, parecer_validacao, aprovado, bloqueado_edicao
) VALUES
    (1, 14, 1, 'privado/docs/14/8e1c4a91-hist.pdf', 'privado/docs/14/5f2a9012-laudo.pdf', 'privado/docs/14/9b3d1104-rel.pdf', 3, 'EM_ANALISE', '2026-11-05 08:42:00', NULL, FALSE, TRUE),
    (2, 15, NULL, 'privado/docs/15/1a2b3c4d-hist.pdf', 'privado/docs/15/2b3c4d5e-laudo.pdf', 'privado/docs/15/3c4d5e6f-rel.pdf', 3, 'EM_ANALISE', '2026-11-05 10:15:00', NULL, FALSE, FALSE),
    (3, 16, NULL, 'privado/docs/16/4d5e6f7a-hist.pdf', 'privado/docs/16/5e6f7a8b-laudo.pdf', 'privado/docs/16/6f7a8b9c-rel.pdf', 3, 'EM_ANALISE', '2026-11-05 14:20:00', NULL, FALSE, FALSE),
    (4, 17, NULL, 'privado/docs/17/7a8b9c0d-hist.pdf', 'privado/docs/17/8b9c0d1e-laudo.pdf', 'privado/docs/17/9c0d1e2f-rel.pdf', 3, 'EM_ANALISE', '2026-11-06 09:00:00', NULL, FALSE, FALSE),
    (5, 18, NULL, 'privado/docs/18/0d1e2f3a-hist.pdf', 'privado/docs/18/1e2f3a4b-laudo.pdf', 'privado/docs/18/2f3a4b5c-rel.pdf', 3, 'EM_ANALISE', '2026-11-06 11:30:00', NULL, FALSE, FALSE);

-- 6. Guia Orientativo G-001 (equipe-editar-guia.html)
INSERT INTO apoio.guia_orientativo (id, codigo_exibicao, titulo, categoria_tema, conteudo_textual, ficheiro_anexo_path, autor_prof_id, status_publicacao, atualizado_em) VALUES
    (
        1,
        'G-001',
        'Uma rotina possível, um passo de cada vez',
        1,
        '<h3>Comece pelo que é possível hoje</h3><p>Cada família tem sua rotina. Em vez de organizar tudo de uma vez, escolha com a criança um pequeno momento do dia para começar. As sugestões abaixo são convites, não metas a cumprir.</p><h4>1. Combine uma tarefa de cada vez</h4><p>Escolham juntos uma atividade curta e deixem à vista apenas o material necessário. Uma instrução simples pode facilitar o começo.</p><h4>2. Use pistas visuais</h4><p>Uma lista com poucas etapas pode ajudar a lembrar o combinado. Converse sobre o que cada etapa quer dizer e ajuste a lista quando precisar.</p><h4>3. Abra espaço para pausas</h4><p>A criança pode descansar e retomar no seu ritmo. Evite transformar a pausa em recompensa ou comparar a rotina com a de outras crianças.</p><h4>4. Escute e ajuste em conjunto</h4><p>Pergunte o que ficou confortável e o que precisa mudar. Se surgir uma dúvida específica, procure a equipe pelo canal reservado de suporte.</p>',
        'privado/guias/1/rotina_em_pequenos_passos.pdf',
        1,
        2,
        '2026-11-23 16:00:00'
    );

-- 7. Preferências Assistivas padrão para a aluna
INSERT INTO apoio.preferencia_assistiva (id, aluno_id, alto_contraste, fonte_espacamento, leitor_texto_voz, suporte_visual_calculadora) VALUES
    (1, 14, FALSE, 2, FALSE, TRUE);

-- 8. Trilha de Auditoria inicial (ADR 0004)
INSERT INTO apoio.auditoria_historico (entidade, registro_id, operacao, descricao, autor_usuario_id, ocorrido_em) VALUES
    ('RESPONSAVEL', 1, 'INSERT', 'Cadastro e vínculo inicial salvos com consentimento LGPD/ECA.', 4, '2026-11-04 16:20:00'),
    ('VALIDACAO_DOCUMENTAL', 1, 'UPDATE', 'Envio completo dos três PDFs recebido para análise.', 4, '2026-11-05 08:42:00'),
    ('VALIDACAO_DOCUMENTAL', 1, 'UPDATE', 'Documentos aprovados na conferência pela equipe.', 1, '2026-11-06 09:10:00'),
    ('GUIA_ORIENTATIVO', 1, 'UPDATE', 'Guia G-001 publicado na central de orientações para pais.', 1, '2026-11-23 16:00:00');

-- Atualiza sequências após inserção explícita de IDs
SELECT setval('apoio.usuario_id_seq', COALESCE((SELECT MAX(id) FROM apoio.usuario), 1), TRUE);
SELECT setval('apoio.responsavel_id_seq', COALESCE((SELECT MAX(id) FROM apoio.responsavel), 1), TRUE);
SELECT setval('apoio.aluno_id_seq', COALESCE((SELECT MAX(id) FROM apoio.aluno), 1), TRUE);
SELECT setval('apoio.profissional_id_seq', COALESCE((SELECT MAX(id) FROM apoio.profissional), 1), TRUE);
SELECT setval('apoio.validacao_documental_id_seq', COALESCE((SELECT MAX(id) FROM apoio.validacao_documental), 1), TRUE);
SELECT setval('apoio.guia_orientativo_id_seq', COALESCE((SELECT MAX(id) FROM apoio.guia_orientativo), 1), TRUE);
SELECT setval('apoio.preferencia_assistiva_id_seq', COALESCE((SELECT MAX(id) FROM apoio.preferencia_assistiva), 1), TRUE);

COMMIT;
