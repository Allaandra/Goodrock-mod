# Upgrading GoodRock to Newer Minecraft Versions

This project is structured to minimize upgrade friction across Minecraft `1.21.2–1.21.11` and `26.1+`.

## Quick Workflow (Using Installed Agent Skills)

1. **Resolve target versions** (Fabric Meta, Fabric API, Loom, Jade, WTHIT):
   ```powershell
   python ..\.agents\skills\fabric-version-porting\scripts\check_mc_versions.py --mc <target_version>
   ```
2. **Audit breaking changes** before editing code:
   ```powershell
   python ..\.agents\skills\fabric-version-porting\scripts\audit_port_readiness.py . --target <target_version>
   ```
3. **Paste updated versions** into `gradle.properties`.
   - If Jade or WTHIT is not yet released for the target version, set `enable_jade=false` / `enable_wthit=false` in `gradle.properties` — `build.gradle` will automatically exclude their compat packages and adjust `fabric.mod.json` / `waila_plugins.json`.
4. **Inspect changed remapped classes** with JDK `javap -p -c` inside `.gradle/loom-cache/`.
5. **Apply version-specific changes below**, then run:
   ```powershell
   powershell -ExecutionPolicy Bypass -File ..\.agents\skills\fabric-1-21-modding\scripts\build_mod.ps1 -ProjectDir . -Task "clean test build" -JavaVersion <21_or_25>
   python ..\.agents\skills\fabric-1-21-modding\scripts\verify_mod_jar.py .
   ```

---

## Version-Specific Checklist for GoodRock

### Minecraft 1.21.2 / 1.21.3
- **`ModBlocks.java`** (`registerBlock`):
  - Add `.registryKey(blockKey)` to `settings` before calling `factory.apply(...)`.
  - Add `.registryKey(itemKey).useBlockPrefixedTranslationKey()` to `new Item.Settings()` for `BlockItem`.
- **`ModItems.java`** (`registerItem`):
  - Add `.registryKey(itemKey)` to `settings` before calling `factory.apply(...)`.
- **`GoodrockToolMaterial.java` & `GoodrockPickaxeItem.java`**:
  - Replace `implements ToolMaterial` with a concrete `ToolMaterial` record instance (`new ToolMaterial(BlockTags.INCORRECT_FOR_NETHERITE_TOOL, GoodrockConstants.PICKAXE_DURABILITY, GoodrockConstants.INSTANT_MINING_SPEED, GoodrockConstants.PICKAXE_ATTACK_DAMAGE, GoodrockConstants.PICKAXE_ENCHANTABILITY, ItemTags.STONE_TOOL_MATERIALS)` or `ModItems` repair tag).
  - Update `GoodrockPickaxeItem` constructor to `(ToolMaterial, float attackDamage, float attackSpeed, Settings)`.
- **Flattened recipes** (`src/main/resources/data/goodrock/recipe/*.json`):
  - Replace `{"item": "..."}` objects with plain strings:
    - `goodrock_from_black_dye.json`: `"S": ["minecraft:stone", "minecraft:cobblestone", "minecraft:deepslate", "minecraft:cobbled_deepslate"]`, `"D": "minecraft:black_dye"`
    - `goodrock_from_coal.json`: `"S": ["minecraft:stone", "minecraft:cobblestone", "minecraft:deepslate", "minecraft:cobbled_deepslate"]`, `"D": "minecraft:coal"`
    - `goodrock_pickaxe.json`: `"G": "goodrock:goodrock"`, `"S": "minecraft:stick"`

### Minecraft 1.21.4
- **Already prepared**: `assets/goodrock/items/goodrock.json` and `assets/goodrock/items/goodrock_pickaxe.json` are already included in `src/main/resources/`.
- Verify `jade_version` / `wthit_version` or toggle `enable_jade` / `enable_wthit`.

### Minecraft 1.21.5 – 1.21.8
- **`GoodrockPickaxeItem.java` & `ModItems.java`**:
  - `PickaxeItem` was removed in 1.21.5. Change `GoodrockPickaxeItem` to extend `Item` directly, and configure pickaxe components in `ModItems.java` via `settings.pickaxe(GoodrockToolMaterial.INSTANCE, GoodrockConstants.PICKAXE_ATTACK_DAMAGE, GoodrockConstants.PICKAXE_ATTACK_SPEED)`.
  - Verify `Item#isCorrectForDrops`, `Item#getMiningSpeed`, `Item#postMine`, and `ItemStackMixin` targets via `javap`.
- **`WorldRendererMixin.java`**:
  - Verify `WorldRenderer#setBlockBreakingInfo(int, BlockPos, int)` and the `world` field name via `javap`.

### Minecraft 1.21.9 – 1.21.11
- **`DebugHudMixin.java`**:
  - F3 transitioned to modular `DebugHudEntries` / updated debug text collectors. Run `javap -p -c` on `net.minecraft.client.gui.hud.DebugHud` (and related `DebugHudEntry` classes) to confirm the exact `ClientWorld#getBlockState` call site.

### Minecraft 26.1+
- **Java 25**: Install JDK 25, set `java_version=25` in `gradle.properties`, and pass `-JavaVersion 25` to `build_mod.ps1`.
- **Mappings**: If Yarn is not published for `26.x` (checked by `check_mc_versions.py`), switch `mappings` in `build.gradle` to `loom.officialMojangMappings()` (or unobfuscated Loom target) and run `./gradlew migrateMappings`.
