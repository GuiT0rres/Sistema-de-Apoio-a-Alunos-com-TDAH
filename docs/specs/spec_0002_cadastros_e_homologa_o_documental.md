# Spec 0002: Cadastros e Validação Documental

- **PRD:** [0001 - Sistema de Apoio a Alunos com TDAH e Discalculia](../prd/0001-sistema-apoio-tdah-discalculia.md)
- **Requisitos Cobertos:** RF001, RF002, RF003, RF004, RNF03, RS001, RS002, RS004

## 1. Visão Geral

Especifica o modelo de dados, regras de preenchimento, fluxo de submissão documental e processo de homologação pela Equipe Multidisciplinar para liberação de acesso à plataforma.

## 2. Entidades e Regras de Negócio

### 2.1 Perfil Pais / Responsável Legal (RF002)

- **Atributos:**
  - `id`: Integer (PK)
  - `cpf`: String (`xxx.xxx.xxx-xx`) — único, obrigatório, validado por algoritmo de dígitos verificadores.
  - `nome_completo`: String (obrigatório).
  - `email`: String (obrigatório, único para autenticação).
  - `contato`: String (`(xx)xxxxx-xxxx`, obrigatório).
  - `cep`: String (consulta automática via webservice externo para preencher logradouro, bairro, município e UF).
  - `logradouro`, `numero`, `bairro`, `municipio`, `uf`: String (obrigatórios).
  - `consentimento_lgpd_eca`: Boolean (obrigatório `true` no cadastro).
  - `status`: Integer (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`).
- **Operações:**
  - **Alteração:** Permitida ao próprio responsável ou utilizadores autorizados, gerando registro de histórico (autor, operação, data/hora).
  - **Inativação:** Alteração de `status` permitida somente se **não** existir nenhum aluno com status `2 - Ativo` vinculado a este responsável.
  - **Pesquisa:** Filtros por `nome_completo`, `cpf` e `email`.

### 2.2 Perfil Criança / Aluno (RF001)

- **Atributos:**
  - `id`: Integer (PK)
  - `responsavel_id`: Integer (FK obrigatória para Perfil Pais).
  - `nome`: String (obrigatório).
  - `data_nascimento`: Date (`xx/xx/XXXX`, obrigatório).
  - `ano_escolar`: Integer (obrigatório; aceita estritamente valores inteiros de `5` a `9`).
  - `email_responsavel`: String (herdado/vinculado ao responsável).
  - `historico_escolar`: String (caminho privado do PDF).
  - `laudo_psicologico`: String (caminho privado do PDF).
  - `relatorio_psicologico_orientacao`: String (caminho privado do PDF).
  - `status`: Integer (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`).
- **Operações:**
  - **Alteração:** Restrita ao perfil **Pais** vinculado ou à **Equipe Multidisciplinar**. O perfil **Criança** não tem permissão de edição. Registra histórico (autor, operação, data/hora).
  - **Inativação:** Via alteração de `status`, mantendo histórico.
  - **Pesquisa:** Filtros por `nome`, `ano_escolar` e `status`.

### 2.3 Perfil Equipe Multidisciplinar (RF003)

- **Atributos:**
  - `id`: Integer (PK)
  - `nome_completo`: String (obrigatório).
  - `cpf`: String (`xxx.xxx.xxx-xx`, obrigatório, único, validação de dígitos verificadores).
  - `email_profissional`: String (obrigatório).
  - `registro_profissional`: String (obrigatório — ex.: CRP, CRM).
  - `especialidade`: Integer (`1 - Psicólogo`, `2 - Pediatra`, `3 - Outros Especialistas`).
  - `contato`: String (`(xx)xxxxx-xxxx`, obrigatório).
  - `status`: Integer (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`).
- **Operações:**
  - **Alteração:** Administradores autorizados podem editar todos os campos; o próprio profissional pode editar dados de contato. Gera log de auditoria.
  - **Inativação:** Via alteração de `status`.
  - **Pesquisa:** Filtros por `nome_completo`, `cpf`, `registro_profissional`, `especialidade` e `status`.

## 3. Fluxo de Validação Documental (RF004)

1. **Submissão:**
   - O responsável realiza o upload dos 3 arquivos obrigatórios em formato PDF: Histórico Escolar, Laudo Psicológico e Relatório Psicológico de Orientação.
   - Enquanto faltarem arquivos, o cadastro permanece em estado parcial/pendente. Assim que os 3 PDFs são enviados, registra-se a `data_submissao` e a etapa documental muda para **Em Análise**.
2. **Análise e Parecer:**
   - A Equipe Multidisciplinar filtra cadastros com documentos pendentes de validação.
   - O profissional acessa os PDFs de forma autenticada (sem link público) e registra um `parecer_validacao` (String obrigatória):
     - **Aprovação:** Altera o status da conta para `2 - Ativo` e libera o acesso completo do aluno e do responsável à plataforma.
     - **Rejeição Fundamentada:** Mantém o acesso bloqueado e notifica o responsável com a justificativa do parecer para correção.
3. **Bloqueio Pós-Aprovação:**
   - Documentos aprovados tornam-se imutáveis. Qualquer substituição posterior exige a abertura de uma solicitação formal de reavaliação.
