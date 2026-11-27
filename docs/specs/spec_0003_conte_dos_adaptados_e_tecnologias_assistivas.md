# Spec 0003: Conteúdos Adaptados e Tecnologias Assistivas

- **PRD:** [0001 - Sistema de Apoio a Alunos com TDAH e Discalculia](../prd/0001-sistema-apoio-tdah-discalculia.md)
- **Requisitos Cobertos:** RF005, RF006, RNF01, RNF02, RNF04, RS004

## 1. Visão Geral

Especifica o catálogo de recursos pedagógicos adaptados (vídeos, PDFs e jogos educativos) e o painel individual de tecnologias assistivas voltadas especificamente às barreiras de aprendizagem do TDAH e da Discalculia.

## 2. Catálogo de Conteúdos Didáticos Adaptados (RF005)

### 2.1 Modelo de Dados

- `id`: Integer (PK)
- `titulo`: String (obrigatório).
- `tipo_midia`: Integer (`1 - Vídeo`, `2 - Documento PDF`, `3 - Jogo Educativo`).
- `foco_conteudo`: Integer (`1 - TDAH`, `2 - Discalculia`, `3 - Geral`).
- `recurso_reproducao`: String (caminho do arquivo armazenado ou URL de incorporação).
- `componente_assistivo_vinculado`: String (identificador do recurso assistivo associado ao material, ex.: suporte visual/calculadora).
- `status`: Integer (`1 - Ativo`, `2 - Inativo`).

### 2.2 Regras de Exibição e Consumo

- **Reprodução Integrada (_Embedded_):** Todos os vídeos, visualizadores de PDF e jogos educativos devem ser executados diretamente dentro da interface da plataforma, sem redirecionamentos para sites externos.
- **Ausência Total de Avaliação:** O módulo de jogos e materiais não deve registrar, calcular ou exibir pontuações, estrelas, notas, tempos limite regressivos ou relatórios de progresso/desempenho do aluno.
- **Visibilidade por Perfil:** Alunos e responsáveis visualizam apenas materiais com `status = 1 (Ativo)`.

### 2.3 Gestão Editorial (Equipe Multidisciplinar / Administradores)

- Apenas usuários da **Equipe Multidisciplinar** ou **Administradores** autorizados podem criar, editar ou inativar conteúdos.
- Toda edição (título, arquivo/URL, foco ou componente assistivo) registra histórico com autor, data e hora.
- A exclusão física é proibida; conteúdos descontinuados recebem `status = 2 (Inativo)`.
- **Pesquisa:** Filtros combináveis por `titulo`, `tipo_midia`, `foco_conteudo` e `status`.

## 3. Painel de Tecnologias Assistivas (RF006)

### 3.1 Modelo de Dados

- `id`: Integer (PK)
- `aluno_id`: Integer (FK única para Perfil Criança).
- `alto_contraste`: Boolean (padrão `false`).
- `fonte_espacamento`: Integer (níveis de tamanho de fonte e espaçamento entre linhas/letras, ex.: Padrão, Grande, Maior).
- `leitor_texto_voz`: Boolean (habilita _Text-to-Speech_ nos textos dos materiais; padrão `false`).
- `suporte_visual_calculadora`: Boolean (habilita calculadora e apoio visual numérico nos materiais vinculados; padrão `false`).

### 3.2 Regras de Funcionamento

- **Escopo Restrito:** O painel deve disponibilizar estritamente os quatro recursos listados acima, focados no apoio ao TDAH e à Discalculia.
- **Persistência Automática:** Ao salvar as preferências, as configurações são persistidas no perfil do aluno e aplicadas automaticamente em todas as sessões futuras imediatamente após o login.
- **Permissão de Alteração:** Tanto o perfil **Criança** quanto o perfil **Pais** vinculado podem alterar e salvar as preferências a qualquer momento.
