# PRD 0001: Sistema de Apoio a Alunos com TDAH e Discalculia

- **Status:** Rascunho
- **Data:** 2026-11-26
- **Base de Requisitos:** Documento de Requisitos – Sistema de Apoio a Alunos com TDAH (Centro Universitário Cesmac)[cite: 1, 2]

## Objetivo

Oferecer uma plataforma educacional web gratuita, segura e adaptada para auxiliar no processo de aprendizagem de alunos do Ensino Fundamental II (5º ao 9º ano) diagnosticados especificamente com TDAH e Discalculia. O sistema fundamenta-se na disponibilização de materiais didáticos adaptados e no suporte qualitativo e acolhedor prestado por uma equipe multidisciplinar, sem a utilização de notas, pontuações, rankings ou relatórios de desempenho[cite: 2].

## Perfis de uso

| Perfil                       | Quem é                                                                                                           | O que precisa fazer                                                                                                                                                                                                                                                         |
| ---------------------------- | ---------------------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| **Pais (Responsável Legal)** | Responsável vinculado obrigatoriamente ao aluno, com CPF validado e consentimento explícito (LGPD/ECA)           | Realizar seu próprio cadastro e o do aluno, submeter documentos probatórios, configurar preferências assistivas, abrir chamados de suporte, agendar sessões virtuais, visualizar notificações e consultar a Central de Guias para Pais                                      |
| **Criança (Aluno)**          | Estudante do 5º ao 9º ano diagnosticado com TDAH e/ou Discalculia, vinculado a um perfil Pais                    | Consumir conteúdos didáticos adaptados integrados na plataforma, personalizar suas tecnologias assistivas, enviar solicitações de suporte, participar de sessões virtuais agendadas e visualizar notificações simplificadas                                                 |
| **Equipe Multidisciplinar**  | Especialistas ativos com registro profissional obrigatório (Psicólogo/CRP, Pediatra/CRM ou Outros Especialistas) | Validar e emitir parecer sobre os cadastros e documentos probatórios, gerenciar e publicar conteúdos didáticos adaptados, responder e atualizar status de chamados confidenciais, gerenciar disponibilidade e sessões virtuais, e redigir/publicar guias para pais[cite: 2] |

## Requisitos funcionais

### Cadastros e Validação Documental

- **RF001 (Cadastro de Aluno – Perfil Criança):** Permite cadastrar alunos com Nome, Data de Nascimento (`xx/xx/xxxx`), Ano Escolar (obrigatoriamente entre `5` e `9`), E-mail do Responsável, vínculos obrigatórios aos arquivos de Histórico Escolar, Laudo Psicológico e Relatório Psicológico de Orientação, e Status (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`). Todo registro deve estar associado ao ID de um perfil Pais. Alterações são restritas a utilizadores autorizados (Pais ou Equipe Multidisciplinar) com log de histórico (autor, operação, data e hora). Não há exclusão física (apenas alteração de Status). Permite pesquisa por Nome, Ano Escolar e Status.
- **RF002 (Cadastro de Responsável – Perfil Pais):** Permite cadastrar responsáveis com CPF (com algoritmo de validação de dígitos verificadores), Nome Completo, E-mail, Contato `(xx)xxxxx-xxxx`, Endereço completo (CEP com preenchimento automático via webservice externo como ViaCEP, Logradouro, Número, Bairro, Município, UF) e Status (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`). Alterações podem ser feitas pelo próprio responsável ou utilizadores autorizados, mantendo histórico com autor, data e hora. Sem exclusão física; inativação via Status é permitida apenas se não houver aluno ativo vinculado. Permite pesquisa por Nome Completo, CPF e E-mail.
- **RF003 (Cadastro de Profissional – Perfil Equipe Multidisciplinar):** Permite cadastrar especialistas com Nome Completo, CPF (com validação de dígitos verificadores), E-mail Profissional, Registro Profissional/Conselho obrigatório (ex.: CRP, CRM), Especialidade/Função (`1 - Psicólogo`, `2 - Pediatra`, `3 - Outros Especialistas` — que define o direcionamento automático de chamados), Contato `(xx)xxxxx-xxxx` e Status (`1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`). Alterações podem ser feitas por administradores autorizados ou pelo próprio profissional (dados de contato), registrando histórico com autor, data e hora. Sem exclusão física (inativação via Status). Permite pesquisa por Nome Completo, CPF, Registro Profissional, Especialidade e Status.
- **RF004 (Submissão e Análise Probatória de Documentos):** Gerencia o envio obrigatório dos três arquivos PDF (Histórico Escolar, Laudo Psicológico e Relatório Psicológico de Orientação) vinculados ao ID do Aluno, registrando Data de Submissão e Parecer da Validação. O envio completo muda o cadastro do aluno de _Pendente_ para _Em Análise_, permitindo que a Equipe Multidisciplinar emita parecer de aprovação (liberando o acesso) ou rejeição fundamentada. Após aprovação, documentos não podem ser alterados, salvo mediante solicitação de reavaliação. Permite filtrar cadastros pendentes de validação documental.

