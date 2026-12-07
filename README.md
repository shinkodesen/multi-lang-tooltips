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
  - [JEI](https://modrinth.com/mod/jei): every second-language name is added as a search alias. Changes to the language apply from the next
    world join.
  - [REI](https://modrinth.com/mod/rei): choose the **Second language** input method from the menu
    next to REI's search field (REI may also offer it in a hint).

## Status

| Minecraft | Loader | Branch | Status |
|---|---|---|---|
| 1.20.1 | Fabric | [`main`](https://github.com/shinkodesen/multi-lang-tooltips/tree/main) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.20.1 | Forge | [`main`](https://github.com/shinkodesen/multi-lang-tooltips/tree/main) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.21.1 | Fabric | [`1.21.1`](https://github.com/shinkodesen/multi-lang-tooltips/tree/1.21.1) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 1.21.1 | NeoForge | [`1.21.1`](https://github.com/shinkodesen/multi-lang-tooltips/tree/1.21.1) | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 26.3 | Fabric | `26.3` | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |
| 26.3 | NeoForge | `26.3` | [Released](https://github.com/shinkodesen/multi-lang-tooltips/releases/latest) |

Every release has the jars for all of these versions; pick the one for your Minecraft version and loader.

Each Minecraft version lives on its own branch. **This is the `26.3` branch.** EMI has no 26.x
release yet, so its search support is only on the older branches.

## Configuration

Open the settings screen (requires [Cloth Config](https://modrinth.com/mod/cloth-config)):

- **Fabric:** Mods → Multi-Lang Tooltips → Configure (also requires [Mod Menu](https://modrinth.com/mod/modmenu))
- **NeoForge:** Mods → Multi-Lang Tooltips → Config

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
- [x] 1.21.1 Fabric port
- [x] 1.21.1 NeoForge port
- [ ] 26.3 Fabric and NeoForge port
- [x] Key to hide the game language in tooltips
- [x] Search by second-language names (creative search, recipe book, JEI, EMI, REI; EMI not on 26.3)
- [x] The mod's own text (settings, key names, hints) translated into 25 languages

## Requirements

**26.3 Fabric:** Fabric Loader 0.20.1 or newer, and Fabric API.
Optional: Jade 26.3.x or WTHIT 21.x, and Cloth Config 26.3.x with Mod Menu 21.x for the config screen.
Search integrations: JEI 31.x, REI 26.3.x.

**26.3 NeoForge:** NeoForge 26.3 or newer.
Optional: Jade 26.3.x or WTHIT 21.x, and Cloth Config 26.3.x for the config screen.
Search integrations: JEI 31.x, REI 26.3.x.

For 1.21.1 see the `1.21.1` branch; for 1.20.1 (Fabric and Forge), see the `main` branch.

The mod is client-only: servers don't need it, and it works on vanilla servers.

## Building

You need JDK 21 or newer to run Gradle. The build downloads JDK 25 (which 26.3 needs) by itself.
Gradle is downloaded by the wrapper.

```sh
./gradlew build              # builds the mod and runs unit tests
./gradlew :fabric:runClient  # launches a dev client with the mod (and Jade)
./gradlew :fabric:runClient -Pdev_overlay=wthit  # same, with WTHIT instead of Jade
./gradlew :neoforge:runClient  # NeoForge dev client (also accepts -Pdev_overlay=wthit)
./gradlew :fabric:runClient -Pdev_recipe_viewer=rei  # recipe viewer: jei (default), rei or none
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
  search/                  Second-language search terms and the wrapped vanilla search tree
  mixin/SessionSearchTreesMixin  Wraps the creative-search and recipe-book trees the game hands out
  compat/jei, rei          Search plugins (loaded by each viewer only when it is installed)
  config/MultiLangConfig   Settings, saved to config/multilang.json
  config/screen/           Cloth Config screen (loaded only when Cloth Config is installed)
fabric/   Fabric entrypoint (wires Fabric API events to common) and Mod Menu button
neoforge/ NeoForge entrypoint (wires NeoForge events to common) and mod-list Config button
```

Each loader module only connects that loader's events to `common`.

## License

[MIT](LICENSE)
