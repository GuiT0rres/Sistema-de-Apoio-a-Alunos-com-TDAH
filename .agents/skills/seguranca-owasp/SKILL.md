---
name: seguranca-owasp
description: Segurança de aplicações com base no OWASP Top 10:2025, aplicada a este projeto Java (Spring Boot) e PostgreSQL. Use ao criar ou revisar endpoints, permissões (RBAC), autenticação, upload/download de laudos, formulários, consultas, tratamento de erros, configurações ou dependências, e ao fazer revisões de segurança.
---

# Segurança com o OWASP Top 10:2025

Referência: <https://top10.owasp.org/2025/>. Quando houver conflito, `docs/arquitetura.md` e os documentos em `adr/` prevalecem sobre esta skill. Esta lista é um ponto de partida para revisão, não uma garantia de que a aplicação está segura.

## A01: Controle de acesso quebrado (RS002, RS003, RS004)

- Verifique no `Service` (e com `@PreAuthorize`) se o usuário tem direito ao recurso específico, não apenas se está autenticado.
- **RBAC por Perfil (`RS004`):** Garanta que o perfil `CRIANCA` seja bloqueado de alterar cadastros/documentos, aprovar validações ou acessar a Central de Guias para Pais (`RF010`).
- **Sigilo Estrito (`RS003`):** Em chamados de suporte (`RF007`) e salas virtuais (`RF008`), filtre as consultas pelo ID do solicitante ou do profissional designado, retornando `404` ou `403` para terceiros.
- **Custódia de Documentos (`RS002` / `ADR 0003`):** Nunca sirva PDFs probatórios (Histórico Escolar, Laudo Psicológico, Relatório de Orientação) ou anexos via diretório público estático. Exija sessão autenticada e validação de vínculo no controller de download.
- Altere estados apenas via `POST`/`PUT`/`PATCH` com proteção CSRF ativa do Spring Security.
- Utilize DTOs específicos (`record`) nas entradas para evitar *Mass Assignment* (ex.: impedir que um usuário altere seu próprio `status` para `ATIVO` ou seu `perfil`).
- Teste todas as rotas protegidas com os perfis `PAIS`, `CRIANCA`, `EQUIPE_MULTIDISCIPLINAR` e usuários não vinculados.

## A02: Configuração insegura

- Leia segredos (credenciais do PostgreSQL `app_tdah_user`, chaves SMTP, segredos de sessão) exclusivamente de variáveis de ambiente no `application.yml`. Nunca os comite no código ou Git.
- Desative o envio de *stack traces* e detalhes internos nas respostas HTTP (`server.error.include-stacktrace=never`).
- Configure cookies de sessão com `HttpOnly`, `Secure` e `SameSite=Strict`, além de cabeçalhos de segurança do Spring Security (`CSP`, `X-Frame-Options`, `HSTS`).
- Utilize a conta `app_tdah_user` com privilégios restritos (`SELECT`, `INSERT`, `UPDATE`, sem `DELETE` ou DDL) conforme `ADR 0002`.

## A03: Falhas na cadeia de suprimentos de software

- Adicione dependências no `pom.xml` ou `build.gradle` apenas quando estritamente necessárias, verificando procedência e manutenção.
- Fixe versões explícitas das dependências e execute verificação contínua de CVEs (ex.: `dependency-check` ou `trivy`) antes de gerar artefatos de build.

## A04: Falhas criptográficas

- Utilize `BCryptPasswordEncoder` (ou `Argon2PasswordEncoder`) do Spring Security para hash de senhas. Nunca armazene ou compare senhas em texto puro nem crie algoritmos próprios.
- Use `java.security.SecureRandom` para gerar tokens de recuperação de senha ou identificadores de arquivos armazenados, nunca `java.util.Random`.
- Exija TLS/HTTPS em trânsito para proteger dados sensíveis de menores e documentos clínicos (`RNF03`).

## A05: Injeção

