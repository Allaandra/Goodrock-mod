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
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlocksAttacks;
import net.minecraft.world.phys.Vec3;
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
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        GoodrockConfig.load();
        ModBlocks.register();
        ModArmorMaterials.register();
        ModItems.register();
        ModCriteria.register();
        ModWorldGen.register();

        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (!level.isClientSide() && state.is(ModBlocks.GOODROCK) && player instanceof ServerPlayer serverPlayer) {
                ModCriteria.BROKE_GOODROCK.trigger(serverPlayer);
                VOID_TRACKER.recordBreak(
                        serverPlayer.getUUID(),
                        level.dimension().identifier().toString(),
                        level.getGameTime()
                );
            }
        });

        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (VOID_TRACKER.isEmpty()) {
                return;
            }
            String dimensionId = level.dimension().identifier().toString();
            long worldTick = level.getGameTime();
            int bottomY = level.getMinY();
            for (ServerPlayer player : level.players()) {
                if (VOID_TRACKER.checkVoidFall(
                        player.getUUID(),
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
            VOID_TRACKER.clear(handler.player.getUUID());
            ARMOR_GUARD.clear(handler.player.getUUID());
        });

        ServerLifecycleEvents.SERVER_STOPPED.register(server -> {
            VOID_TRACKER.clearAll();
            ARMOR_GUARD.clearAll();
        });
    }

    private static boolean handleArmorDamageAnnihilation(LivingEntity entity, DamageSource source, float amount) {
        if (entity.level().isClientSide() || amount <= 0.0f || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return true;
        }
        if (isBlockedByActiveShield(entity, source, amount)) {
            return true;
        }

        long worldTick = entity.level().getGameTime();
        if (!source.is(DamageTypeTags.BYPASSES_COOLDOWN) && ARMOR_GUARD.isInGraceWindow(entity.getUUID(), worldTick)) {
            clearHazardEffects(entity, source);
            return false;
        }

        List<EquipmentSlot> equipped = new ArrayList<>(ARMOR_SLOTS.length);
        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (entity.getItemBySlot(slot).getItem() instanceof GoodrockArmorItem) {
                equipped.add(slot);
            }
        }
        if (equipped.isEmpty()) {
            return true;
        }

        EquipmentSlot chosenSlot = equipped.get(entity.getRandom().nextInt(equipped.size()));
        entity.getItemBySlot(chosenSlot).hurtAndBreak(1, entity, chosenSlot);
        ARMOR_GUARD.activateGraceWindow(entity.getUUID(), worldTick);
        clearHazardEffects(entity, source);
        entity.level().playSound(
                null,
                entity.getX(),
                entity.getY(),
                entity.getZ(),
                SoundEvents.SHIELD_BLOCK,
                entity.getSoundSource(),
                1.0f,
                0.85f
        );
        return false;
    }

    private static boolean isBlockedByActiveShield(LivingEntity entity, DamageSource source, float amount) {
        if (amount <= 0.0f) {
            return false;
        }
        ItemStack blockingItem = entity.getItemBlockingWith();
        if (blockingItem == null) {
            return false;
        }
        BlocksAttacks blocksAttacks = blockingItem.get(DataComponents.BLOCKS_ATTACKS);
        if (blocksAttacks == null || blocksAttacks.bypassedBy().map(set -> set.contains(source.typeHolder())).orElse(false)) {
            return false;
        }
        if (source.getDirectEntity() instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) {
            return false;
        }
        Vec3 sourcePos = source.getSourcePosition();
        double angle;
        if (sourcePos != null) {
            Vec3 look = Entity.calculateViewVector(0.0f, entity.getYHeadRot());
            Vec3 diff = sourcePos.subtract(entity.position());
            Vec3 horizontal = new Vec3(diff.x, 0.0, diff.z).normalize();
            angle = Math.acos(Mth.clamp(horizontal.dot(look), -1.0, 1.0));
        } else {
            angle = Math.PI;
        }
        return blocksAttacks.resolveBlockedDamage(source, amount, angle) >= amount;
    }

    private static void clearHazardEffects(LivingEntity entity, DamageSource source) {
        if (source.is(DamageTypeTags.IS_FIRE)) {
            entity.clearFire();
        }
        if (source.is(DamageTypes.MAGIC) && entity.hasEffect(MobEffects.POISON)) {
            entity.removeEffect(MobEffects.POISON);
        }
    }
}
