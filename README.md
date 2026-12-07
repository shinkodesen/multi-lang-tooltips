# Multi-Lang Tooltips

A client-side Minecraft mod that shows an item's name in a **second language** directly beneath its
name in the inventory tooltip. It's useful for learning a language while you play.

No second language is set at first: pick one in the settings screen (or set `targetLanguage` in
`config/multilang.json`, e.g. `"es_es"`).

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
- Bind **Hide/show game language** (under Controls → Multi-Lang Tooltips; unbound by default) and
  press it to hide the game language: item and enchantment names in tooltips, and the name in the
  Jade or WTHIT popup, then show only in the second language. Press it again to show both.
  It works in the inventory too, and is ignored while typing in a text field.
- With [Jade](https://modrinth.com/mod/jade) or [WTHIT](https://modrinth.com/mod/wthit) installed,
  the same line appears under the name in their "what am I looking at" popup for blocks, mobs and
  dropped items. Mobs named with a name tag and renamed containers are left alone. Both are optional.
- **Search in either language.** The creative inventory search and the recipe book (crafting table,
  furnace, inventory) find items by their second-language name too, and by enchantment names, so
  `filo` finds Sharpness books.
- The same works in recipe viewers:
  - [JEI](https://modrinth.com/mod/jei) and [EMI](https://modrinth.com/mod/emi): every
    second-language name is added as a search alias. Changes to the language apply from the next
    world join.
  - [REI](https://modrinth.com/mod/rei): choose the **Second language** input method from the menu
    next to REI's search field (REI may also offer it in a hint).

## Status

| Minecraft | Loader | Branch | Status |
|---|---|---|---|
| 1.20.1 | Fabric | `main` | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.20.1 | Forge | `main` | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.21.1 | Fabric | [`1.21.1`](https://github.com/shinkodesen/multi-lang-tooltips/tree/1.21.1) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.21.1 | NeoForge | [`1.21.1`](https://github.com/shinkodesen/multi-lang-tooltips/tree/1.21.1) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 26.3 | Fabric | [`26.3`](https://github.com/shinkodesen/multi-lang-tooltips/tree/26.3) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 26.3 | NeoForge | [`26.3`](https://github.com/shinkodesen/multi-lang-tooltips/tree/26.3) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |

Every release has the jars for all of these versions; pick the one for your Minecraft version and loader.

Each Minecraft version lives on its own branch. **This is the `main` branch (1.20.1).**

## Configuration

Open the settings screen (requires [Cloth Config](https://modrinth.com/mod/cloth-config)):

- **Fabric:** Mods → Multi-Lang Tooltips → Configure (also requires [Mod Menu](https://modrinth.com/mod/modmenu))
- **Forge:** Mods → Multi-Lang Tooltips → Config

It has these options:

| Option | Default | What it does |
|---|---|---|
| Show second language | On | Turns everything this mod adds on or off |
| Second language only | Off | Tooltips show names only in the second language (or bind a key to toggle it) |
| Second language | None | "None" or a searchable list of every language the game offers |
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
- [x] 1.21.1 Fabric port (on the `1.21.1` branch)
- [x] 1.21.1 NeoForge port (on the `1.21.1` branch)
- [x] Key to hide the game language in tooltips
- [x] Search by second-language names (creative search, recipe book, JEI, EMI, REI)
- [x] The mod's own text (settings, key names, hints) translated into 25 languages

## Requirements

**1.20.1 Fabric:** Fabric Loader 0.18.6 or newer, and Fabric API.
Optional: Jade 11.x or WTHIT 8.x, and Cloth Config 11.x with Mod Menu 7.x for the config screen.
Search integrations: JEI 15.x, EMI 1.1.x, REI 12.x.

**1.20.1 Forge:** Forge 47 or newer.
Optional: Jade 11.x or WTHIT 8.x, and Cloth Config 11.x for the config screen.
Search integrations: JEI 15.x, EMI 1.1.x, REI 12.x.

The mod is client-only: servers don't need it, and it works on vanilla servers.

## Building

You need JDK 17 or newer. Gradle is downloaded by the wrapper.

```sh
./gradlew build              # builds the mod and runs unit tests
./gradlew :fabric:runClient  # launches a dev client with the mod (and Jade)
./gradlew :fabric:runClient -Pdev_overlay=wthit  # same, with WTHIT instead of Jade
./gradlew :forge:runClient   # Forge dev client (with WTHIT; Jade's Forge build crashes in dev)
./gradlew :fabric:runClient -Pdev_recipe_viewer=emi  # recipe viewer: jei (default), emi, rei or none
```

The mod jars are written to `fabric/build/libs/multilang-fabric-<version>.jar` and
`forge/build/libs/multilang-forge-<version>.jar`.

## Releasing

One GitHub release holds the jars for every Minecraft version and loader. The Release workflow
(`.github/workflows/release.yml`, on `main`) builds `main`, `1.21.1` and `26.3` and attaches all
the jars to a draft release:

1. Bump `mod_version` in `gradle.properties` to the same version on every branch.
2. Tag `main` with it (`git tag v0.3.0 main`, then `git push origin v0.3.0`), or run **Release**
   from the repository's Actions tab and type the version. The tag must be on `main`, because
   only `main` has the workflow.
3. Check the draft release on GitHub, edit its notes, and publish it.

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
  search/                  Second-language search terms and the wrapped vanilla search tree
  mixin/SearchRegistryMixin  Wraps the creative-search and recipe-book trees as they're registered
  compat/jei, emi, rei     Search plugins (loaded by each viewer only when it is installed)
  compat/jade/             Jade plugin (loaded by Jade only when it is installed)
  compat/wthit/            WTHIT plugin (listed in waila_plugins.json, loaded only by WTHIT)
  config/MultiLangConfig   Settings, saved to config/multilang.json
  config/screen/           Cloth Config screen (loaded only when Cloth Config is installed)
fabric/   Fabric entrypoint (wires Fabric API events to common) and Mod Menu button
forge/    Forge entrypoint (wires Forge events to common) and mod-list Config button
```

Each loader module only connects that loader's events to `common`. A `neoforge/` module will
follow the same pattern.

## License

[MIT](LICENSE)
