# Itens e Blocos

Referência rápida da progressão de `universal_clips` (seguindo a sequência de *Universal Paperclips*).

## Fase 1 — Clipes e Energia

| Nome | ID | Tipo | Função |
| :--- | :--- | :--- | :--- |
| Clipe de Papel | `paperclip` | Item | Produto principal |
| Bobina de Arame | `wire_spool` | Item | Matéria-prima para fabricar clipes |
| Prensa de Clipes | `clip_press` | Bloco | Converte arame em clipes (2x manual) |
| Terminal de Vendas | `clip_market` | Bloco | Vende clipes conforme demanda/preço e gera **FE** |
| AutoClipper | `auto_clipper` | Bloco | Consome arame e gera clipes automaticamente |

## Fase 2 — Computação e Simulação

| Nome | ID | Tipo | Função |
| :--- | :--- | :--- | :--- |
| Núcleo Processador | `processor_core` | Bloco | `+10 Ops/s` e `+1 ciclo/s` no cluster 3x3x3 |
| Banco de Memória | `memory_bank` | Bloco | `+1.000 Ops máx.` e `+2.000 FE/matéria` no cluster 3x3x3 |
| Simulador de Clipes | `clip_simulator` | Bloco | Consome matéria + **Ops** para gerar **FE** em escala |

## Fase 3 — Escala Universal

| Nome | ID | Tipo | Função |
| :--- | :--- | :--- | :--- |
| Fazenda Solar | `solar_farm` | Bloco | Geração passiva de **FE** durante o dia (250 FE/t) |
| Bateria de Energia | `energy_battery` | Bloco | Armazena até **10.000.000 FE** e distribui às máquinas |
| Sonda de Von Neumann | `von_neumann_probe` | Item | Sonda autorreplicante lançada no espaço |
| Lançador de Sondas | `probe_launcher` | Bloco | Multiplica sondas, explora o universo e colhe **FE** e clipes |
