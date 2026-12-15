package ormanu.qcontent.entity;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.arrow.ThrownTrident;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import ormanu.qcontent.compat.EnchancementCompat;
import ormanu.qcontent.component.ModDataComponents;
import ormanu.qcontent.items.ModItems;
import ormanu.qcontent.items.custom.StormTridentItem;
import ormanu.qcontent.mixin.ThrownTridentAccessor;

import java.util.List;

public class StormTridentEntity extends ThrownTrident {
    private static final int MOB_STUN_TICKS = 40;       // 2.0s against mobs
    private static final int PLAYER_STUN_TICKS = 20;    // 1.0s against players
    private static final double MOB_SHOCKWAVE_RADIUS = 4.0D;
    private static final double PLAYER_SHOCKWAVE_RADIUS = 2.5D;
    private static final float MOB_SHOCKWAVE_DAMAGE = 4.5F;
    private static final float PLAYER_SHOCKWAVE_DAMAGE = 2.0F;
    private static final String ORIGIN_SLOT_TAG = "OriginSlot";
    private int originSlot = -1;

    public void setOriginSlot(int slot) {
        this.originSlot = slot;
    }

    public StormTridentEntity(EntityType<? extends ThrownTrident> entityType, Level level) {
        super(entityType, level);
    }

    public StormTridentEntity(Level level, LivingEntity owner, ItemStack pickupItemStack) {
        this(ModEntityTypes.STORM_TRIDENT, level);
        this.setOwner(owner);
        this.setPos(owner.getX(), owner.getEyeY() - 0.1, owner.getZ());
        this.setPickupItemStack(pickupItemStack.copy());

        byte loyalty = 0;
        if (level instanceof ServerLevel serverLevel) {
            loyalty = (byte) EnchantmentHelper.getTridentReturnToOwnerAcceleration(
                    serverLevel, pickupItemStack, this
            );
        }
        this.entityData.set(ThrownTridentAccessor.getIdLoyalty(), loyalty);
        this.entityData.set(ThrownTridentAccessor.getIdFoil(), pickupItemStack.hasFoil());

        if (FabricLoader.getInstance().isModLoaded("enchancement")) {
            EnchancementCompat.initThrownTrident(owner, pickupItemStack, this);
        }
    }

    @Override
    public void playerTouch(Player player) {
        if (!this.level().isClientSide() && (this.isInGround() || this.isNoPhysics()) && this.shakeTime <= 0) {
            if (this.tryReturnToOriginSlot(player)) {
                player.take(this, 1);
                this.discard();
                return;
            }
        }
        super.playerTouch(player);
    }

    private boolean tryReturnToOriginSlot(Player player) {
        if (this.originSlot < 0) {
            return false;
        }

        ItemStack stack = this.getPickupItem();
        if (stack.isEmpty()) {
            return false;
        }

        var inventory = player.getInventory();
        if (this.originSlot < inventory.getContainerSize() && inventory.getItem(this.originSlot).isEmpty()) {
            inventory.setItem(this.originSlot, stack.copy());
            this.setPickupItemStack(ItemStack.EMPTY);
            return true;
        }

        return false;
    }


    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ModItems.StormTrident);
    }

    @Override
    public ItemStack getWeaponItem() {
        return this.getPickupItem();
    }

    @Override
    public void tick() {
        super.tick();

        // Keep ticking down cooldown while the trident is flying back or on the ground
        if (!this.level().isClientSide()) {
            ItemStack pickupStack = this.getPickupItem();
            int cd = pickupStack.getOrDefault(ModDataComponents.STORM_TRIDENT_COOLDOWN, 0);
            if (cd > 0) {
                if (cd == 1) {
                    pickupStack.remove(ModDataComponents.STORM_TRIDENT_COOLDOWN);
                } else {
                    pickupStack.set(ModDataComponents.STORM_TRIDENT_COOLDOWN, cd - 1);
                }
                this.setPickupItemStack(pickupStack);
            }
        }
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        super.onHitEntity(result);

        if (!(this.level() instanceof ServerLevel serverLevel)) {
            return;
        }
        if (!(result.getEntity() instanceof LivingEntity target) || target == this.getOwner()) {
            return;
        }

        ItemStack stack = this.getPickupItem();
        if (StormTridentItem.isOnCooldown(stack)) {
            return;
        }

        boolean hitPlayer = target instanceof Player;
        applyStun(serverLevel, target, hitPlayer);
        applyShockwaveAoE(serverLevel, target, hitPlayer);

        // Start 10-second golden bar cooldown on the trident
        StormTridentItem.startCooldown(stack, StormTridentItem.ABILITY_COOLDOWN_TICKS);
        this.setPickupItemStack(stack);
    }

    private void applyStun(ServerLevel serverLevel, LivingEntity target, boolean isPlayer) {
        int stunTicks = isPlayer ? PLAYER_STUN_TICKS : MOB_STUN_TICKS;
        int slownessAmp = isPlayer ? 5 : 10;

        if (!isPlayer) {
            target.setDeltaMovement(Vec3.ZERO);
        } else {
            // Lighter momentum damp on players so PvP isn't a hard freeze
            target.setDeltaMovement(target.getDeltaMovement().multiply(0.25, 0.5, 0.25));
            if (target instanceof ServerPlayer serverPlayer) {
                serverPlayer.connection.send(new ClientboundSetEntityMotionPacket(serverPlayer));
            }
        }

        target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, stunTicks, slownessAmp, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.MINING_FATIGUE, stunTicks, 4, false, false, true));
        target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, stunTicks, 2, false, false, true));

        serverLevel.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                target.getX(),
                target.getY() + target.getBbHeight() * 0.5,
                target.getZ(),
                isPlayer ? 14 : 28,
                0.35, 0.5, 0.35,
                0.08
        );
        serverLevel.playSound(
                null,
                target.blockPosition(),
                SoundEvents.LIGHTNING_BOLT_IMPACT,
                SoundSource.PLAYERS,
                isPlayer ? 0.6F : 0.85F,
                1.5F
        );
    }

    private void applyShockwaveAoE(ServerLevel serverLevel, LivingEntity primaryTarget, boolean isPlayer) {
        double radius = isPlayer ? PLAYER_SHOCKWAVE_RADIUS : MOB_SHOCKWAVE_RADIUS;
        float damage = isPlayer ? PLAYER_SHOCKWAVE_DAMAGE : MOB_SHOCKWAVE_DAMAGE;

        List<LivingEntity> nearby = serverLevel.getEntitiesOfClass(
                LivingEntity.class,
                primaryTarget.getBoundingBox().inflate(radius),
                entity -> entity.isAlive()
                        && entity != primaryTarget
                        && entity != this.getOwner()
                        && !entity.isAlliedTo(this.getOwner())
        );

        DamageSource shockwaveSource = this.getOwner() instanceof Player player
                ? serverLevel.damageSources().playerAttack(player)
                : this.getOwner() instanceof LivingEntity ownerLiving
                ? serverLevel.damageSources().mobAttack(ownerLiving)
                : serverLevel.damageSources().lightningBolt();

        for (LivingEntity nearbyTarget : nearby) {
            if (nearbyTarget.distanceToSqr(primaryTarget) <= radius * radius) {
                nearbyTarget.hurtServer(serverLevel, shockwaveSource, damage);
            }
        }

        serverLevel.sendParticles(
                ParticleTypes.ELECTRIC_SPARK,
                primaryTarget.getX(),
                primaryTarget.getY() + 0.3,
                primaryTarget.getZ(),
                isPlayer ? 18 : 40,
                radius * 0.4, 0.25, radius * 0.4,
                0.05
        );
    }
}