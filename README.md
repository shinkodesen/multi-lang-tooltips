# Multi-Lang Tooltips

A client-side Minecraft mod that shows an item's name in a **second language** directly beneath its
name in the inventory tooltip. It's useful for learning a language while you play.

```
Diamond Sword
Espada de diamante      <- added by this mod
```

- Translations come from Minecraft's own language files (vanilla plus any mod or resource pack that
  ships the language). They work offline and match the official in-game wording.
- Items **renamed at an anvil** (including renamed name tags) are left alone.
- The line is hidden when the second language matches the game language, when no translation
  exists, or when the translation is identical to the original name.

## Status

| Minecraft | Loader   | Status      |
|-----------|----------|-------------|
| 1.20.1    | Fabric   | In progress |
| 1.20.1    | Forge    | Planned     |
| 1.21.1    | Fabric   | Planned     |
| 1.21.1    | NeoForge | Planned     |

The second language is currently hardcoded to Spanish (`es_es`) in
[`MultiLangConfig`](common/src/main/java/dev/multilang/config/MultiLangConfig.java).

### Roadmap

- [x] Second-language item names in inventory tooltips
- [ ] Enchantment name translations while holding Shift (configurable key)
- [ ] Config screen (Cloth Config + Mod Menu) with a language picker
- [ ] Jade / WTHIT integration for the "what am I looking at" popup (blocks, mobs, dropped items)
- [ ] 1.20.1 Forge, 1.21.1 Fabric and NeoForge ports

## Requirements (1.20.1 Fabric)

- Minecraft 1.20.1
- Fabric Loader 0.18.6 or newer
- Fabric API

The mod is client-only and works on vanilla servers.

## Building

You need JDK 17 or newer. Gradle is downloaded by the wrapper.

```sh
./gradlew build              # builds the mod and runs unit tests
./gradlew :fabric:runClient  # launches a dev client with the mod
```

The mod jar is written to `fabric/build/libs/multilang-fabric-<version>.jar`.

## Project layout

Built with [Architectury Loom](https://github.com/architectury/architectury-loom) and Mojang's
official mappings, so the shared code ports across loaders unchanged.

```
common/   Loader-independent code (vanilla classes only)
  lang/SecondaryLanguage   Loads the second language's translation table on resource reload
  lang/TextResolver        Resolves a name (including names with arguments) in that language
  tooltip/TooltipHandler   Decides when to add the line, and adds it
  config/MultiLangConfig   Settings (hardcoded for now)
fabric/   Fabric entrypoint: wires Fabric API events to common
```

New loaders get their own module (`forge/`, `neoforge/`) that only connects that loader's events
to `common`.

## License

[MIT](LICENSE)