### Conteúdos Adaptados e Tecnologias Assistivas

- **RF005 (Conteúdos Didáticos Adaptados):** Disponibiliza catálogo com Título do Material, Tipo de Mídia (`1 - Vídeo`, `2 - Documento PDF`, `3 - Jogo Educativo`), Foco do Conteúdo (`1 - TDAH`, `2 - Discalculia`, `3 - Geral`), Ficheiro/URL de Reprodução, Componente de Tecnologia Assistiva Vinculado e Status (`1 - Ativo`, `2 - Inativo`). Os conteúdos são exibidos de forma integrada (_embedded_) na plataforma, sem redirecionamentos externos e sem registro de notas, pontuações ou relatórios de desempenho. Apenas Equipe Multidisciplinar ou Administradores autorizados podem alterar materiais (mantendo histórico com autor, data e hora) ou inativá-los (sem exclusão física). Permite pesquisa por Título, Tipo de Mídia, Foco e Status.
- **RF006 (Tecnologias Assistivas):** Disponibiliza painel de personalização vinculado ao ID do Aluno contendo estritamente: Modo de Alto Contraste (Booleano), Ajuste de Fonte e Espaçamento (Inteiro), Leitor de Texto por Voz / _Text-to-Speech_ (Booleano) e Ferramenta de Suporte Visual/Calculadora para Discalculia (Booleano). As preferências são salvas e carregadas automaticamente no login, podendo ser modificadas a qualquer momento pelos perfis Pais ou Criança. Não se aplica pesquisa.

### Suporte, Agendamento e Orientação

- **RF007 (Canal de Suporte e Comunicação):** Permite o envio de chamados (ID do Chamado, ID do Remetente Pais/Aluno, Especialidade Alvo: `1 - Psicologia`, `2 - Pediatria`, `3 - Outros Especialistas`, Assunto, Mensagem/Histórico de Comunicação, Ficheiro Anexo e Status: `1 - Aberto`, `2 - Em Atendimento`, `3 - Concluído`). O chamado é direcionado automaticamente para a fila da especialidade selecionada, e o conteúdo permanece estritamente confidencial entre o remetente e o profissional designado. Apenas o profissional encarregado altera o Status ou inclui réplicas, registrando histórico (autor, data e hora). Não há exclusão física de mensagens ou chamados. Permite filtrar por Status, Especialidade Alvo, Período (Data) e Aluno vinculado.
- **RF008 (Agendamento de Sessões Virtuais):** Gerencia solicitações de sessões orientativas virtuais entre Pais/Alunos e profissionais ativos da Equipe Multidisciplinar conforme disponibilidade informada, registrando ID do Agendamento, ID do Solicitante, ID do Profissional, Data e Hora da Sessão, Link da Sala Virtual e Status (`1 - Solicitado`, `2 - Confirmado`, `3 - Realizado`, `4 - Cancelado`). As sessões têm caráter exclusivamente orientativo e não geram relatórios de avaliação individual. Remarcações ou alterações de status podem ser feitas pelos pais ou pelo profissional responsável até 24 horas antes do horário agendado, com registro de histórico (autor, data e hora). Não há exclusão física (cancelamento via Status). Permite filtrar por Aluno, Profissional, Intervalo de Datas e Status.
- **RF009 (Notificações e Alertas Adaptados):** Emite notificações internas (ID da Notificação, ID do Destinatário, Categoria: `1 - Novo Conteúdo Adaptado`, `2 - Resposta de Suporte`, `3 - Lembrete de Agendamento`, Título, Mensagem Curta, Status de Leitura: `0 - Não Lida`, `1 - Lida`, e Data/Hora de Envio). Para o perfil Criança, a interface deve ser simplificada, com ícones claros e texto objetivo, sem poluição visual. Permite apenas atualizar o Status de Leitura ao visualizar, ocultar/limpar notificações antigas do painel e filtrar por Categoria e Status de Leitura.
- **RF010 (Central de Guias e Orientações para Pais):** Módulo exclusivo para consulta dos perfis Pais e Equipe Multidisciplinar (vedado ao perfil Criança), reunindo artigos e guias sem expor dados individuais de alunos. Contém ID do Guia, Título, Categoria do Tema (`1 - Estratégias para TDAH na Rotina`, `2 - Suporte à Discalculia no Lar`, `3 - Direitos e Acessibilidade`), Conteúdo Textual / Ficheiro Anexo (PDF ou artigo), ID do Autor (Profissional) e Status de Publicação (`1 - Rascunho`, `2 - Publicado`, `3 - Arquivado`). Profissionais da equipe multidisciplinar podem editar textos/anexos e arquivar artigos (sem exclusão física). Permite pesquisa por Título, Categoria do Tema e Autor[cite: 2].

