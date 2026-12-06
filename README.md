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
- Hold **Shift** while hovering an enchanted item or book to see each enchantment in the second
  language too: `Sharpness V  ·  Filo V`.
- Press **K** (rebindable under Controls → Multi-Lang Tooltips) to hide the game language: item and
  enchantment names in tooltips, and the name in the Jade or WTHIT popup, then show only in the
  second language. Press it again to show both.
  It works in the inventory too, and is ignored while typing in a text field.
- With [Jade](https://modrinth.com/mod/jade) or [WTHIT](https://modrinth.com/mod/wthit) installed,
  the same line appears under the name in their "what am I looking at" popup for blocks, mobs and
  dropped items. Mobs named with a name tag and renamed containers are left alone. Both are optional.

## Status

| Minecraft | Loader   | Branch   | Status      |
|-----------|----------|----------|-------------|
| 1.20.1    | Fabric   | `main`   | Ready (not yet released) |
| 1.20.1    | Forge    | `main`   | Ready (not yet released) |
| 1.21.1    | Fabric   | `1.21.1` | Ready (not yet released) |
| 1.21.1    | NeoForge | `1.21.1` | Ready (not yet released) |

Each Minecraft version lives on its own branch. **This is the `1.21.1` branch.**

## Configuration

Open the settings screen (requires [Cloth Config](https://modrinth.com/mod/cloth-config)):

- **Fabric:** Mods → Multi-Lang Tooltips → Configure (also requires [Mod Menu](https://modrinth.com/mod/modmenu))
- **NeoForge:** Mods → Multi-Lang Tooltips → Config

It has these options:

| Option | Default | What it does |
|---|---|---|
| Show second language | On | Turns everything this mod adds on or off |
| Second language only | Off | Tooltips show names only in the second language (toggle in game with K) |
| Second language | Español (`es_es`) | Searchable list of every language the game offers |
| Enchantment translations | Hold Shift | Hold Shift / Ctrl / Alt, Always, or Off |
| Show key hint | Off | "Hold Shift for translations" on enchanted items |
| Look-at popup (Jade / WTHIT) | On | Second-language name in the Jade or WTHIT popup |

Without those mods, edit `config/multilang.json` instead. The mod works the same either way.

### Roadmap

- [x] Second-language item names in inventory tooltips
- [x] Enchantment name translations while holding Shift (configurable key)
- [x] Config screen (Cloth Config + Mod Menu) with a language picker
- [x] Jade integration for the "what am I looking at" popup (blocks, mobs, dropped items)
- [x] WTHIT integration
- [x] 1.20.1 Forge port
- [x] 1.21.1 Fabric port
- [x] 1.21.1 NeoForge port
- [x] Key to hide the game language in tooltips

## Requirements

**1.21.1 Fabric:** Fabric Loader 0.18.6 or newer, and Fabric API.
Optional: Jade 15.x or WTHIT 12.x, and Cloth Config 15.x with Mod Menu 11.x for the config screen.

**1.21.1 NeoForge:** NeoForge 21.1 or newer.
Optional: Jade 15.x or WTHIT 12.x, and Cloth Config 15.x for the config screen.

For 1.20.1 (Fabric and Forge), see the `main` branch.

The mod is client-only: servers don't need it, and it works on vanilla servers.

## Building

You need JDK 21 or newer. Gradle is downloaded by the wrapper.

```sh
./gradlew build              # builds the mod and runs unit tests
./gradlew :fabric:runClient  # launches a dev client with the mod (and Jade)
./gradlew :fabric:runClient -Pdev_overlay=wthit  # same, with WTHIT instead of Jade
./gradlew :neoforge:runClient  # NeoForge dev client (also accepts -Pdev_overlay=wthit)
```

The mod jars are written to `fabric/build/libs/multilang-fabric-<version>.jar` and
`neoforge/build/libs/multilang-neoforge-<version>.jar`.

## Project layout

Built with [Architectury Loom](https://github.com/architectury/architectury-loom) and Mojang's
official mappings, so the shared code ports across loaders unchanged.

```
common/   Loader-independent code (vanilla classes only)
  lang/SecondaryLanguage   Loads the second language's translation table on resource reload
  lang/TextResolver        Resolves a name (including names with arguments) in that language
  lang/NameTranslator      Shared rules: when to show the line for an item, entity or name
  tooltip/TooltipHandler   Adds the name line and enchantment suffixes to inventory tooltips
  toggle/MainLanguageToggle  The key that hides or shows the game language in tooltips
  compat/jade/             Jade plugin (loaded by Jade only when it is installed)
  compat/wthit/            WTHIT plugin (listed in waila_plugins.json, loaded only by WTHIT)
  config/MultiLangConfig   Settings, saved to config/multilang.json
  config/screen/           Cloth Config screen (loaded only when Cloth Config is installed)
fabric/   Fabric entrypoint (wires Fabric API events to common) and Mod Menu button
neoforge/ NeoForge entrypoint (wires NeoForge events to common) and mod-list Config button
```

Each loader module only connects that loader's events to `common`.

## License

[MIT](LICENSE)
