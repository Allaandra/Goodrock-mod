# GoodRock

[![Fabric](https://img.shields.io/badge/Loader-Fabric-dbd0b4?style=for-the-badge)](https://fabricmc.net/)
[![Fabric API](https://img.shields.io/badge/Requires-Fabric%20API-1bd96a?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/fabric-api)
[![Minecraft](https://img.shields.io/badge/Minecraft-1.21.1%20%7C%201.21.4%20%7C%201.21.11%20%7C%2026.3-62b47a?style=for-the-badge)](https://github.com/Allaandra/Goodrock-mod/branches)
[![Environment](https://img.shields.io/badge/Environment-Client%20%26%20Server-4c8bf5?style=for-the-badge)](#supported-versions--branches)
[![Jade](https://img.shields.io/badge/Compat-Jade-f59e0b?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/jade)
[![WTHIT](https://img.shields.io/badge/Compat-WTHIT-f59e0b?style=for-the-badge&logo=modrinth&logoColor=white)](https://modrinth.com/mod/wthit)
[![Languages](https://img.shields.io/badge/Languages-EN%20%7C%20RU%20%7C%20UK-8b5cf6?style=for-the-badge)](https://github.com/Allaandra/Goodrock-mod/tree/main/src/main/resources/assets/goodrock/lang)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue?style=for-the-badge)](./LICENSE)
[![Build & Test](https://img.shields.io/github/actions/workflow/status/Allaandra/Goodrock-mod/build.yml?branch=main&style=for-the-badge&label=Build)](https://github.com/Allaandra/Goodrock-mod/actions/workflows/build.yml)

**English** | [Русский](./README.ru.md) | [Українська](./README.uk.md)

Fabric mod for Minecraft introducing **Goodrock** — a stone-speed, hand-breakable Bedrock lookalike that generates naturally in the Overworld (`Y = -64..-60`) — together with a 1-durability instant-mining **Goodrock Pickaxe**, 1-hit damage-nullifying **Goodrock Armor**, full F3/Jade/WTHIT disguise integration, and a hidden void challenge advancement.

---

## Supported Versions & Branches

| Minecraft | Branch | Java | Fabric Loader | Fabric API | Optional Jade / WTHIT | Release JAR |
| --- | --- | --- | --- | --- | --- | --- |
| **26.3** *(latest)* | `main`, `mc/26.3` | 25 | `>=0.19.3` (`0.20.1`) | `0.170.0+26.3` | Jade `26.3.5+fabric` / WTHIT `21.1.0` | `goodrock-1.0.3+26.3.jar` |
| **1.21.11** | `mc/1.21.11` | 21 | `>=0.17.3` (`0.20.1`) | `0.141.7+1.21.11` | Jade `21.1.6+fabric` / WTHIT `18.3.0` | `goodrock-1.0.3+1.21.11.jar` |
| **1.21.4** | `mc/1.21.4` | 21 | `>=0.16.0` (`0.16.14`) | `0.119.4+1.21.4` | Jade `17.2.2+fabric` / WTHIT `14.7.0` | `goodrock-1.0.3+1.21.4.jar` |
| **1.21.1** | `mc/1.21.1` | 21 | `>=0.15.0` (`0.16.10`) | `0.116.19+1.21.1` | Jade `15.11.1+fabric` / WTHIT `12.11.0` | `goodrock-1.0.3+1.21.1.jar` |

* `main` always mirrors the latest supported Minecraft branch (`mc/26.3`).
* Each older Minecraft target is maintained on its own `mc/<version>` branch.
* Required on **both client and server** (worldgen, damage guard, and loot logic run server-side; crack suppression and HUD disguise run client-side).

---

## Features

### 1. Goodrock Block (`goodrock:goodrock`)
- **Stone-speed & hand-breakable**: `1.5` hardness without requiring a pickaxe (mined faster with a pickaxe via `#minecraft:mineable/pickaxe`).
- **Fragile against explosions**: `0.0` blast resistance; explosions destroy it and vaporize the block without dropping anything.
- **Silk Touch-only drop**: breaking without Silk Touch drops nothing; mining with Silk Touch drops `goodrock:goodrock`.
- **Bedrock disguise**: uses the Bedrock texture, `STONE` sound group and subtitles, and `STONE_GRAY` / `STONE` map color so world/minimap mods (such as Xaero's) match Bedrock.
- **Anti-cheese & immobility**: prevents mob spawning and cannot be pushed or pulled by pistons, slime blocks, or honey blocks.
- **No breaking cracks**: client-side mixin suppresses block destruction crack overlays when mining Goodrock.

### 2. HUD & Debug Disguise
- **F3 Debug Screen**: reports Goodrock as `minecraft:bedrock` along with Bedrock's block tags (`#minecraft:wither_immune`, `#minecraft:dragon_immune`).
- **Jade & WTHIT (optional)**: disguises Goodrock as unbreakable `minecraft:bedrock` with no breaking progress bar and no harvestability indicator. Both integrations are optional (`suggests`, not `depends`), so the mod runs cleanly with neither, one, or both installed.

### 3. Goodrock Pickaxe (`goodrock:goodrock_pickaxe`)
- **1 durability**: breaks after mining 1 block (scales normally with **Unbreaking**).
- **Instant 1-click mining**: `1,000,000` mining speed and `isCorrectForDrops = true` for every breakable block (`hardness >= 0`).
- **Respects unbreakable blocks**: cannot break Bedrock, Barrier, End Portal Frames, or other blocks with `hardness < 0`.
- **Enchantable**: `15` enchantability; supports standard pickaxe enchantments (`#minecraft:pickaxes`) including Unbreaking, Silk Touch, Fortune, Efficiency, and Mending.

### 4. Goodrock Armor (`goodrock_helmet`, `goodrock_chestplate`, `goodrock_leggings`, `goodrock_boots`)
- **1 durability & 0 base armor**: each piece has `1` durability (`15` enchantability; supports standard armor enchantments).
- **1-hit damage annihilation**: while wearing at least one Goodrock armor piece, any incoming non-void, non-`/kill` damage greater than `0` is completely nullified, damaging **one random equipped Goodrock piece** by `1` (respecting Unbreaking) and playing a shield-block sound.
- **Hazard grace window & cleanup**:
  - Activating the guard grants a `10`-tick (`0.5 s`) grace window against continuous damage (such as lava or fire) so a full set isn't consumed instantly.
  - Blocking fire/lava damage immediately extinguishes the entity.
  - Blocking magic damage while poisoned immediately cures the Poison effect.
- **Active shield priority**: if a raised shield would block the attack, vanilla shield blocking takes precedence and Goodrock armor is not consumed.

### 5. Crafting & Recipe Book Progression
- **Goodrock Block** (grouped into 2 recipe book variants -> `8× Goodrock`):
  - `8×` Stone / Cobblestone / Deepslate / Cobbled Deepslate + `1×` **Black Dye** (`goodrock:goodrock_from_black_dye`)
  - `8×` Stone / Cobblestone / Deepslate / Cobbled Deepslate + `1×` **Coal** (`goodrock:goodrock_from_coal`)
- **Goodrock Pickaxe**: `3×` Goodrock + `2×` Sticks -> `1×` Goodrock Pickaxe.
- **Goodrock Armor**: standard Helmet (`5`), Chestplate (`8`), Leggings (`7`), and Boots (`4`) crafting patterns using Goodrock.
- **Unlock condition**: all Goodrock recipes stay hidden in the Recipe Book until the player breaks their first Goodrock block (`goodrock:broke_goodrock`).

### 6. Hidden Challenge Advancement
- **`goodrock:oops_im_good`** — *"Oops, I'm Good"* (*"Break Goodrock and fall out of the world"*): hidden challenge advancement triggered when a non-spectator player breaks a Goodrock block and falls below `bottomY - 2` in the same dimension within `1200` ticks (`60` seconds).

### 7. World Generation & Configuration
- Replaces a configurable fraction of Overworld Bedrock between `Y = -64` and `Y = -60` (Overworld only; Nether and End Bedrock are untouched).
- Configuration file at `config/goodrock.json`:
  ```json
  {
    "replaceChance": 0.3
  }
  ```

### 8. Localizations
- English (`en_us`)
- Russian (`ru_ru`)
- Ukrainian (`uk_ua`)

---

## Building & Testing

Switch to the branch for the target Minecraft version (`main` / `mc/26.3` uses **JDK 25**; `mc/1.21.11`, `mc/1.21.4`, and `mc/1.21.1` use **JDK 21**):

```bash
git checkout mc/26.3   # or mc/1.21.11, mc/1.21.4, mc/1.21.1
./gradlew clean test build --no-daemon
```

On Windows PowerShell:

```powershell
.\gradlew.bat clean test build --no-daemon
```

Built artifacts appear in `build/libs/` (`build/libs/goodrock-*.jar`).

---

## License

This project is licensed under the **MIT License** — see [LICENSE](./LICENSE) for details.
