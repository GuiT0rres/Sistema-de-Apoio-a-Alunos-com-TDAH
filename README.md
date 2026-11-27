# CESMAC — Apoio à Aprendizagem (TDAH e Discalculia)

Plataforma da matéria PEC de apoio pedagógico, acolhimento familiar e acompanhamento multidisciplinar para estudantes do **5º ao 9º ano** com **TDAH** e/ou **Discalculia**.

A aplicação segue uma **arquitetura monolítica modular em camadas** com **Java 21 (Spring Boot)** e **PostgreSQL**, servindo na mesma porta tanto a interface web responsiva e acessível (**25 telas**) quanto a API REST segura (`/api/**`) e o streaming autenticado de documentos privados (`/arquivos/**`).

---

## Diretrizes de Domínio e Segurança

O projeto foi desenhado em conformidade com a **LGPD**, o **ECA** e boas práticas de segurança (**OWASP**):

- **Ausência de métricas punitivas (`RNF02`):** a plataforma não exibe notas, pontuações de jogos, rankings ou relatórios de desempenho individual.
- **Sem exclusão física (`ADR 0004`):** nenhuma entidade é removida com `DELETE`; toda inativação ocorre por transição de `status` (ou flag lógica) com registro imutável em `apoio.auditoria_historico`.
- **Custódia privada de documentos (`RS002` / `ADR 0003`):** laudos psicológicos, históricos escolares, relatórios de orientação e anexos são armazenados fora da raiz pública (com validação de assinatura `%PDF-`) e entregues exclusivamente via streaming autenticado após checagem de perfil e vínculo.
- **Controle de acesso baseado em perfis (`RS004`):** segregação estrita entre `PAIS`, `CRIANCA`, `EQUIPE_MULTIDISCIPLINAR` e `ADMIN`, protegida por Spring Security, senhas com `BCrypt` e proteção CSRF (`CookieCsrfTokenRepository`).
- **Confidencialidade de atendimentos e trava de 24h (`RS003` / `RF008`):** chamados de suporte e sessões virtuais são restritos às partes envolvidas; cancelamentos e reagendamentos exigem antecedência mínima de 24 horas.

---

## Stack Tecnológica

| Camada | Tecnologias |
|---|---|
| **Back-end** | Java 21, Spring Boot 3.4.5, Spring Web, Spring Data JPA, Spring Security (BCrypt + CSRF), Bean Validation |
| **Banco de Dados** | PostgreSQL (schema `apoio` com 14 tabelas normalizadas, 4 integridades relacionais, triggers, índices, views seguras e papéis com menor privilégio) |
| **Front-end** | HTML5 semântico, CSS3 responsivo com controles de acessibilidade (alto contraste e tamanho de fonte), JavaScript Vanilla integrado via `fetch('/api/...')` |
| **Testes** | JUnit 5, Mockito, Spring Security Test |

---

## Módulos Implementados

| Módulo | Requisitos | Pacote Java / Rotas Principais |
|---|---|---|
| **Autenticação e Sessão** | `RS004` | `autenticacao/` — `POST /api/auth/login`, `GET /api/auth/me`, `POST /logout` |
| **Cadastros e Gestão de Usuários** | `RF001`–`RF003` | `cadastro/` — `/api/cadastro/{responsavel,aluno,profissional}`, `/api/equipe/usuarios/**` |
| **Homologação Documental** | `RF004` / `RS002` | `validacao/` — `/api/equipe/validacoes/**`, `/arquivos/documentos/{alunoId}/{tipo}` |
| **Catálogo de Materiais Adaptados** | `RF005` / `RNF02` | `conteudo/` — `GET /api/materiais`, `/api/equipe/materiais/**` |
| **Tecnologias Assistivas** | `RF006` | `assistiva/` — `GET/POST /api/assistiva/preferencias` |
| **Suporte Confidencial** | `RF007` / `RS003` | `suporte/` — `/api/suporte/chamados/**`, `/arquivos/suporte/mensagens/{id}/anexo` |
| **Agendamento de Sessões Virtuais** | `RF008` | `agendamento/` — `/api/agendamentos/**` |
| **Notificações Adaptadas** | `RF009` | `notificacao/` — `/api/notificacoes/**` |
| **Central de Guias para Pais** | `RF010` | `guia/` — `GET /api/guias`, `/api/equipe/guias/**`, `/arquivos/guias/{id}/anexo` |

