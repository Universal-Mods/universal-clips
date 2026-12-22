# Changelog

Todas as mudanças relevantes deste mod serão documentadas aqui.

## [Unreleased]

### Added
- Estrutura inicial do repositório (`universal_clips`, Minecraft 1.21.1 / NeoForge).
- Documentação base (`README.md`, `docs/ITEMS.md`).
- **Fase 1 — Clipes e Energia:**
  - Itens `paperclip` e `wire_spool`.
  - Blocos `clip_press` (prensa manual 2x), `auto_clipper` (produção automática com `ItemHandler`) e `clip_market` (venda de clipes por demanda/preço gerando **FE**).
  - Receitas, loot tables, tag `mineable/pickaxe`, texturas 16x16, modelos e traduções (`en_us` / `pt_br`).
- **GUIs e integração JEI:**
  - Menus e telas para `auto_clipper` (barra de progresso) e `clip_market` (barra de **FE**, demanda, vendidos e botões `-`/`+` de preço).
  - Integração opcional com **JEI** (`clip_production` e `clip_market`, catalisadores e áreas clicáveis nas GUIs).
