# Upgrading GoodRock to Newer Minecraft Versions

This repository maintains a dedicated branch per supported Minecraft version (`mc/1.21.1`, `mc/1.21.4`, `mc/1.21.11`, `mc/26.3`, with `main` tracking the latest release). The notes below record the verified breaking changes across every port.

---

## Branch Architecture & Build Matrix

| Target MC | Branch | Gradle | Fabric Loom | Mappings | Java |
| --- | --- | --- | --- | --- | --- |
| `1.21.1` | `mc/1.21.1` | `8.12.1` | `1.10.5` (`fabric-loom`) | Yarn `1.21.1+build.3` | 21 |
| `1.21.4` | `mc/1.21.4` | `8.12.1` | `1.10.5` (`fabric-loom`) | Yarn `1.21.4+build.8` | 21 |
| `1.21.11` | `mc/1.21.11` | `9.4.0` | `1.14.10` (`fabric-loom`) | Yarn `1.21.11+build.6` | 21 |
| `26.3` | `mc/26.3` / `main` | `9.9.4` | `1.20.2` (`net.fabricmc.fabric-loom`) | Unobfuscated Mojang | 25 |

When targeting a new version:
1. Branch from the closest `mc/<version>` branch.
2. Update `gradle.properties`, `gradle/wrapper/gradle-wrapper.properties`, and (for `26.x+`) `build.gradle`.
3. Inspect remapped/unobfuscated Minecraft, Fabric API, Jade, and WTHIT bytecode with `javap -p -c` before updating mixins or compat classes.
4. Keep `GoodrockPickaxeItem` and `GoodrockArmorItem` durability overridden explicitly to `1` after tool/armor material helpers apply default/multiplied durability.
5. Keep Jade/WTHIT mixins strictly isolated in `com.goodrock.compat.{jade,wthit}.mixin` (separate from `@WailaPlugin` / `IMixinConfigPlugin` classes) to avoid Sponge Mixin `IllegalClassLoadError`.
6. Run `./gradlew clean test build --no-daemon` and verify the built JAR before tagging.

---

## Version-Specific Porting Notes

### Minecraft 1.21.2 – 1.21.4 (from `1.21.1`)
- **Registry keys required in settings**:
  - Attach `.registryKey(blockKey)` in `ModBlocks`, `.registryKey(itemKey).useBlockPrefixedTranslationKey()` on `BlockItem`, and `.registryKey(itemKey)` in `ModItems`.
- **`ToolMaterial` & `ArmorMaterial` became records**:
  - Replace `implements ToolMaterial` with `new ToolMaterial(...)` and `goodrock_repair` item tag.
  - Armor items use `ArmorMaterial` + `EquipmentAsset` (`assets/goodrock/equipment/goodrock.json`, textures under `assets/goodrock/textures/entity/equipment/{humanoid,humanoid_leggings}/goodrock.png`) and override `.maxDamage(1)` after `applySettings(...)`.
- **Client item definitions**: required under `assets/goodrock/items/*.json`.
- **Flattened recipes**: replace `{"item": "..."}` ingredients with plain strings / string arrays.
- **`HeightLimitView#getTopYInclusive()`**: replaces `getTopY()` in `GoodrockFeature`.
- **Jade `17.2.2+fabric`**: breaking progress moved to `snownee.jade.JadeClient#drawBreakingProgress(...)`.

### Minecraft 1.21.5 – 1.21.11 (from `1.21.4`)
- **Loom & Gradle**: `fabric-loom` `1.14.10` requires Gradle `9.2.0+` (`gradle-9.4.0-bin.zip`); Mixin remapping is baked directly into class bytecode by TinyRemapper.
- **Tool classes removed (`1.21.5`)**:
  - Extend `Item` directly in `GoodrockPickaxeItem` and configure via `settings.pickaxe(...)` followed by `.maxDamage(1)`.
- **Armor settings helper (`1.21.5+`)**:
  - Replace `ArmorMaterial#applySettings` with `settings.armor(ModArmorMaterials.GOODROCK, type).maxDamage(1)`.
- **Shield blocking replaced (`1.21.5+`)**:
  - `LivingEntity#blockedByShield` was removed in favor of `DataComponentTypes.BLOCKS_ATTACKS` (`BlocksAttacksComponent`). Because `getDamageBlockedAmount(...)` applies durability/hit side effects, `GoodrockMod#isBlockedByActiveShield` evaluates `entity.getBlockingItem()` and `BlocksAttacksComponent#getDamageReductionAmount(...)` read-only inside `ALLOW_DAMAGE`.
- **World API renames (`1.21.9+`)**: `entity.getWorld()` -> `entity.getEntityWorld()`, `world.isClient` -> `world.isClient()`.
- **Modular F3 debug screen (`1.21.9–1.21.11`)**:
  - Retarget `DebugHudMixin` to `net.minecraft.client.gui.hud.debug.LookingAtBlockDebugHudEntry#render` (`World#getBlockState`).
- **Jade `21.1.6+fabric`**: `JadeClient#drawBreakingProgress` parameter `TooltipRect` changed to `TooltipAnimation` and `IBoxElement` changed to `BoxElement`.

### Minecraft 26.3+ (from `1.21.11`)
- **Toolchain & Unobfuscated Mojang Names**:
  - Requires **JDK 25**, Gradle `9.9.4`, and `net.fabricmc.fabric-loom` `1.20.2` (`implementation`/`compileOnly`, no Yarn mappings). Update all 4 mixin configs to `"compatibilityLevel": "JAVA_25"`.
  - Note that MC `26.3` uses `net.minecraft.resources.Identifier` (not `ResourceLocation`).
- **Registry, Block & Item renames**:
  - `BuiltInRegistries`, `ResourceKey.create`, `BlockBehaviour.Properties#setId`, `PushReaction.IMMOVEABLE`, `Item.Properties#durability(1)` after `#pickaxe` / `#humanoidArmor`.
- **Client mixins**:
  - `LevelRenderer#destroyBlockProgress` moved to `ClientLevel#destroyBlockProgress` (`WorldRendererMixin` targets `ClientLevel`).
  - `DebugEntryLookingAt` split into `BlockStateInfo` and `BlockTagInfo`; `DebugHudMixin` targets both (`@Mixin({DebugEntryLookingAt.BlockStateInfo.class, DebugEntryLookingAt.BlockTagInfo.class})`) so both the block name/properties and Bedrock tags stay disguised in F3.
- **Jade `26.3.5+fabric`**: `JadeClient#drawBreakingProgress` was replaced by `snownee.jade.addon.vanilla.BreakingProgressProvider#getProgress(BoxElement, Accessor<?>, float)` and instance field `progressAlpha`.
- **Worldgen overhaul (`Feature` interface)**:
  - `net.minecraft.world.level.levelgen.feature.Feature` is now an interface with `MapCodec<? extends Feature> codec()` and `place(WorldGenLevel, ChunkGenerator, RandomSource, BlockPos)`.
  - Register `GoodrockFeature.CODEC` to `BuiltInRegistries.FEATURE_TYPE`, and place the feature JSON at `data/goodrock/worldgen/feature/goodrock_replacement.json` (replacing `worldgen/configured_feature/`).
- **Datapack schema updates**:
  - `LootPool` replaces `"conditions": [...]` with singular `"condition": "minecraft:tool/can_silk_touch"` in `data/goodrock/loot_table/blocks/goodrock.json`.
  - `minecraft:recipe_unlocked` criteria rename `"recipe"` -> `"recipes"` across recipe unlock advancements.
