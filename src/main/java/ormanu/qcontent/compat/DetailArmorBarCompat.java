package ormanu.qcontent.compat;

import com.redlimerl.detailab.api.DetailArmorBarAPI;
import com.redlimerl.detailab.api.render.ArmorBarRenderManager;
import com.redlimerl.detailab.api.render.TextureOffset;
import net.minecraft.resources.Identifier; // or ResourceLocation depending on your 26.3 mappings
import net.minecraft.world.item.ItemStack;
import ormanu.qcontent.QContent;
import ormanu.qcontent.items.ModItems;

public final class DetailArmorBarCompat {
    private static final Identifier REFINED_ARMOR_TEX =
            Identifier.fromNamespaceAndPath(QContent.MOD_ID, "textures/gui/refined_armor_bar.png");

    private DetailArmorBarCompat() {
    }

    public static void register() {
        ArmorBarRenderManager refinedManager = new ArmorBarRenderManager(
                REFINED_ARMOR_TEX,
                18, // textureWidth
                9,  // textureHeight
                new TextureOffset(9, 0),  // full armor icon (x=9, y=0)
                new TextureOffset(0, 0),  // half armor icon (x=0, y=0)
                new TextureOffset(0, 0),  // outline offset (adjust if separate)
                new TextureOffset(0, 0)   // half outline offset (adjust if separate)
        );

        DetailArmorBarAPI.customArmorBarBuilder()
                .armor(
                        ModItems.REFINED_HELMET,
                        ModItems.REFINED_CHESTPLATE,
                        ModItems.REFINED_LEGGINGS,
                        ModItems.REFINED_BOOTS
                )
                .render((ItemStack stack) -> refinedManager)
                .register();
    }
}