# ADR 0003: Armazenamento Seguro e Entrega Autenticada de Documentos Probatórios

- **Status:** Aceito
- **Data:** 2026-11-27

## Contexto

O sistema recebe documentos sensíveis de menores de idade (`RF001`, `RF004`, `RNF03`): Histórico Escolar, Laudo Psicológico e Relatório Psicológico de Orientação, além de anexos de suporte (`RF007`). O requisito de segurança `RS002` proíbe que esses arquivos sejam acessíveis via URL direta pública.

## Decisão

1. **Armazenamento Fora da Raiz Web Pública:** Os arquivos PDF enviados são gravados em diretório privado dedicado no servidor de arquivos ou bucket privado em nuvem, nunca exposto como recurso estático pelo servidor web.
2. **Nomenclatura Não Previsível:** Ao salvar o arquivo, o backend Java gera um identificador UUID interno e armazena apenas o caminho lógico na tabela `apoio.validacao_documental` ou `apoio.mensagem_suporte`.
3. **Streaming Controlado por Sessão e Perfil:** O acesso aos arquivos ocorre exclusivamente por um endpoint Java protegido (`/arquivos/documentos/{id}/{tipo}`), que verifica:
   - Se o usuário está autenticado e com status `ATIVO`.
   - Se o solicitante é o responsável (`PAIS`) vinculado ao aluno ou um membro autorizado da `EQUIPE_MULTIDISCIPLINAR` (ou, no caso de anexos de suporte, apenas o remetente ou o especialista designado ao chamado).
4. **Imutabilidade Pós-Aprovação:** Uma vez marcada a validação documental como `APROVADO`, a camada de serviço bloqueia sobrescritas nos arquivos, exigindo fluxo formal de reavaliação.

## Consequências

- **Positivas:** Mitiga o risco catastrófico de vazamento de laudos clínicos por enumeração de URLs (`RS002`) e atende à LGPD e ao ECA (`RNF03`).
- **Negativas:** Aumenta levemente o consumo de I/O na aplicação Java por realizar o streaming autenticado dos PDFs.
