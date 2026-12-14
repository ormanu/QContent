package ormanu.qcontent.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import ormanu.qcontent.enchantment.ModEnchantments;

public final class SkyburstHelper {

    private SkyburstHelper() {
    }

    public static ItemStack findFireworkForCrossbow(Player player) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.is(Items.FIREWORK_ROCKET)) {
                return held;
            }
        }

        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack invStack = inventory.getItem(i);
            if (invStack.is(Items.FIREWORK_ROCKET)) {
                return invStack;
            }
        }

        if (player.hasInfiniteMaterials()) {
            return new ItemStack(Items.FIREWORK_ROCKET);
        }

        return ItemStack.EMPTY;
    }

    public static int countTotalFireworks(Player player) {
        int total = 0;

        Inventory inventory = player.getInventory();
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.is(Items.FIREWORK_ROCKET)) {
                total += stack.getCount();
            }
        }

        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack held = player.getItemInHand(hand);
            if (held.getItem() instanceof CrossbowItem
                    && ModEnchantments.hasSkyburst(held, player.level().registryAccess())) {
                ChargedProjectiles charged = held.get(DataComponents.CHARGED_PROJECTILES);
                if (charged != null && !charged.isEmpty()) {
                    for (var projectileEntry : charged.items()) {
                        ItemStack projectile = projectileEntry.create();
                        if (projectile.is(Items.FIREWORK_ROCKET)) {
                            total += projectile.getCount();
                        }
                    }
                }
            }
        }

        return total;
    }
}