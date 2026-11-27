# Spec 0005: Notificações Adaptadas e Central de Guias para Pais

- **PRD:** [0001 - Sistema de Apoio a Alunos com TDAH e Discalculia](../prd/0001-sistema-apoio-tdah-discalculia.md)
- **Requisitos Cobertos:** RF009, RF010, RNF01, RNF03, RS004

## 1. Visão Geral

Especifica o sistema interno de notificações adaptadas para alunos e responsáveis, bem como o repositório editorial de guias e orientações pedagógicas destinado exclusivamente aos responsáveis e à equipe multidisciplinar.

## 2. Notificações e Alertas Adaptados (RF009)

### 2.1 Modelo de Dados

- `id`: Integer (PK)
- `destinatario_id`: Integer (FK para usuário destinatário).
- `categoria`: Integer (`1 - Novo Conteúdo Adaptado`, `2 - Resposta de Suporte`, `3 - Lembrete de Agendamento`).
- `titulo`: String (obrigatório).
- `mensagem_curta`: String (obrigatório).
- `status_leitura`: Boolean (`0 - Não Lida`, `1 - Lida`; padrão `0`).
- `ocultada`: Boolean (indica limpeza no painel do usuário sem apagar registros de origem; padrão `false`).
- `enviado_em`: DateTime.

### 2.2 Regras de Interface e Operação

- **Adaptação Cognitiva para TDAH:** Quando o destinatário possuir o perfil **Criança**, a renderização da notificação deve utilizar interface visual simplificada, ícones claros e texto curto e objetivo, evitando excesso de estímulos visuais simultâneos.
- **Imutabilidade de Conteúdo:** Nenhum usuário pode editar o título, categoria ou texto de uma notificação emitida. A única alteração de estado permitida é a marcação automática de `status_leitura = 1 (Lida)` quando o usuário visualiza o alerta.
- **Limpeza do Painel:** O usuário pode limpar/ocultar notificações antigas da sua visualização (`ocultada = true`), preservando os registros originais de suporte e agendamento.
- **Pesquisa:** Filtros por `categoria` e `status_leitura`.

## 3. Central de Guias e Orientações para Pais (RF010)

### 3.1 Modelo de Dados

- `id`: Integer (PK)
- `titulo`: String (obrigatório).
- `categoria_tema`: Integer (`1 - Estratégias para TDAH na Rotina`, `2 - Suporte à Discalculia no Lar`, `3 - Direitos e Acessibilidade`).
- `conteudo_textual`: Text (artigo orientativo).
- `ficheiro_anexo`: String (caminho opcional de PDF de apoio).
- `autor_id`: Integer (FK para Profissional da Equipe Multidisciplinar).
- `status_publicacao`: Integer (`1 - Rascunho`, `2 - Publicado`, `3 - Arquivado`).
- `atualizado_em`: DateTime.

### 3.2 Regras de Acesso e Publicação

- **Restrição de Perfil (RS004):** Módulo exclusivo para os perfis **Pais** e **Equipe Multidisciplinar**. O perfil **Criança** não possui acesso de leitura nem visualização deste módulo.
- **Privacidade:** Os guias reúnem boas práticas gerais de apoio pedagógico e **não** devem conter ou expor dados individuais de nenhum aluno.
- **Ciclo Editorial:**
  - Profissionais da Equipe Multidisciplinar criam guias (inicialmente como `1 - Rascunho`), editam textos/anexos e publicam (`2 - Publicado`).
  - Pais visualizam apenas guias com `status_publicacao = 2 (Publicado)`.
  - Não há exclusão física: para retirar um guia do ar, o profissional altera seu status para `3 - Arquivado`.
- **Pesquisa:** Filtros por `titulo`, `categoria_tema` e `autor_id`.
