# Universal Clips

![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1-green)
![NeoForge](https://img.shields.io/badge/NeoForge-1.21.1-orange)
![License](https://img.shields.io/badge/License-MIT-blue)

Mod de **Minecraft 1.21.1 (NeoForge)** inspirado em **Universal Paperclips**. Produza clipes de papel, venda para gerar energia (**FE**) e escale com automação e simulação consumindo matéria.

## Features (planejado)

- **Clipes e Arame:** produção manual e automática (`AutoClipper` / `MegaClipper`).
- **Terminal de Vendas:** converte clipes em **FE** com base em demanda e preço.
- **Computação e Simulação:** processadores, memória e consumo de matéria para energia em escala.

Consulte a tabela completa em [docs/ITEMS.md](docs/ITEMS.md) e o histórico em [CHANGELOG.md](CHANGELOG.md).

## Desenvolvimento

Requisitos: **JDK 21** (no macOS via Homebrew):

```bash
export JAVA_HOME=/opt/homebrew/opt/openjdk@21/libexec/openjdk.jdk/Contents/Home
./gradlew runClient
```

- **`mod_id`:** `universal_clips`