- Utilize Spring Data JPA com consultas derivadas ou parâmetros nomeados (`:parametro` / `?1`). Nunca concatene strings de usuário em consultas JPQL ou SQL nativo.
- Mantenha o escape automático de HTML habilitado nos templates server-side (ex.: `th:text` no Thymeleaf; nunca use `th:utext` com conteúdo enviado por usuários em mensagens de suporte ou guias).
- Valide rigorosamente o MIME type real (assinatura de bytes) e a extensão `.pdf` no upload de documentos probatórios (`RF004`), rejeitando arquivos executáveis ou scripts.
- Nunca utilize `ProcessBuilder` / `Runtime.getRuntime().exec()` nem desserialização Java nativa (`ObjectInputStream`) com dados externos.

## A06: Design inseguro (RS001, RNF02, RNF03)

- Imponha invariantes críticas diretamente no PostgreSQL por meio de `CHECK`, `UNIQUE`, chaves estrangeiras e triggers (`ADR 0002`), como validação de unicidade de CPF (`RS001`), faixa escolar (`5` a `9`), consentimento explícito LGPD/ECA (`RNF03`) e bloqueio de inativação de responsável com aluno ativo.
- Garanta no design que nenhuma tabela ou endpoint armazene notas, pontuações de jogos ou rankings (`RNF02`).
- Bloqueie a alteração de documentos probatórios após a aprovação (`RF004`), exigindo fluxo formal de reavaliação.

## A07: Falhas de autenticação

- Utilize o fluxo padrão de autenticação do Spring Security e exija que apenas contas com `status = 2 (ATIVO)` concluam o login na área restrita.
- Retorne mensagens genéricas em falhas de login ("E-mail ou senha inválidos") para não permitir enumeração de contas cadastradas.
- Encerre a sessão exclusivamente via `POST` no endpoint `/logout`, invalidando a `HttpSession` e limpando cookies.
- Aplique política de senha forte e limite de tentativas de autenticação contra força bruta.

## A08: Falhas de integridade de software ou dados (ADR 0004)

- Garanta que todas as escritas passem pela camada de `Service` para que nenhuma operação ignore a gravação na tabela `apoio.auditoria_historico` ou as regras de transição de `status`.
- Não execute comandos `DELETE` físicos no banco de dados; utilize exclusivamente inativação lógica (`ADR 0004`).
- Evite carregar scripts externos de CDNs; caso seja estritamente necessário, exija atributos `integrity` (SRI) e `crossorigin`.

## A09: Falhas de registro e alerta de segurança

- Utilize SLF4J/Logback para registrar eventos de segurança (falhas de login, tentativas de acesso negado por RBAC, alterações de status cadastral e aprovações documentais).
- **Conformidade LGPD/ECA (`RNF03`):** Nunca grave CPF, nome de menor, conteúdo de laudos médicos, mensagens confidenciais de suporte (`RF007`), senhas ou tokens nos logs da aplicação.
- Sanitize quebras de linha (`\r`, `\n`) em entradas de usuário antes de registrá-las em log para evitar *Log Injection*.

## A10: Tratamento incorreto de condições excepcionais

- Capture exceções específicas e nunca deixe blocos `catch` vazios.
- Falhe de forma segura: em caso de exceção de autorização ou validação, negue o acesso e reverta transações dependentes com `@Transactional`.
- Converta exceções de domínio em páginas/respostas HTTP controladas via `@ControllerAdvice`, sem vazar nomes de classes, SQL ou rastreamentos internos ao usuário.
- Teste entradas inválidas, limites de faixa (`ano_escolar` fora de 5..9), trava de 24 horas em agendamentos (`RF008`) e recursos inexistentes.

## Ao revisar

Para cada problema identificado, informe a categoria OWASP, o arquivo e a linha, o cenário de exploração e a correção recomendada. Não relate riscos hipotéticos como se fossem falhas confirmadas.