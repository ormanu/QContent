package ormanu.qcontent.compat;

import moriyashiine.enchancement.common.component.entity.enchantmenteffectcomponenttype.LeechingTridentComponent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;

public final class EnchancementCompat {
    private EnchancementCompat() {}

    public static void initThrownTrident(LivingEntity owner, ItemStack tridentItem, ThrownTrident trident) {
        LeechingTridentComponent.maybeSet(owner, tridentItem, trident);
    }
}