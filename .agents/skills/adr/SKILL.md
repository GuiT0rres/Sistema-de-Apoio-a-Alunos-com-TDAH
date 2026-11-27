---
name: adr
description: Como escrever decisões de arquitetura neste projeto Java (Spring Boot) e PostgreSQL. Use ao criar, aceitar ou substituir um ADR em docs/adr/, ou quando uma mudança contrariar ou exigir uma decisão de arquitetura.
---

# ADR

Um ADR registra uma decisão arquitetural e o motivo dela, para que ninguém precise adivinhar depois. As regras do dia a dia ficam em `docs/arquitetura.md`, e o ADR explica por que elas existem.

## Quando escrever

- Escreva um ADR quando a decisão for difícil de reverter, tiver alternativas reais ou afetar várias partes do projeto (ex.: escolha de stack Java/Spring Boot, modelagem DDL do PostgreSQL, triggers, contas/permissões de banco, custódia segura de laudos em PDF ou política sem exclusão física).
- Não escreva para escolhas locais e fáceis de trocar, nem para detalhes específicos de um caso de uso, que ficam nas specs (`docs/specs/`).
- Se uma mudança contrariar um ADR aceito, pare e proponha um novo ADR antes de alterar o código ou o esquema do banco.

## Arquivo

- Caminho: `docs/adr/NNNN-titulo-em-kebab-case.md`.
- Use o próximo número livre, com 4 dígitos. Não reaproveite números.
- Um ADR trata de uma única decisão.

## Modelo

```markdown
# ADR NNNN: Título da decisão

- **Status:** Proposto
- **Data:** AAAA-MM-DD

## Contexto

O problema, as restrições de domínio (como LGPD/ECA, RBAC, baixa carga cognitiva ou ausência de métricas) e as alternativas que importam.

## Decisão

O que foi decidido, de forma afirmativa, técnica e verificável (incluindo scripts DDL, políticas de segurança ou contratos estruturais, quando aplicável).

## Consequências

- **Positivas:** Os ganhos técnicos, pedagógicos ou de segurança obtidos.
- **Negativas:** Os custos e trade-offs aceitos com a decisão.
```

## Status

- `Proposto`: aguardando a decisão da pessoa responsável. Um agente sempre cria o ADR com este status.
- `Aceito`: a decisão está valendo.
- `Substituído por [ADR NNNN](arquivo.md)`: a decisão deixou de valer.

## Regras

- Não reescreva a decisão de um ADR aceito. Crie outro ADR e altere apenas o status do antigo.
- Registre em **Consequências** ao menos um custo ou limitação aceita. Se não houver custo nem alternativa, provavelmente não é preciso um ADR.
- Escreva no presente, de forma objetiva, sem narrar a discussão que levou à decisão.
- Verifique se a decisão respeita os pilares do projeto: gratuidade (`RNF05`), ausência de métricas avaliativas (`RNF02`), conformidade LGPD/ECA (`RNF03`), custódia privada de arquivos (`RS002`) e inativação lógica sem `DELETE` físico.
- Use links relativos para os ADRs, specs e PRDs relacionados.
- Atualize `docs/arquitetura.md`, `state.md` e as specs afetadas quando a decisão mudar uma regra estrutural.