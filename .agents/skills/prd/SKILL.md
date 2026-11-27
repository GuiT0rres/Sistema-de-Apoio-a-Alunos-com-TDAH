---
name: prd
description: Como escrever requisitos de produto neste projeto. Use ao criar ou alterar um PRD em docs/prd/, ou ao adicionar, mudar ou retirar requisitos e itens fora do escopo.
---

# PRD

Um PRD descreve o que o produto faz, para quem e por quê. Como construir fica nas specs (`docs/specs/`) e nos ADRs (`docs/adr/`).

## Quando escrever

- Crie um PRD para um produto ou uma nova versão com objetivo próprio.
- Altere o PRD existente quando o comportamento esperado do produto mudar.
- Mudanças internas de implementação (como detalhes de Java, Spring Boot ou PostgreSQL), sem efeito para quem usa, não entram no PRD.

## Arquivo

Caminho: `docs/prd/NNNN-titulo-em-kebab-case.md`, com o próximo número livre de 4 dígitos.

## Modelo

```markdown
# PRD NNNN: Título

- **Status:** Proposto
- **Data:** AAAA-MM-DD
- **Especificações:** links para as specs

## Objetivo

## Perfis de uso

| Perfil | Quem é | O que precisa fazer |
| ------ | ------ | ------------------- |

## Requisitos funcionais

### Área

- **RFxxx (Nome):** Comportamento observável, campos manipulados, regras de alteração, inativação e pesquisa.

## Requisitos não funcionais e de segurança

### Requisitos Não Funcionais

- **RNFxx (Tema) [Prioridade]:** Qualidade ou restrição operacional exigida.

### Requisitos de Segurança

- **RSxxx (Tema):** Perigo mitigado e controle exigido.

## Fora do escopo desta versão

## Critérios de conclusão
```

## Status

- `Proposto`: aguardando a decisão da pessoa responsável. Um agente sempre cria o PRD com este status.
- `Aceito`: os requisitos estão valendo.

## Regras

- Escreva requisitos verificáveis: cada um precisa poder virar ao menos um teste automatizado. Prefira comportamentos objetivos (ex.: "O campo Ano Escolar aceita apenas valores entre 5 e 9") a descrições vagas.
- Nomeie claramente o perfil envolvido (**Pais**, **Criança**, **Equipe Multidisciplinar** ou **Administrador**) e o comportamento esperado, sem citar tabelas SQL, classes Java, endpoints ou bibliotecas.
- Respeite as diretrizes inegociáveis do domínio: ausência de notas/pontuações/rankings (`RNF02`), conformidade LGPD/ECA (`RNF03`), gratuidade (`RNF05`) e inativação lógica sem exclusão física.
- Não renumere nem reaproveite identificadores `RFxxx`, `RNFxx` e `RSxxx`, pois as specs e matrizes de rastreabilidade os citam. Requisitos novos recebem o próximo número sequencial.
- Registre em "Fora do escopo desta versão" tudo aquilo que alguém poderia supor incluído (como integrações com diários de classe externos ou outros anos escolares).
- Não invente requisitos. Se o pedido ou documento de origem não definir um comportamento importante, pergunte à pessoa responsável.
- Ao alterar requisitos no PRD, atualize as specs correspondentes em `docs/specs/`.
