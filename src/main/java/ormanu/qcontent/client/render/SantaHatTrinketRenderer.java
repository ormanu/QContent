package ormanu.qcontent.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import eu.pb4.trinkets.api.TrinketSlotAccess;
import eu.pb4.trinkets.api.client.TrinketRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4fc;

public class SantaHatTrinketRenderer implements TrinketRenderer {
    private final ItemStackRenderState itemRenderState = new ItemStackRenderState();

    @Override
    public void submit(ItemStack stack,
                       TrinketSlotAccess slotAccess,
                       EntityModel<? extends LivingEntityRenderState> contextModel,
                       PoseStack poseStack,
                       SubmitNodeCollector submitNodeCollector,
                       int light,
                       LivingEntityRenderState renderState,
                       float limbAngle,
                       float limbDistance) {

        if (!(contextModel instanceof HumanoidModel<?> humanoidModel)) {
            return;
        }

        poseStack.pushPose();

        // Follow player head
        humanoidModel.head.translateAndRotate(poseStack);

        poseStack.translate(0.0F, -0.23F, 0.0F);
        poseStack.rotate(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(0.625F, 0.625F, 0.625F);

        ItemModelResolver resolver = Minecraft.getInstance().getItemModelResolver();
        resolver.updateForNonLiving(
                this.itemRenderState,
                stack,
                ItemDisplayContext.HEAD,
                Minecraft.getInstance().player
        );

        this.itemRenderState.submit(
                poseStack,
                submitNodeCollector,
                light,
                OverlayTexture.NO_OVERLAY,
                0
        );

        poseStack.popPose();
    }
}