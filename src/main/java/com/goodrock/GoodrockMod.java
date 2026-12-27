package com.goodrock;

import com.goodrock.config.GoodrockConfig;
import com.goodrock.item.GoodrockArmorItem;
import com.goodrock.registry.ModArmorMaterials;
import com.goodrock.registry.ModBlocks;
import com.goodrock.registry.ModCriteria;
import com.goodrock.registry.ModItems;
import com.goodrock.worldgen.ModWorldGen;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.BlocksAttacksComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.projectile.PersistentProjectileEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.DamageTypeTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

public class GoodrockMod implements ModInitializer {
    public static final String MOD_ID = "goodrock";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private static final GoodrockVoidTracker VOID_TRACKER = new GoodrockVoidTracker();
    private static final GoodrockArmorGuard ARMOR_GUARD = new GoodrockArmorGuard();
    private static final EquipmentSlot[] ARMOR_SLOTS = {
            EquipmentSlot.HEAD,
            EquipmentSlot.CHEST,
            EquipmentSlot.LEGS,
            EquipmentSlot.FEET
    };

    public static Identifier id(String path) {
        return Identifier.of(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        GoodrockConfig.load();
        ModBlocks.register();
        ModArmorMaterials.register();
        ModItems.register();
        ModCriteria.register();
        ModWorldGen.register();

        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, blockEntity) -> {
            if (!world.isClient() && state.isOf(ModBlocks.GOODROCK) && player instanceof ServerPlayerEntity serverPlayer) {
                ModCriteria.BROKE_GOODROCK.trigger(serverPlayer);
                VOID_TRACKER.recordBreak(
                        serverPlayer.getUuid(),
                        world.getRegistryKey().getValue().toString(),
                        world.getTime()
                );
            }
        });

        ServerTickEvents.END_WORLD_TICK.register(world -> {
            if (VOID_TRACKER.isEmpty()) {
                return;
            }
            String dimensionId = world.getRegistryKey().getValue().toString();
            long worldTick = world.getTime();
            int bottomY = world.getBottomY();
            for (ServerPlayerEntity player : world.getPlayers()) {
                if (VOID_TRACKER.checkVoidFall(
                        player.getUuid(),
                        dimensionId,
                        worldTick,
                        player.getY(),
                        bottomY,
                        player.isSpectator()
                )) {
                    ModCriteria.FELL_THROUGH_GOODROCK.trigger(player);
                }
            }
        });

        ServerLivingEntityEvents.ALLOW_DAMAGE.register(GoodrockMod::handleArmorDamageAnnihilation);

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) -> {
            VOID_TRACKER.clear(handler.player.getUuid());
            ARMOR_GUARD.clear(handler.player.getUuid());
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            VOID_TRACKER.clearAll();
            ARMOR_GUARD.clearAll();
        });
    }

    private static boolean handleArmorDamageAnnihilation(LivingEntity entity, DamageSource source, float amount) {
        if (entity.getEntityWorld().isClient() || amount <= 0.0f || source.isIn(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        if (isBlockedByActiveShield(entity, source, amount)) {
            return true;
        }

        long worldTick = entity.getEntityWorld().getTime();
        if (!source.isIn(DamageTypeTags.BYPASSES_COOLDOWN) && ARMOR_GUARD.isInGraceWindow(entity.getUuid(), worldTick)) {
            clearHazardEffects(entity, source);
            return false;
        }

        List<EquipmentSlot> equipped = new ArrayList<>(ARMOR_SLOTS.length);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (entity.getEquippedStack(slot).getItem() instanceof GoodrockArmorItem) {
                equipped.add(slot);
            }
        }
        if (equipped.isEmpty()) {
            return true;
        }

        EquipmentSlot chosenSlot = equipped.get(entity.getRandom().nextInt(equipped.size()));
        entity.getEquippedStack(chosenSlot).damage(1, entity, chosenSlot);
        ARMOR_GUARD.activateGraceWindow(entity.getUuid(), worldTick);
        clearHazardEffects(entity, source);
        entity.getEntityWorld().playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                SoundEvents.ITEM_SHIELD_BLOCK,
                entity.getSoundCategory(),
                1.0f,
                0.85f
        );
        return false;
    }

    private static boolean isBlockedByActiveShield(LivingEntity entity, DamageSource source, float amount) {
        if (amount <= 0.0f) {
            return false;
        }
        ItemStack blockingItem = entity.getBlockingItem();
        if (blockingItem == null) {
            return false;
        }
        BlocksAttacksComponent blocksAttacks = blockingItem.get(DataComponentTypes.BLOCKS_ATTACKS);
        if (blocksAttacks == null || blocksAttacks.bypassedBy().map(source::isIn).orElse(false)) {
            return false;
        }
        if (source.getSource() instanceof PersistentProjectileEntity projectile && projectile.getPierceLevel() > 0) {
            return false;
        }
        Vec3d sourcePos = source.getPosition();
        double angle;
        if (sourcePos != null) {
            Vec3d look = entity.getRotationVector(0.0f, entity.getHeadYaw());
            Vec3d diff = sourcePos.subtract(entity.getEntityPos());
            Vec3d horizontal = new Vec3d(diff.x, 0.0, diff.z).normalize();
            angle = Math.acos(Math.clamp(horizontal.dotProduct(look), -1.0, 1.0));
        } else {
            angle = Math.PI;
        }
        return blocksAttacks.getDamageReductionAmount(source, amount, angle) >= amount;
    }

    private static void clearHazardEffects(LivingEntity entity, DamageSource source) {
        if (source.isIn(DamageTypeTags.IS_FIRE)) {
            entity.extinguish();
        }
        if (source.isOf(DamageTypes.MAGIC) && entity.hasStatusEffect(StatusEffects.POISON)) {
            entity.removeStatusEffect(StatusEffects.POISON);
        }
    }
}
