package ormanu.qcontent.items.custom;

import eu.pb4.trinkets.api.TrinketAttachment;
import eu.pb4.trinkets.api.TrinketsApi;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

public class SantaHatItem extends Item {
    public SantaHatItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(LivingEntity entity) {
        if (entity == null) return false;

        TrinketAttachment attachment = TrinketsApi.getAttachment(entity);
        if (attachment == null) return false;

        Predicate<ItemStack> hatPredicate = stack -> stack.getItem() instanceof SantaHatItem;
        return attachment.isEquipped(hatPredicate);
    }

    public static void handleSantaHatTick(LivingEntity entity) {
        if (entity.level().isClientSide() || !isEquipped(entity)) {
            return;
        }

        // Trigger every 3 seconds (60 ticks) while equipped in a Trinket slot
        if (entity.level().getGameTime() % 60L != 0L) {
            return;
        }

        entity.addEffect(new MobEffectInstance(
                MobEffects.REGENERATION,
                80,
                0,
                true,
                false,
                true
        ));

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.SNOWFLAKE,
                    entity.getX(),
                    entity.getY() + entity.getEyeHeight() + 0.35,
                    entity.getZ(),
                    6,
                    0.35,
                    0.2,
                    0.35,
                    0.01
            );
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void appendHoverText(ItemStack stack,
                                TooltipContext context,
                                TooltipDisplay displayComponent,
                                Consumer<Component> textConsumer,
                                TooltipFlag type) {
        textConsumer.accept(Component.literal("Fresh from Santa's Workshop")
                .withStyle(ChatFormatting.RED, ChatFormatting.ITALIC));
        textConsumer.accept(Component.literal("Holiday Cheer")
                .withStyle(ChatFormatting.GREEN));
        textConsumer.accept(Component.empty());
        textConsumer.accept(Component.literal("When Equipped")
                .withStyle(ChatFormatting.GRAY));
        textConsumer.accept(Component.literal("Periodic Regeneration & Snowflakes")
                .withStyle(ChatFormatting.BLUE));
    }
}