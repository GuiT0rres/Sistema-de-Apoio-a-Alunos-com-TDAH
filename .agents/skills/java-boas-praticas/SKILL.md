---
name: java-boas-praticas
description: Boas práticas de Java e Spring Boot para este projeto. Use ao escrever, revisar ou refatorar qualquer código Java, incluindo nomes, tipagem, DTOs, tratamento de exceções, segurança (RBAC/LGPD), persistência e testes.
---

# Boas práticas de Java

O projeto usa Java (LTS) com Spring Boot e PostgreSQL. Quando houver conflito, `docs/arquitetura.md` e os documentos em `adr/` prevalecem sobre esta skill.

## Estilo e nomes

- Siga as convenções padrão do Java: 4 espaços, `camelCase` para métodos e variáveis, `PascalCase` para classes, interfaces, records e enums, e `UPPER_SNAKE_CASE` para constantes.
- Use termos do domínio em português e sufixos técnicos em inglês: `AlunoService.aprovarCadastro`, `ResponsavelRequestDTO`, `ChamadoSuporteController`, `ConteudoAdaptadoRepository`.
- Prefira nomes autoexplicativos que dispensem comentários. Comente o motivo de uma regra de negócio ou decisão arquitetural, nunca o que o código faz.
- Evite imports com wildcard (`import java.util.*;`) e remova imports não utilizados.

## Classes, DTOs e Imutabilidade

- Use `record` para DTOs de entrada/saída, comandos e objetos de transferência imutáveis.
- Dê uma única responsabilidade a cada classe e método.
- Use retorno antecipado (*early return*) para validar pré-condições e evitar `if`/`else` profundamente aninhados.
- Prefira composição e injeção de dependências via construtor (`private final`) em vez de `@Autowired` em atributos ou heranças profundas.
- Nunca exponha entidades JPA diretamente nos controllers; mapeie sempre para DTOs específicos por perfil.

```java
public record AlunoCadastroRequest(
    @NotBlank String nome,
    @NotNull LocalDate dataNascimento,
    @Min(5) @Max(9) Integer anoEscolar,
    @NotNull Long responsavelId
) {}
```

## Tipagem e Nulos

- Evite retornar `null` em métodos públicos de serviços e repositórios; use `Optional<T>` para buscas que podem não encontrar resultados.
- Nunca use `Optional<T>` como parâmetro de método ou atributo de entidade/DTO.
- Use `Enum` para estados e categorias fechadas do domínio (`StatusCadastro`, `PerfilUsuario`, `Especialidade`, `TipoMidia`, `FocoConteudo`) alinhados às restrições `CHECK` do PostgreSQL.
- Use `LocalDate` para datas de nascimento e `LocalDateTime` (ou `OffsetDateTime`) para registros de auditoria e agendamentos.

## Exceções

- Crie exceções de domínio específicas e semânticas (ex.: `RegraNegocioException`, `AcessoNegadoPerfilException`, `DocumentoJaAprovadoException`, `RecursoNaoEncontradoException`).
- Capture sempre a exceção mais específica possível. Nunca use `catch (Exception e)` vazio nem silencie falhas.
- Preserve a exceção original ao encapsulá-la: `throw new IntegracaoCepException("Falha ao consultar CEP", ex);`.
- Centralize o tratamento de erros HTTP e mensagens amigáveis em um `@ControllerAdvice` global.

## Persistência e Regras do Domínio

- **Proibição de exclusão física:** Nunca chame `repository.delete(...)` ou `deleteById(...)`. Toda inativação deve ocorrer via atualização de status (`SUSPENSO`, `CANCELADO`, `INATIVO`, `ARQUIVADO`), respeitando a permissão da conta `app_tdah_user` (`ADR 0002` e `ADR 0004`).
- **Ausência de métricas:** Nunca crie campos, métodos ou queries que calculem notas, pontuações, rankings ou relatórios de desempenho individual (`RNF02`).
- **Auditoria obrigatória:** Toda operação de criação, edição ou mudança de status deve registrar evento na `AuditoriaService` informando entidade, ID, operação, autor e data/hora.
- Use `@Transactional` nos métodos de serviço que alteram estado e `@Transactional(readOnly = true)` nos métodos de consulta.

## Segurança e LGPD

- Nunca coloque senhas, chaves ou credenciais no código-fonte; leia de variáveis de ambiente no `application.yml`.
- Valide explicitamente o perfil (`RBAC`) e o vínculo do usuário autenticado antes de retornar dados ou arquivos (`RS002`, `RS003`, `RS004`).
- Sirva documentos probatórios (laudos, históricos, relatórios) exclusivamente via streaming autenticado (`Resource` / `ResponseEntity<InputStreamResource>`), sem links públicos estáticos (`ADR 0003`).
- Nunca registre CPF, laudos médicos, conteúdos de chamados confidenciais, senhas ou tokens em arquivos de log (`Logger`).

## Testes

- Escreva testes unitários (JUnit 5 + Mockito) para regras de negócio e testes de integração para fluxos críticos e permissões RBAC.
- Nomeie testes descrevendo o cenário e o resultado esperado: `deveBloquearInativacaoDeResponsavelQuandoHouverAlunoAtivo`.
- Estruture cada teste em três blocos claros: **Preparar** (*Arrange*), **Executar** (*Act*) e **Verificar** (*Assert*).
- Teste explicitamente bloqueios de perfil (ex.: perfil `CRIANCA` tentando acessar guias de pais ou editar cadastro) e regras temporais (trava de 24 horas no agendamento).

## Antes de concluir

- [ ] Os testes unitários e de integração passam.
- [ ] Nenhuma entidade usa exclusão física (`delete`).
- [ ] Nenhum dado sensível (CPF, laudos, senhas) é exposto em logs ou URLs públicas.
- [ ] Nenhuma métrica de nota, pontuação ou ranking foi introduzida.
- [ ] Não há imports, variáveis ou métodos sem uso.