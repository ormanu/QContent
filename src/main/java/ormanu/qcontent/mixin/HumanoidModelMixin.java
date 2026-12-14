package ormanu.qcontent.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ormanu.qcontent.items.ModItems;

@Mixin(HumanoidModel.class)
public class HumanoidModelMixin<T extends HumanoidRenderState> {
    @Shadow @Final public ModelPart rightArm;
    @Shadow @Final public ModelPart leftArm;
    @Shadow @Final public ModelPart body;

    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
    private void qcontent$applyTwoHandPose(T state, CallbackInfo ci) {
        ItemStack mainHand = state.rightHandItemStack;
        ItemStack offHand  = state.leftHandItemStack;

        boolean main = qcontent$isTwoHandWeapon(mainHand);
        boolean off  = qcontent$isTwoHandWeapon(offHand);
        if (!main && !off) return;

        boolean rightHanded = main;

        if (state.isUsingItem) {
            if (mainHand.is(ModItems.RefinedSword) || offHand.is(ModItems.RefinedSword)) {
                qcontent$applyRefinedFrontParryPose(rightHanded);
            } else {
                qcontent$applyParryPose(rightHanded);
            }
            return;
        }

        // 1. Always start from the two-handed idle pose so start (0.0) and end (1.0) match seamlessly
        qcontent$applyIdlePose(rightHanded, state.ageInTicks);

        // 2. Smoothly layer the two-handed swing on top when attacking
        if (state.swingAnimation > 0.0F) {
            qcontent$applyTwoHandSwing(rightHanded, state.swingAnimation);
        }
    }

    @Unique
    private boolean qcontent$isTwoHandWeapon(ItemStack stack) {
        return stack.is(ModItems.LongSword)
                || stack.is(ModItems.RefinedSword);
    }

    @Unique
    private void qcontent$applyIdlePose(boolean rightHanded, float ageInTicks) {
        float sway  = (float) Math.sin(ageInTicks * 0.08F) * 0.03F;
        float sway2 = (float) Math.sin(ageInTicks * 0.05F) * 0.02F;

        if (rightHanded) {
            this.rightArm.xRot = -0.85F + sway;
            this.rightArm.yRot = -0.15F + sway2;
            this.rightArm.zRot = 0.0F;

            this.leftArm.xRot = -1.15F - sway;
            this.leftArm.yRot = 0.65F - sway2;
            this.leftArm.zRot = 0.0F;
        } else {
            this.rightArm.xRot = -1.15F - sway;
            this.rightArm.yRot = -0.65F + sway2;
            this.rightArm.zRot = 0.0F;

            this.leftArm.xRot = -0.85F + sway;
            this.leftArm.yRot = 0.15F - sway2;
            this.leftArm.zRot = 0.0F;
        }
    }

    /**
     * Makes the support arm follow the swinging arm during attack so it stays on the weapon.
     * lockRightArm = true -> right arm is support arm
     * lockRightArm = false -> left arm is support arm
     */
    @Unique
    private void qcontent$applyTwoHandSwing(boolean rightHanded, float swingAnimation) {
        // Pure bell curve: strictly 0.0 at t=0.0 AND strictly 0.0 at t=1.0
        float s = Mth.sin(swingAnimation * (float) Math.PI);
        // Smooth ease-in / ease-out envelope (zero velocity at both ends!)
        float envelope = s * s;

        // Asymmetric wind-up -> slash curve that STILL hits 0.0 at both t=0.0 and t=1.0
        // sin(PI * t) * cos(PI * t) = 0.5 * sin(2 * PI * t), which is 0 at t=0, 0.5, and 1.0!
        float windAndSlash = Mth.sin(swingAnimation * (float) Math.PI * 2.0F);

        if (rightHanded) {
            // Pull up slightly first (-windAndSlash), then cleave down (+envelope)
            this.rightArm.xRot += (-0.45F * windAndSlash) + (0.75F * envelope);
            this.rightArm.yRot += -0.45F * envelope;
            this.rightArm.zRot += -0.20F * envelope;

            // Smoothly twist the torso with the two-handed swing (overwriting vanilla's snappy body twist)
            this.body.yRot = -0.25F * envelope;

            // Keep left (support) arm glued to the grip
            this.leftArm.xRot = this.rightArm.xRot - 0.30F;
            this.leftArm.yRot = this.rightArm.yRot + 0.80F;
            this.leftArm.zRot = this.rightArm.zRot;
        } else {
            this.leftArm.xRot += (-0.45F * windAndSlash) + (0.75F * envelope);
            this.leftArm.yRot += 0.45F * envelope;
            this.leftArm.zRot += 0.20F * envelope;

            this.body.yRot = 0.25F * envelope;

            this.rightArm.xRot = this.leftArm.xRot - 0.30F;
            this.rightArm.yRot = this.leftArm.yRot - 0.80F;
            this.rightArm.zRot = this.leftArm.zRot;
        }
    }

    @Unique
    private void qcontent$applyParryPose(boolean rightHanded) {
        if (rightHanded) {
            this.rightArm.xRot = -0.85F;
            this.rightArm.yRot = -0.9F;
            this.rightArm.zRot = 0.3F;

            this.leftArm.xRot = -0.8F;
            this.leftArm.yRot = 0.35F;
            this.leftArm.zRot = -0.2F;
        } else {
            this.rightArm.xRot = -0.8F;
            this.rightArm.yRot = -0.35F;
            this.rightArm.zRot = 0.2F;

            this.leftArm.xRot = -0.85F;
            this.leftArm.yRot = 0.9F;
            this.leftArm.zRot = -0.3F;
        }
    }
    @Unique
    private void qcontent$applyRefinedFrontParryPose(boolean rightHanded) {
        // "Front guard": both hands forward, close together, centered.
        // Mostly symmetric so it looks fixed in front of the player.
        if (rightHanded) {
            this.rightArm.xRot = -1.35F;
            this.rightArm.yRot = -0.10F;
            this.rightArm.zRot = 0.05F;

            this.leftArm.xRot = -1.35F;
            this.leftArm.yRot = 0.20F;
            this.leftArm.zRot = -0.05F;
        } else {
            // mirrored
            this.rightArm.xRot = -1.35F;
            this.rightArm.yRot = -0.20F;
            this.rightArm.zRot = 0.05F;

            this.leftArm.xRot = -1.35F;
            this.leftArm.yRot = 0.10F;
            this.leftArm.zRot = -0.05F;
        }
    }
}