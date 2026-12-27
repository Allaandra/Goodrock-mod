# GoodRock (Fabric 1.21.1)

Fabric mod for Minecraft **1.21.1** (Yarn mappings, JDK 21) implementing **Goodrock** — a stone-hardness Bedrock lookalike generated in the Overworld (`Y = -64..-60`) — along with the **Goodrock Pickaxe**.

## Features

- **Goodrock Block (`goodrock:goodrock`)**:
  - Stone breaking speed (`1.5` hardness), hand-breakable, zero blast resistance (vaporizes on explosions).
  - Drops only with Silk Touch.
  - Uses Bedrock texture, `BlockSoundGroup.STONE` sounds/subtitles, and `MapColor.STONE_GRAY`.
  - Prevents mob spawning and cannot be moved by pistons or slime/honey blocks.
  - Hides block breaking cracks on the client.
- **Disguise**:
  - F3 Debug HUD reports `minecraft:bedrock` with Bedrock's block tags (`#minecraft:wither_immune`, `#minecraft:dragon_immune`).
  - Optional compile-only compatibility for **Jade** and **WTHIT** displays it as unbreakable `minecraft:bedrock`.
- **Goodrock Pickaxe (`goodrock:goodrock_pickaxe`)**:
  - 1 durability, instant 1-click mining with drops on all breakable blocks (`hardness >= 0`), ignores unbreakable blocks, supports standard pickaxe enchantments.
- **Recipes & Recipe Book**:
  - `8` Stone / Cobblestone / Deepslate / Cobbled Deepslate + `1` Black Dye or Coal -> `8` Goodrock.
  - `3` Goodrock + `2` Sticks -> `1` Goodrock Pickaxe.
  - Both recipes unlock in the Recipe Book only after breaking a Goodrock block (`goodrock:broke_goodrock`).
- **Worldgen & Config**:
  - Replaces a configurable fraction of Overworld Bedrock (`Y = -64..-60`, default `0.30`).
  - Configured via `config/goodrock.json` (`replaceChance`).
- **Localizations**: `en_us`, `ru_ru`, `uk_ua`.

## Building & Testing

Requires **JDK 21**. From the workspace root:

```powershell
powershell -ExecutionPolicy Bypass -File .\.agents\skills\fabric-1-21-modding\scripts\build_mod.ps1 -ProjectDir .\GoodRock -Task "clean test build"
```

Verify the built JAR:

```powershell
python .\.agents\skills\fabric-1-21-modding\scripts\verify_mod_jar.py .\GoodRock
```

## Upgrading to Newer Minecraft Versions

See [UPGRADING.md](./UPGRADING.md) for the step-by-step migration playbook (`1.21.2–1.21.11`, `26.1+`), live dependency checker (`check_mc_versions.py`), and static readiness auditor (`audit_port_readiness.py`).
