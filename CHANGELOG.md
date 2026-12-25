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
- **Fase 2 — Computação, Simulação e Matéria:**
  - Blocos `processor_core` (+10 Ops/s e +1 ciclo/s no cluster 3x3x3), `memory_bank` (+1000 Ops máx. e +2000 FE/matéria) e `clip_simulator` (consome qualquer item como matéria + Ops para gerar **FE** em escala, buffer de `1.000.000 FE`).
  - Menu/tela `ClipSimulatorScreen` com barra de **Ops**, barra de **FE** e tooltips sem sobreposição.
  - Categoria JEI `clip_simulator`, receitas, loot tables, tag `mineable/pickaxe`, texturas 16x16 e traduções (`en_us` / `pt_br`).
- **Fase 3 — Escala Universal:**
  - Item `von_neumann_probe` e blocos `solar_farm` (250 FE/t diurno), `energy_battery` (`10.000.000 FE`, sem loop entre baterias) e `probe_launcher` (sondas autorreplicantes explorando o universo e colhendo **FE** e clipes).
  - Menu/tela `ProbeLauncherScreen` com barra de **Universo**, barra de **FE** e tooltips sem sobreposição.
  - Categoria JEI `probe_launcher`, receitas, loot tables, tag `mineable/pickaxe`, texturas 16x16, traduções e `docs/ITEMS.md` atualizado.
