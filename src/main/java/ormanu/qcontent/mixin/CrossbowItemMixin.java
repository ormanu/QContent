package ormanu.qcontent.mixin;

import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ormanu.qcontent.config.QConfig;
import ormanu.qcontent.enchantment.ModEnchantments;
import ormanu.qcontent.util.AirBoostManager;

@Mixin(CrossbowItem.class)
public class CrossbowItemMixin {

    @Inject(method = "shootProjectile", at = @At("TAIL"))
    private static void qcontent$boostPlayerAfterFireworkShot(
            LivingEntity shooter,
            Projectile projectile,
            int index,
            float speed,
            float divergence,
            float simulated,
            LivingEntity target,
            CallbackInfo ci
    ) {
        if (!(shooter instanceof Player player)) return;

        // Only trigger on the primary projectile (index == 0) so Multishot doesn't triple-boost if combined
        if (index != 0) return;

        if (projectile.getType() != EntityTypes.FIREWORK_ROCKET) return;

        // Resolve the crossbow stack being fired (works for both mainhand and offhand)
        ItemStack crossbow = player.getMainHandItem().getItem() instanceof CrossbowItem
                ? player.getMainHandItem()
                : player.getOffhandItem();

        if (!ModEnchantments.hasSkyburst(crossbow, player.level().registryAccess())) {
            return;
        }

        Vec3 look = player.getLookAngle().normalize();

        double recoilPower = QConfig.fireworkRecoilPower;
        double upwardKick = QConfig.fireworkUpwardKick;

        Vec3 recoilBoost = new Vec3(
                -look.x * recoilPower,
                Math.max(0.3, -look.y * recoilPower + upwardKick),
                -look.z * recoilPower
        );

        player.setDeltaMovement(player.getDeltaMovement().add(recoilBoost));
        if (player instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            ormanu.qcontent.advancement.ModCriteria.ROCKET_JUMP.trigger(serverPlayer);
        }

        AirBoostManager.setBoostUntilGround(player.getUUID());
    }
}