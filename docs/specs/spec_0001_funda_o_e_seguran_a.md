# Spec 0001: Fundação, Controle de Acesso e Segurança

- **PRD:** [0001 - Sistema de Apoio a Alunos com TDAH e Discalculia](../prd/0001-sistema-apoio-tdah-discalculia.md)
- **Requisitos Cobertos:** RNF01, RNF02, RNF03, RNF04, RNF05, RS001, RS002, RS003, RS004

## 1. Visão Geral e Restrições de Arquitetura

Esta especificação estabelece as fundações transversais, regras de negócio globais, restrições pedagógicas, conformidade legal e controles de segurança aplicáveis a todos os módulos da plataforma.

### 1.1 Diretrizes Pedagógicas e Operacionais

- **Gratuidade e Disponibilidade (RNF05):** A aplicação web não deve conter módulos de cobrança, planos de assinatura, gateways de pagamento ou espaços para anúncios externos.
- **Ausência de Métricas e Avaliações (RNF02):** É estritamente proibida a implementação de tabelas de notas, rankings, pontuações em jogos, cronômetros regressivos de pressão ou relatórios de avaliação/desempenho individual em qualquer tela destinada aos perfis **Criança** ou **Pais**, bem como ao término de sessões virtuais.
- **Usabilidade e Baixa Carga Cognitiva (RNF01):** As interfaces, especialmente as voltadas ao perfil **Criança**, devem manter layout limpo, navegação previsível, poucos estímulos visuais simultâneos, dicas contextuais (_hints_) e glossários objetivos.
- **Desempenho Multimídia (RNF04):** O carregamento de mídias embarcadas (vídeos, PDFs e jogos) deve ser otimizado para funcionar sem travamentos em navegadores web padrão e dispositivos com hardware modesto.

### 1.2 Conformidade Legal (LGPD e ECA - RNF03)

- O sistema manipula dados de menores de idade (Ensino Fundamental II: 5º ao 9º ano) e documentos clínicos/escolares sensíveis.
- É obrigatório coletar e registrar o consentimento expresso do perfil **Pais** (responsável legal) antes da submissão dos dados e documentos do aluno.

## 2. Controle de Acesso Baseado em Perfis (RBAC - RS004)

O sistema opera com três perfis principais (além de Administradores autorizados para gestão interna):

1. **Pais (Responsável Legal):**
   - Gerencia seu próprio cadastro e os dados cadastrais/documentais dos alunos vinculados ao seu ID.
   - Configura preferências de tecnologias assistivas do aluno.
   - Abre chamados de suporte, agenda sessões virtuais, visualiza notificações e consulta a Central de Guias para Pais.
2. **Criança (Aluno):**
   - Acesso **bloqueado** para alteração de dados cadastrais próprios ou de responsáveis, envio/substituição de documentos probatórios, acesso à Central de Guias para Pais (RF010) e funcionalidades administrativas/clínicas.
   - Pode consumir conteúdos didáticos ativos, personalizar suas tecnologias assistivas, abrir solicitações de suporte, participar de sessões virtuais agendadas e visualizar notificações simplificadas.
3. **Equipe Multidisciplinar:**
   - Profissionais com registro em conselho de classe validado (Psicólogos, Pediatras, Outros Especialistas).
   - Analisa documentos e emite parecer de validação cadastral.
   - Gerencia conteúdos didáticos adaptados, atende chamados de suporte direcionados à sua especialidade, gerencia agenda/sessões virtuais e cria/edita/arquiva guias para pais.

## 3. Segurança de Dados e Sigilo

- **Unicidade de Identificação (RS001):** O sistema deve validar a unicidade do CPF (com cálculo de dígitos verificadores) no cadastro de responsáveis e profissionais, além de utilizar IDs internos únicos para alunos, impedindo homônimos e vínculos incorretos entre responsável e aluno.
- **Proteção de Arquivos Sensíveis (RS002):** Os arquivos enviados (Histórico Escolar, Laudo Psicológico, Relatório Psicológico de Orientação e anexos de suporte) **não** podem ser servidos via URLs públicas estáticas. Todo download ou visualização exige sessão autenticada e verificação de permissão (apenas o responsável remetente ou profissional da Equipe Multidisciplinar autorizado).
- **Sigilo Estrito em Comunicações (RS003):** Mensagens e anexos de chamados (RF007) e links de salas virtuais (RF008) são restritos exclusivamente ao remetente/solicitante (Pais/Aluno) e ao profissional designado.

## 4. Auditoria e Política de Retenção de Dados

- **Proibição de Exclusão Física:** Nenhuma entidade de negócio (Alunos, Responsáveis, Profissionais, Documentos, Conteúdos Didáticos, Chamados, Agendamentos, Guias) sofre exclusão física (`DELETE`) no banco de dados. A inativação ocorre exclusivamente via transição de campos `Status`.
- **Trilha de Auditoria (Log):** Toda operação de criação, alteração de dados, mudança de status ou réplica deve registrar o identificador do autor da ação, a descrição do que foi alterado e o carimbo de data e hora (`DateTime`).

## 5. Integrações Externas Permitidas

O sistema é isolado de sistemas de gestão escolar externos (diários de classe). As únicas integrações permitidas são:

1. Webservice de consulta de CEP (ex.: ViaCEP) para preenchimento automático de endereço.
2. Serviço de envio de e-mail (SMTP) para notificações do sistema, aprovação de contas e recuperação de senha.
3. Armazenamento seguro de arquivos (nuvem privada ou servidor local protegido) para custódia dos PDFs probatórios.
