# Itens e Blocos

Referência rápida da progressão de `universal_clips` (seguindo a sequência de *Universal Paperclips*).

## Fase 1 — Clipes e Energia

| Nome | ID | Tipo | Função |
| :--- | :--- | :--- | :--- |
| Clipe de Papel | `paperclip` | Item | Produto principal |
| Bobina de Arame | `wire_spool` | Item | Matéria-prima para fabricar clipes |
| Prensa de Clipes | `clip_press` | Bloco | Converte arame em clipes |
| Terminal de Vendas | `clip_market` | Bloco | Vende clipes conforme demanda/preço e gera **FE** |
| AutoClipper | `auto_clipper` | Bloco | Consome arame e gera clipes automaticamente |

## Fase 2 — Computação e Simulação

| Nome | ID | Tipo | Função |
| :--- | :--- | :--- | :--- |
| Núcleo Processador | `processor_core` | Bloco | Gera **Ops** para automação e simulação |
| Banco de Memória | `memory_bank` | Bloco | Aumenta capacidade de **Ops** |
| Simulador de Clipes | `clip_simulator` | Bloco | Consome matéria + **Ops** para gerar **FE** em escala |
