package ormanu.qcontent.event;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

public final class ModLootTweaks {
    private ModLootTweaks() {
    }

    public static void register() {
        // 1. Drowned holding a Trident drop it 100% of the time
        ServerEntityEvents.ENTITY_LOAD.register((entity, level) -> {
            if (entity instanceof Drowned drowned && drowned.getItemBySlot(EquipmentSlot.MAINHAND).is(Items.TRIDENT)) {
                drowned.setDropChance(EquipmentSlot.MAINHAND, 1.0F);
            }
        });

        // 2. Looting adds bonus Nether Stars when killing the Wither
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!(entity instanceof WitherBoss wither) || !(entity.level() instanceof ServerLevel serverLevel)) {
                return;
            }
            if (!(damageSource.getEntity() instanceof LivingEntity attacker)) {
                return;
            }

            Holder<Enchantment> lootingHolder = serverLevel.registryAccess()
                    .lookupOrThrow(Registries.ENCHANTMENT)
                    .getOrThrow(Enchantments.LOOTING);

            ItemStack weapon = attacker.getMainHandItem();
            int lootingLevel = EnchantmentHelper.getItemEnchantmentLevel(lootingHolder, weapon);
            if (lootingLevel <= 0) {
                return;
            }

            // Vanilla already drops 1 guaranteed star; roll 0 to lootingLevel extra stars
            int bonusStars = serverLevel.getRandom().nextInt(lootingLevel + 1);
            if (bonusStars > 0) {
                ItemEntity extraDrop = new ItemEntity(
                        serverLevel,
                        wither.getX(),
                        wither.getY() + 0.5,
                        wither.getZ(),
                        new ItemStack(Items.NETHER_STAR, bonusStars)
                );
                extraDrop.setExtendedLifetime();
                serverLevel.addFreshEntity(extraDrop);
            }
        });
    }
}