## Requisitos não funcionais e de segurança

### Requisitos Não Funcionais

- **RNF01 (Usabilidade e Baixa Carga Cognitiva – TDAH) [Essencial]:** Interface limpa, com navegação previsível, poucos estímulos visuais simultâneos, dicas (_hints_) e glossários objetivos para não dispersar crianças com TDAH.
- **RNF02 (Adequação Pedagógica – Ausência de Métricas) [Essencial]:** O sistema não deve exibir rankings, pontuações comparativas, cronômetros regressivos de pressão ou relatórios de desempenho em nenhuma tela voltada ao aluno ou responsável.
- **RNF03 (Conformidade Legal – LGPD e ECA) [Essencial]:** Tratamento rigoroso de dados pessoais de menores de idade e documentos médicos sensíveis (laudos e relatórios psicológicos), exigindo consentimento explícito dos pais/responsáveis.
- **RNF04 (Desempenho e Reprodução Multimídia) [Importante]:** Carregamento fluido dos conteúdos embarcados (vídeos, PDFs e jogos educativos) sem travamentos em navegadores web padrão e dispositivos modestos.
- **RNF05 (Gratuidade e Disponibilidade) [Essencial]:** A plataforma deve operar sem qualquer módulo de cobrança, assinatura ou anúncios externos, mantendo disponibilidade contínua para acesso via web[cite: 2].

### Requisitos de Segurança

- **RS001 (Identificação Única no Cadastro):** Evitar homônimos ou vinculação errada entre responsável e aluno usando validação única de CPF do responsável e ID interno do aluno.
- **RS002 (Proteção e Criptografia de Laudos – Upload/Armazenamento):** Impedir acesso não autorizado aos arquivos de histórico escolar, laudo psicológico e relatório de orientação via URL direta, exigindo autenticação e controle de permissão por perfil.
- **RS003 (Sigilo no Canal de Suporte):** Garantir que as mensagens e anexos trocados no RF007 e as salas virtuais do RF008 sejam acessíveis exclusivamente ao responsável/aluno solicitante e ao especialista designado.
- **RS004 (Controle de Acesso Baseado em Perfis – RBAC):** Impedir que o perfil Criança acesse funcionalidades exclusivas de Pais (alteração de cadastro/documentos) ou da Equipe Multidisciplinar (aprovação de laudos, publicação de guias)[cite: 2].

## Fora do escopo desta versão

- Atendimento a outros anos escolares fora do Ensino Fundamental II (5º ao 9º ano) ou a outras condições clínicas além de TDAH e Discalculia
- Integrações com sistemas de gestão acadêmica externos (como diário de classe das escolas de origem dos alunos)
- Relatórios de desempenho, acompanhamento de notas, pontuações de jogos, rankings, cronômetros regressivos de pressão ou relatórios de avaliação individual após sessões virtuais
- Exclusão física de cadastros, documentos, conteúdos didáticos, chamados de suporte, agendamentos ou guias
- Módulos de cobrança, assinatura ou exibição de anúncios externos[cite: 2]

## Critérios de conclusão

1. **Fluxo de Cadastro e Homologação:** Um responsável consegue realizar seu cadastro (com validação de CPF e preenchimento de endereço por CEP), consentir com os termos (LGPD/ECA), vincular um aluno do 5º ao 9º ano e anexar os 3 PDFs obrigatórios; um profissional da Equipe Multidisciplinar consegue analisar os documentos e aprovar o cadastro para liberar o acesso.
2. **Consumo Adaptado sem Métricas:** Um aluno ativo consegue acessar conteúdos integrados (vídeo, PDF, jogo educativo) e personalizar suas tecnologias assistivas (alto contraste, fonte/espaçamento, leitor por voz e suporte visual/calculadora) com persistência entre sessões, sem qualquer exibição de notas, pontuações ou cronômetros de pressão.
3. **Suporte Confidencial e Agendamento:** Pais e alunos conseguem abrir chamados direcionados por especialidade e agendar sessões virtuais com profissionais ativos, garantindo sigilo estrito entre solicitante e especialista designado e respeito à trava de 24 horas para remarcações.
4. **Comunicação e Orientações às Famílias:** Usuários recebem notificações adaptadas por categoria (com interface simplificada para o perfil Criança), e responsáveis consultam guias publicados na Central de Guias sem acesso do perfil Criança.
5. **Segurança e Integridade:** O controle de acesso por perfil (RBAC) bloqueia ações não autorizadas, os arquivos probatórios não são acessíveis por URL pública direta e nenhuma operação realiza exclusão física, mantendo logs de auditoria (autor, data e hora) nas alterações[cite: 2].
