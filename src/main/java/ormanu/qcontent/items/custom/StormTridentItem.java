package ormanu.qcontent.items.custom;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import ormanu.qcontent.component.ModDataComponents;
import ormanu.qcontent.entity.StormTridentEntity;

import java.util.function.Consumer;

public class StormTridentItem extends TridentItem {
    public StormTridentItem(Properties properties) {
        super(properties);
    }

    public static final int ABILITY_COOLDOWN_TICKS = 200; // 10 seconds
    private static final int GOLDEN_BAR_COLOR = 0xFFCC33;

    public static void startCooldown(ItemStack stack, int durationTicks) {
        stack.set(ModDataComponents.STORM_TRIDENT_COOLDOWN, durationTicks);
    }

    public static boolean isOnCooldown(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.STORM_TRIDENT_COOLDOWN, 0) > 0;
    }

    @Override
    public boolean releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeLeft) {
        if (!(livingEntity instanceof Player player)) {
            return false;
        }

        int chargeTime = this.getUseDuration(stack, livingEntity) - timeLeft;
        if (chargeTime < 10) {
            return false;
        }

        // Let vanilla handle Riptide if enchanted with Riptide
        if (EnchantmentHelper.getTridentSpinAttackStrength(stack, player) > 0.0F) {
            return super.releaseUsing(stack, level, livingEntity, timeLeft);
        }

        if (level instanceof ServerLevel serverLevel) {
            stack.hurtWithoutBreaking(1, player);
            StormTridentEntity trident = new StormTridentEntity(serverLevel, player, stack);

            int originSlot = (player.getUsedItemHand() == InteractionHand.OFF_HAND)
                    ? Inventory.SLOT_OFFHAND
                    : player.getInventory().getSelectedSlot();
            trident.setOriginSlot(originSlot);

            trident.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 2.5F, 1.0F);
            if (player.hasInfiniteMaterials()) {
                trident.pickup = AbstractArrow.Pickup.CREATIVE_ONLY;
            }

            serverLevel.addFreshEntity(trident);
            level.playSound(null, trident, SoundEvents.TRIDENT_THROW.value(), SoundSource.PLAYERS, 1.0F, 1.0F);
            if (!player.hasInfiniteMaterials()) {
                player.getInventory().removeItem(stack);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return true;
    }

    @Override
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }

    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity entity, @Nullable EquipmentSlot slot) {
        int cd = stack.getOrDefault(ModDataComponents.STORM_TRIDENT_COOLDOWN, 0);
        if (cd > 0) {
            if (cd == 1) {
                stack.remove(ModDataComponents.STORM_TRIDENT_COOLDOWN);
            } else {
                stack.set(ModDataComponents.STORM_TRIDENT_COOLDOWN, cd - 1);
            }
        }
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int remaining = Mth.clamp(
                stack.getOrDefault(ModDataComponents.STORM_TRIDENT_COOLDOWN, 0),
                0,
                ABILITY_COOLDOWN_TICKS
        );
        if (remaining == 0) {
            return 13; // Full bar when ready
        }
        float progress = 1.0F - ((float) remaining / (float) ABILITY_COOLDOWN_TICKS);
        return Math.round(Mth.clamp(progress, 0.0F, 1.0F) * 13.0F);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return GOLDEN_BAR_COLOR;
    }

    @Deprecated
    @Override
    public void appendHoverText(
            ItemStack stack,
            TooltipContext context,
            TooltipDisplay display,
            Consumer<Component> tooltipAdder,
            TooltipFlag flag
    ) {
        super.appendHoverText(stack, context, display, tooltipAdder, flag);

        int remainingTicks = stack.getOrDefault(ModDataComponents.STORM_TRIDENT_COOLDOWN, 0);
        if (remainingTicks <= 0) {
            tooltipAdder.accept(Component.literal("Shockwave: Ready").withStyle(ChatFormatting.GOLD));
        } else {
            float secondsLeft = remainingTicks / 20.0F;
            tooltipAdder.accept(
                    Component.literal(String.format("Shockwave: Recharging (%.1fs)", secondsLeft))
                            .withStyle(ChatFormatting.YELLOW)
            );
        }
        tooltipAdder.accept(
                Component.literal("Stuns targets & deals AoE shock damage (10s cooldown).")
                        .withStyle(ChatFormatting.GRAY)
        );
    }
}
