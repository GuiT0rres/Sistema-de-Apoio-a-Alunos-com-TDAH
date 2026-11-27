# ADR 0004: Política Sem Exclusão Física e Trilha de Auditoria

- **Status:** Aceito
- **Data:** 2026-11-27

## Contexto

Os requisitos funcionais (`RF001`, `RF002`, `RF003`, `RF005`, `RF007`, `RF008`, `RF010`) determinam expressamente que nenhuma entidade deve sofrer exclusão física do banco de dados, devendo utilizar transições de `Status` para inativação, suspensão, cancelamento ou arquivamento, além de registrar histórico contendo autor, ação realizada, data e hora.

## Decisão

1. **Bloqueio de `DELETE` no Banco:** A conta `app_tdah_user` utilizada pela aplicação Java recebe exclusivamente permissões de `SELECT`, `INSERT` e `UPDATE` (conforme `ADR 0002`), tornando impossível qualquer exclusão física acidental pela aplicação.
2. **Padronização de Estados:**
   - Contas (`usuario`, `responsavel`, `aluno`, `profissional`): `1 - Pendente de Aprovação`, `2 - Ativo`, `3 - Suspenso`, `4 - Cancelado`.
   - Conteúdos Didáticos (`conteudo_adaptado`): `1 - Ativo`, `2 - Inativo`.
   - Chamados (`chamado_suporte`): `1 - Aberto`, `2 - Em Atendimento`, `3 - Concluído`.
   - Agendamentos (`agendamento_sessao`): `1 - Solicitado`, `2 - Confirmado`, `3 - Realizado`, `4 - Cancelado`.
   - Guias (`guia_orientativo`): `1 - Rascunho`, `2 - Publicado`, `3 - Arquivado`.
3. **Registro de Auditoria:** Toda operação de alteração dispara gravação na tabela `apoio.auditoria_historico` (via serviço de auditoria na camada de aplicação e triggers complementares no PostgreSQL), preservando quem executou a operação, o que foi alterado e o timestamp exato.

## Consequências

- **Positivas:** Preservação integral do histórico clínico, pedagógico e de orientações prestadas às famílias; rastreabilidade completa para auditoria e conformidade legal.
- **Negativas:** Crescimento contínuo do volume de registros nas tabelas principais e na tabela de auditoria, mitigado pelo uso de índices compostos nas consultas por `status`.
