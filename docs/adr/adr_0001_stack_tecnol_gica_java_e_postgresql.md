# ADR 0001: Adoção de Java (Spring Boot) e PostgreSQL

- **Status:** Aceito
- **Data:** 2026-11-27

## Contexto

O Sistema de Apoio a Alunos com TDAH e Discalculia exige rigoroso controle de acesso baseado em perfis (RBAC), integridade transacional para vínculos entre responsáveis e alunos menores de idade, trilha de auditoria imutável, conformidade com LGPD/ECA e operação gratuita e contínua sem dependências proprietárias onerosas.

## Decisão

1. **Linguagem e Framework Backend:** Adotar **Java (LTS)** com **Spring Boot** (Spring Web, Spring Security, Spring Data JPA/JDBC e Flyway), utilizando renderização server-side com templates HTML semânticos e acessíveis para garantir baixa carga cognitiva (RNF01) e fluidez em dispositivos modestos (RNF04).
2. **Sistema Gerenciador de Banco de Dados:** Adotar **PostgreSQL**, aproveitando recursos nativos de integridade relacional (chaves primárias, estrangeiras, restrições `CHECK` e `UNIQUE`), triggers em `PL/pgSQL`, views de consulta segura, indexação avançada e controle granular de contas e privilégios (`GRANT`/`REVOKE`).

## Consequências

- **Positivas:** Forte tipagem e maturidade em segurança (Spring Security); garantias ACID e imposição das regras de integridade diretamente no SGBD; custo zero de licenciamento (RNF05).
- **Negativas:** Exige disciplina na sincronização entre as migrações DDL do PostgreSQL e o mapeamento ORM em Java.
