# Estado do Projeto: Sistema de Apoio a Alunos com TDAH e Discalculia

- **Última Atualização:** 2026-11-27
- **Fase Atual:** Especificação Arquitetural e Modelagem de Dados Concluídas

## Artefatos Produzidos

| Artefato | Caminho | Status | Descrição |
|---|---|---|---|
| PRD | `prd/0002-sistema-apoio-tdah-discalculia.md` | Concluído | Requisitos funcionais (RF001–RF010), não funcionais (RNF01–RNF05) e segurança (RS001–RS004) |
| Spec 0001 | `specs/0001-fundacao-e-seguranca.md` | Concluído | Restrições pedagógicas, RBAC, LGPD/ECA, auditoria e integrações |
| Spec 0002 | `specs/0002-cadastros-e-validacao.md` | Concluído | Cadastros de Pais, Criança, Equipe e fluxo de validação documental |
| Spec 0003 | `specs/0003-conteudos-e-tecnologias-assistivas.md` | Concluído | Catálogo integrado sem métricas e painel de recursos assistivos |
| Spec 0004 | `specs/0004-suporte-e-agendamentos.md` | Concluído | Chamados confidenciais e sessões virtuais com trava de 24h |
| Spec 0005 | `specs/0005-notificacoes-e-guias.md` | Concluído | Alertas simplificados para TDAH e Central de Guias para Pais |
| Arquitetura | `docs/arquitetura.md` | Concluído | Visão em camadas, organização de pacotes Java e invariantes |
| ADR 0001 | `adr/0001-stack-java-postgresql.md` | Concluído | Decisão pela stack Java (Spring Boot) e PostgreSQL |
| ADR 0002 | `adr/0002-banco-de-dados-postgresql-ddl.md` | Concluído | DDL completo (4 integridades), Trigger, Índice, Contas/Permissões e View |
| ADR 0003 | `adr/0003-armazenamento-seguro-documentos.md` | Concluído | Custódia privada e entrega autenticada de PDFs clínicos/escolares |
| ADR 0004 | `adr/0004-politica-sem-exclusao-fisica-e-auditoria.md` | Concluído | Inativação lógica por status e trilha de auditoria |

## Próximos Passos

1. Inicializar o projeto base em Java (Spring Boot) com migrações Flyway contendo o script DDL do `ADR 0002`.
2. Implementar a camada de autenticação, RBAC e fluxos de cadastro/homologação (`RF001` a `RF004`).
3. Implementar o catálogo adaptado, tecnologias assistivas, suporte confidencial, agendamentos, notificações e guias (`RF005` a `RF010`).
4. Executar testes automatizados de validação das regras de negócio, RBAC, integridade referencial e triggers.