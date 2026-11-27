# Estado do Projeto: Sistema de Apoio a Alunos com TDAH e Discalculia

- **Última Atualização:** 2026-11-27
- **Fase Atual:** Implementação Full-Stack Concluída (25 Telas + 14 Entidades JPA + API REST + RBAC + Testes Unitários)

## Artefatos Produzidos

| Artefato | Caminho | Status | Descrição |
|---|---|---|---|
| PRD | `prd/0002-sistema-apoio-tdah-discalculia.md` | Concluído | Requisitos funcionais (RF001–RF010), não funcionais (RNF01–RNF05) e segurança (RS001–RS004) |
| Spec 0001 | `specs/0001-fundacao-e-seguranca.md` | Concluído | Restrições pedagógicas, RBAC, LGPD/ECA, auditoria e integrações |
| Spec 0002 | `specs/0002-cadastros-e-validacao.md` | Concluído | Cadastros de Pais, Criança, Equipe e fluxo de validação documental |
| Spec 0003 | `specs/0003-conteudos-e-tecnologias-assistivas.md` | Concluído | Catálogo integrado sem métricas e painel de recursos assistivos |
| Spec 0004 | `specs/0004-suporte-e-agendamentos.md` | Concluído | Chamados confidenciais e sessões virtuais com trava de 24h |
| Spec 0005 | `specs/0005-notificacoes-e-guias.md` | Concluído | Alertas simplificados para TDAH e Central de Guias para Pais |
| Protótipo Front-end (Login) | `index.html`, `css/styles.css`, `js/main.js` | Concluído | Tela inicial e autenticação acessível com menu de acessibilidade |
| Protótipo Front-end (Editar Guia) | `equipe-editar-guia.html`, `css/styles.css`, `js/editar-guia.js` | Concluído | Tela da Equipe Multidisciplinar para edição e arquivamento lógico de guias (`RF010`) |
| Protótipo Front-end (Lote 1) | `cadastro-responsavel.html`, `cadastro-aluno.html`, `cadastro-profissional.html`, `equipe-fila-validacao.html`, `equipe-analise-cadastro.html`, `equipe-gestao-usuarios.html`, `js/lote1-cadastros.js` | Concluído | Cadastros (`RF001`–`RF003`), homologação documental (`RF004`) e gestão de usuários |
| Banco de Dados PostgreSQL | `database/schema.sql`, `database/seed.sql` | Concluído | Schema `apoio` normalizado (4 integridades, triggers, views seguras, RBAC e dados fictícios) |
| Back-end Spring Boot | `pom.xml`, `src/main/java/br/edu/cesmac/apoio/**`, `src/main/resources/static/**` | Concluído | Aplicação monolítica unificada servindo todas as 25 telas do Figma e API REST (`/api/**`) com PostgreSQL, Spring Security/BCrypt e auditoria |
| Arquitetura | `docs/arquitetura.md` | Concluído | Visão em camadas, organização de pacotes Java e invariantes |
| ADR 0001 | `adr/0001-stack-java-postgresql.md` | Concluído | Decisão pela stack Java (Spring Boot) e PostgreSQL |
| ADR 0002 | `adr/0002-banco-de-dados-postgresql-ddl.md` | Concluído | DDL completo (4 integridades), Trigger, Índice, Contas/Permissões e View |
| ADR 0003 | `adr/0003-armazenamento-seguro-documentos.md` | Concluído | Custódia privada e entrega autenticada de PDFs clínicos/escolares |
| ADR 0004 | `adr/0004-politica-sem-exclusao-fisica-e-auditoria.md` | Concluído | Inativação lógica por status e trilha de auditoria |

## Próximos Passos

1. Executar o schema (`database/schema.sql`) e seed (`database/seed.sql`) no PostgreSQL local (`apoio_aprendizagem`) e iniciar a aplicação com `DB_PASSWORD=<senha> mvn spring-boot:run`.
2. Validar manualmente os fluxos ponta a ponta no navegador (login, cadastros, homologação documental, catálogo, acessibilidade, suporte, agendamentos com trava de 24h, notificações e guias).
3. Adicionar testes de integração com Testcontainers/PostgreSQL para cobertura das triggers e permissões de banco (`app_tdah_user` sem `DELETE`).