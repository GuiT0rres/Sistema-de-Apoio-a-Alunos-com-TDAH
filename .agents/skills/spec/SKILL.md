---
name: spec
description: Como escrever especificações de funcionalidade neste projeto Java (Spring Boot) e PostgreSQL. Use ao criar ou alterar uma spec em docs/specs/, ou antes de implementar uma funcionalidade que ainda não tem spec.
---

# Spec

Uma spec diz como uma funcionalidade será construída, com detalhes suficientes para implementá-la sem adivinhar. O que o produto deve fazer fica no PRD (`docs/prd/`), e o motivo das decisões estruturais, nos ADRs (`docs/adr/`).

## Quando escrever

- Escreva a spec antes do código, para toda funcionalidade nova.
- Altere a spec no mesmo trabalho em que o comportamento mudar, para que ela não contradiga o código.
- Correções pequenas, que apenas fazem o código cumprir a spec, não exigem alteração.

## Arquivo

Caminho: `docs/specs/NNNN-titulo-em-kebab-case.md`, com o próximo número livre de 4 dígitos. A numeração indica a ordem de implementação: uma spec só depende de specs com número menor.

## Modelo

Inclua apenas as seções que se aplicam à funcionalidade.

```markdown
# Spec NNNN: Título

- **Status:** Proposto
- **Requisitos:** RFxxx, RNFxx, RSxxx do [PRD 0002](../prd/0002-sistema-apoio-tdah-discalculia.md)
- **Decisões:** [ADR NNNN](../adr/arquivo.md)
- **Depende de:** [Spec NNNN](arquivo.md)

## Modelo `NomeEntidade` (Tabela `apoio.nome_tabela`)
Tabela com campo, tipo Java/PostgreSQL, constraints (`PK`, `FK`, `UNIQUE`, `CHECK`), índices e regras de inativação lógica (sem `DELETE` físico).

## `NomeService`
Tabela com assinatura do método, regras de negócio, registro obrigatório na `AuditoriaService` e exceções de domínio lançadas.

## DTOs (`Request` / `Response`)
Definição dos `records` Java e suas anotações de validação (`Bean Validation`), garantindo proteção contra *Mass Assignment*.

## Rotas (`@RequestMapping("/caminho")`)
Tabela com rota, método HTTP, controller/método, perfis autorizados (`PAIS`, `CRIANCA`, `EQUIPE_MULTIDISCIPLINAR`, `ADMIN`) e regras de vínculo.

## Comportamento e Interface
O fluxo de cada tela/endpoint, caminhos de erro, adaptações de baixa carga cognitiva para TDAH (`RNF01`) e confirmação de ausência de métricas/notas (`RNF02`).

## Testes
- [ ] Comportamento verificável (caminhos felizes, erros de validação, bloqueios RBAC entre perfis e inativação lógica).
```

Omita as linhas de cabeçalho que não se aplicarem, como **Requisitos** em uma funcionalidade sem RF no PRD.

## Status

- `Proposto`: a spec ainda não foi implementada por completo.
- `Implementado`: o código e os testes cumprem a spec.

Marque um item de teste com `[x]` somente quando existir um teste automatizado que o cubra e a suíte estiver passando.

## Regras

- Siga `docs/arquitetura.md`: cada regra de negócio, validação de vínculo e gravação de auditoria é especificada no `Service`, nunca no `Controller` ou no template HTML.
- Cite os requisitos atendidos (`RF`, `RNF`, `RS`). Se a funcionalidade mudar o que o produto faz e o requisito não existir, atualize o PRD primeiro.
- Se a spec exigir uma decisão difícil de reverter (como alterações de schema DDL, triggers ou permissões no PostgreSQL), escreva antes um ADR. Não repita o raciocínio dele aqui.
- Descreva contratos completos: colunas, constraints, tipos, assinaturas de métodos, DTOs, rotas, status HTTP e exceções. Inclua trechos de código apenas quando esclarecerem uma regra.
- Garanta explicitamente as invariantes do domínio: ausência de notas/pontuações (`RNF02`), inativação via `status` sem exclusão física (`ADR 0004`), trilha de auditoria e entrega autenticada de arquivos (`ADR 0003`).
- Cubra nos testes os caminhos de erro, limites de domínio e, nas rotas protegidas, os cenários de cada perfil (`PAIS`, `CRIANCA`, `EQUIPE_MULTIDISCIPLINAR`) e usuários sem vínculo.
- Ao criar uma nova spec, adicione o link dela no cabeçalho do PRD correspondente.