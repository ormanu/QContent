package ormanu.qcontent.mixin;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ormanu.qcontent.enchantment.ModEnchantments;
import ormanu.qcontent.util.SkyburstHelper;

@Mixin(Player.class)
public abstract class PlayerProjectileMixin {

    @Inject(method = "getProjectile", at = @At("HEAD"), cancellable = true)
    private void restrictSkyburstToFireworks(ItemStack shootable, CallbackInfoReturnable<ItemStack> cir) {
        Player player = (Player) (Object) this;

        if (!(shootable.getItem() instanceof CrossbowItem)) {
            return;
        }

        if (!ModEnchantments.hasSkyburst(shootable, player.level().registryAccess())) {
            return;
        }

        cir.setReturnValue(SkyburstHelper.findFireworkForCrossbow(player));
    }
}