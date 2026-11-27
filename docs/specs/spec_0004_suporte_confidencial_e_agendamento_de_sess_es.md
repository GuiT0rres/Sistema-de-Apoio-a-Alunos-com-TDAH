# Spec 0004: Canal de Suporte Confidencial e Agendamento de Sessões

- **PRD:** [0001 - Sistema de Apoio a Alunos com TDAH e Discalculia](../prd/0001-sistema-apoio-tdah-discalculia.md)
- **Requisitos Cobertos:** RF007, RF008, RNF02, RNF03, RS002, RS003

## 1. Visão Geral

Especifica os canais de comunicação assíncrona (chamados de suporte) e síncrona (sessões virtuais de orientação) entre as famílias/alunos e os especialistas da Equipe Multidisciplinar.

## 2. Canal de Suporte e Comunicação (RF007)

### 2.1 Modelo de Dados

- **Chamado:**
  - `id`: Integer (PK)
  - `remetente_id`: Integer (FK para Pais ou Aluno solicitante).
  - `aluno_id`: Integer (FK para o aluno relacionado ao atendimento).
  - `especialidade_alvo`: Integer (`1 - Psicologia`, `2 - Pediatria`, `3 - Outros Especialistas`).
  - `profissional_designado_id`: Integer (FK para Profissional da especialidade alvo).
  - `assunto`: String (obrigatório).
  - `status`: Integer (`1 - Aberto`, `2 - Em Atendimento`, `3 - Concluído`).
- **Mensagem / Histórico de Comunicação:**
  - `id`: Integer (PK)
  - `chamado_id`: Integer (FK)
  - `autor_id`: Integer (FK)
  - `conteudo`: Text (obrigatório).
  - `ficheiro_anexo`: String (caminho privado opcional).
  - `criado_em`: DateTime.

### 2.2 Regras de Negócio e Sigilo

- **Roteamento Automático:** Ao abrir um chamado, a `especialidade_alvo` direciona automaticamente a solicitação para a fila de atendimento dos profissionais ativos com aquela especialidade.
- **Confidencialidade Estrita (RS003):** Apenas o remetente (Pais/Aluno) e o profissional designado têm permissão de leitura sobre o histórico de mensagens e download dos anexos. Outros profissionais ou famílias não visualizam o conteúdo.
- **Controle de Fluxo:** Somente o profissional designado pode alterar o `status` do chamado (`Aberto` -> `Em Atendimento` -> `Concluído`). Todas as respostas e mudanças de status registram autor, data e hora.
- **Integridade:** Não há exclusão física de mensagens ou chamados concluídos.
- **Pesquisa:** Filtros por `status`, `especialidade_alvo`, período (`data`) e `aluno_id`.

## 3. Agendamento de Sessões Virtuais (RF008)

### 3.1 Modelo de Dados

- `id`: Integer (PK)
- `solicitante_id`: Integer (FK para Pais ou Aluno).
- `aluno_id`: Integer (FK para Perfil Criança).
- `profissional_id`: Integer (FK para Profissional com `status = 2 - Ativo`).
- `data_hora_sessao`: DateTime (obrigatório, vinculado a horário previamente disponibilizado pelo profissional).
- `link_sala_virtual`: String (acessível exclusivamente ao solicitante e ao profissional designado).
- `status`: Integer (`1 - Solicitado`, `2 - Confirmado`, `3 - Realizado`, `4 - Cancelado`).

### 3.2 Regras de Negócio

- **Direcionamento:** O solicitante escolhe entre os profissionais ativos conforme a grade de disponibilidade informada na plataforma.
- **Caráter Orientativo (RNF02):** As sessões têm finalidade exclusiva de orientação e acolhimento. O sistema não deve gerar nem armazenar relatórios de avaliação individual após a realização da sessão.
- **Regra das 24 Horas:** Remarcações de data/hora ou alterações de status (como cancelamento) só podem ser realizadas pelos pais ou pelo profissional responsável com antecedência mínima de **24 horas** em relação ao `data_hora_sessao`.
- **Auditoria e Cancelamento:** Toda alteração registra autor, data e hora no histórico. O cancelamento altera o `status` para `4 - Cancelado`, sem exclusão física do registro.
- **Pesquisa:** Filtros por `aluno_id`, `profissional_id`, intervalo de datas e `status`.
