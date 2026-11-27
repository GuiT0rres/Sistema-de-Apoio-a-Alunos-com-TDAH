# Regras essenciais

- O projeto segue uma arquitetura monolítica modular em camadas com **Java (Spring Boot)** e **PostgreSQL**, e toda regra de negócio, validação de vínculo e acesso aos repositórios fica nos `Services`.
- Controllers lidam exclusivamente com requisições HTTP, validação de entrada (`Bean Validation`), delegação aos `Services` e retorno de respostas ou templates server-side; nunca acessam `Repositories` diretamente nem expõem entidades JPA.
- **Diretrizes inegociáveis do domínio:**
  - **Ausência de métricas (`RNF02`):** Nunca crie ou exiba notas, pontuações de jogos, rankings ou relatórios de desempenho individual.
  - **Proibição de exclusão física (`ADR 0004`):** Nunca execute `DELETE` físico; toda inativação ocorre via transição de `status` e grava registro na `AuditoriaService`.
  - **Custódia privada de arquivos (`RS002` / `ADR 0003`):** Documentos probatórios e anexos de suporte são servidos exclusivamente via streaming autenticado após validação de perfil/vínculo, nunca por URL pública estática.
  - **RBAC e LGPD/ECA (`RS004` / `RNF03`):** Respeite estritamente as restrições entre os perfis `PAIS`, `CRIANCA` (5º ao 9º ano), `EQUIPE_MULTIDISCIPLINAR` e `ADMIN`, nunca registrando dados pessoais ou clínicos em logs.

# Ao iniciar e concluir

- Ao iniciar, leia `state.md` (ou `docs/state.md`), com o trabalho em andamento, os próximos passos e as pendências.
- Ao concluir uma tarefa, atualize esse arquivo e retire o que estiver resolvido.

# Antes de alterar código

- Leia `docs/arquitetura.md`, com as regras completas de cada camada e organização dos pacotes.
- Leia a especificação da funcionalidade em `docs/specs/`, seguindo a ordem da numeração (`0001` a `0005`).
- Em código Java e Spring Boot, leia `.agents/skills/java-boas-praticas/SKILL.md`.
- Em scripts DDL, migrações Flyway, triggers, índices, views ou consultas SQL no PostgreSQL, leia `.agents/skills/postgresql-boas-praticas/SKILL.md`.
- Em rotas, permissões (RBAC), autenticação, upload/download de laudos, entrada de usuários, configurações, dependências ou revisões de segurança, leia `.agents/skills/seguranca-owasp/SKILL.md`.

# Outros documentos

- Requisitos do produto: `docs/prd/`. Antes de criar ou alterar, leia `.agents/skills/prd/SKILL.md`.
- Especificações: `docs/specs/`. Antes de criar ou alterar, leia `.agents/skills/spec/SKILL.md`.
- Decisões de arquitetura: `docs/adr/`. Antes de criar ou alterar, leia `.agents/skills/adr/SKILL.md`.