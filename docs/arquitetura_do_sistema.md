# Arquitetura do Sistema de Apoio a Alunos com TDAH e Discalculia

- **Versão:** 1.0
- **Data:** 2026-11-27
- **Stack:** Java (Spring Boot) + PostgreSQL

## 1. Visão Geral Arquitetural

O sistema segue uma arquitetura monolítica modular em camadas, projetada para operar de forma independente (sem integração com diários de classe ou sistemas escolares externos), garantindo baixa carga cognitiva na interface, alta disponibilidade, gratuidade e conformidade rigorosa com a LGPD e o ECA.

```
+-------------------------------------------------------------------+
|                        Camada de Apresentação                     |
|   (Server-Side Rendering / Templates HTML Semânticos + ARIA)      |
|   - Perfis: Pais, Criança (Interface Simplificada), Equipe Multi  |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|                     Camada de Segurança (RBAC)                    |
|   - Autenticação por Sessão / CSRF / Bloqueio por Perfil          |
|   - Streaming Autenticado de Arquivos (Sem URL Pública Direta)    |
+-------------------------------------------------------------------+
                                 |
                                 v
+-------------------------------------------------------------------+
|                   Camada de Aplicação e Domínio                   |
|   - Módulos: Cadastros, Validação, Conteúdos, Assistiva,          |
|              Suporte, Agendamentos, Notificações, Guias           |
|   - Regras: Sem notas/rankings, Trava 24h, Soft Delete, Auditoria |
+-------------------------------------------------------------------+
         |                                                 |
         v                                                 v
+-------------------------------+         +-------------------------+
|    Camada de Persistência     |         |  Serviços Externos      |
|    - Spring Data JPA / JDBC   |         |  - ViaCEP (REST)        |
|    - PostgreSQL (DDL, Views,  |         |  - Servidor SMTP        |
|      Triggers, Índices, RBAC) |         |  - Storage Privado PDFs |
+-------------------------------+         +-------------------------+
```

## 2. Organização dos Módulos (Pacotes Java)

O projeto Java adota separação por domínio funcional (`br.edu.cesmac.apoio`):

- `comum/`: Exceções globais, validadores (CPF, faixa escolar 5º–9º ano), interceptadores de auditoria e configurações de segurança.
- `autenticacao/`: Gestão de contas, login/logout, controle de acesso baseado em perfis (`PAIS`, `CRIANCA`, `EQUIPE_MULTIDISCIPLINAR`, `ADMIN`) e verificação de status `ATIVO`.
- `cadastro/`: Gestão de Responsáveis (RF002), Alunos (RF001), Profissionais (RF003) e integração com webservice de CEP.
- `validacao/`: Submissão de documentos probatórios em PDF e fluxo de parecer técnico da Equipe Multidisciplinar (RF004).
- `conteudo/`: Catálogo de vídeos, PDFs e jogos educativos integrados (*embedded*), sem coleta de métricas ou pontuações (RF005).
- `assistiva/`: Preferências individuais de acessibilidade do aluno (alto contraste, fonte/espaçamento, leitor por voz e suporte visual/calculadora) persistidas no banco (RF006).
- `suporte/`: Canal de chamados confidenciais direcionados por especialidade entre solicitante e especialista designado (RF007).
- `agendamento/`: Disponibilidade de horários e marcação de sessões virtuais orientativas com regra de antecedência de 24 horas (RF008).
- `notificacao/`: Emissão de alertas internos adaptados por perfil e categoria (RF009).
- `guia/`: Central editorial de orientações pedagógicas exclusiva para Pais e Equipe Multidisciplinar (RF010).

## 3. Regras Invioláveis de Arquitetura

1. **Ausência de Métricas Avaliativas (RNF02):** Nenhuma entidade, tabela ou endpoint pode armazenar ou retornar notas, pontuações de jogos, rankings ou relatórios de desempenho individual.
2. **Proibição de Exclusão Física:** Nenhuma entidade de negócio utiliza comandos `DELETE` na aplicação. Toda inativação ocorre por transição de coluna `status` (e.g., `SUSPENSO`, `CANCELADO`, `INATIVO`, `ARQUIVADO`).
3. **Auditoria Obrigatória:** Toda alteração de cadastro, documentos, conteúdos, chamados ou agendamentos grava registro imutável na tabela `auditoria_historico` contendo usuário autor, operação e data/hora.
4. **Custódia Segura de Arquivos (RS002):** Nenhum arquivo enviado (laudos, históricos, relatórios, anexos) pode ficar exposto em diretórios públicos estáticos. O download ocorre exclusivamente via controlador Java autenticado que valida o vínculo do usuário antes de transmitir o fluxo de bytes.
5. **Segregação de Privilégios no Banco:** A aplicação conecta-se ao PostgreSQL utilizando uma conta dedicada com privilégios restritos (`app_tdah_user`), sem permissões de superusuário ou alteração de esquema (DDL).