---

## Estrutura do Repositório

```text
.
├── database/
│   ├── schema.sql                  # DDL completo do schema apoio (14 tabelas, triggers, views e permissões)
│   └── seed.sql                    # Massa fictícia para desenvolvimento local
├── docs/
│   ├── adr/                        # Decisões de arquitetura (ADR 0001–0004)
│   ├── prd/                        # Documento de requisitos de produto (PRD)
│   ├── specs/                      # Especificações funcionais (Spec 0001–0005)
│   ├── arquitetura_do_sistema.md   # Regras de camadas e organização dos pacotes
│   └── estado_do_projeto.md        # Status atualizado do projeto
├── src/
│   ├── main/
│   │   ├── java/br/edu/cesmac/apoio/
│   │   └── resources/
│   │       ├── application.properties
│   │       └── static/             # 25 telas HTML, CSS, JS e ícones SVG locais
│   └── test/java/br/edu/cesmac/apoio/
└── pom.xml
```

---

## Como Executar Localmente

### Pré-requisitos

- **JDK 21+**
- **Apache Maven 3.9+**
- **PostgreSQL 14+**

### 1. Configurar o banco de dados PostgreSQL

Crie o banco `apoio_aprendizagem` e aplique o schema e os dados iniciais de desenvolvimento:

```bash
psql -U postgres -c "CREATE DATABASE apoio_aprendizagem;"
psql -U postgres -d apoio_aprendizagem -f database/schema.sql
psql -U postgres -d apoio_aprendizagem -f database/seed.sql
```

### 2. Iniciar a aplicação

Informe a senha do seu PostgreSQL local na variável de ambiente `DB_PASSWORD` e suba o Spring Boot:

```bash
DB_PASSWORD=sua_senha_postgres mvn spring-boot:run
```

A aplicação ficará disponível em: **http://localhost:8080/index.html**

> **Ambiente de desenvolvimento (`database/seed.sql`):** os usuários fictícios de exemplo criados pelo seed utilizam a senha `Cesmac@2026` (armazenada com hash `BCrypt`). Nunca utilize os dados de `seed.sql` em produção.

---

## Testes Automatizados

Para executar a suíte de testes unitários (incluindo validação de CPF, bloqueio de inativação de responsável com aluno ativo, regra de antecedência de 24h nos agendamentos e isolamento/ocultação lógica de notificações):

```bash
mvn test
```

---

## Documentação Técnica

- [Arquitetura do Sistema](docs/arquitetura_do_sistema.md)
- [Estado do Projeto](docs/estado_do_projeto.md)
- [PRD — Requisitos do Produto](docs/prd/0001-sistema-apoio-tdah-discalculia.md)
- **Especificações:** [0001 Fundação e Segurança](docs/specs/spec_0001_funda_o_e_seguran_a.md) · [0002 Cadastros e Homologação](docs/specs/spec_0002_cadastros_e_homologa_o_documental.md) · [0003 Conteúdos e Assistivas](docs/specs/spec_0003_conte_dos_adaptados_e_tecnologias_assistivas.md) · [0004 Suporte e Agendamentos](docs/specs/spec_0004_suporte_confidencial_e_agendamento_de_sess_es.md) · [0005 Notificações e Guias](docs/specs/spec_0005_notifica_es_adaptadas_e_central_de_guias.md)
- **ADRs:** [0001 Stack Java + PostgreSQL](docs/adr/adr_0001_stack_tecnol_gica_java_e_postgresql.md) · [0002 DDL PostgreSQL](docs/adr/adr_0002_modelagem_e_ddl_do_banco_de_dados_postgresql.md) · [0003 Custódia Segura de PDFs](docs/adr/adr_0003_armazenamento_seguro_e_entrega_autenticada_de_documentos.md) · [0004 Inativação Lógica e Auditoria](docs/adr/adr_0004_pol_tica_de_inativa_o_l_gica_e_trilha_de_auditoria.md)
