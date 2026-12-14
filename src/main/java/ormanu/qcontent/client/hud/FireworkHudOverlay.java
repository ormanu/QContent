package ormanu.qcontent.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ormanu.qcontent.enchantment.ModEnchantments;
import ormanu.qcontent.util.SkyburstHelper;

public class FireworkHudOverlay {
    public static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath("qcontent", "firework_counter");

    private static ItemStack displayRocket;

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                FireworkHudOverlay::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null) {
            return;
        }

        ItemStack mainHand = player.getMainHandItem();
        ItemStack offHand = player.getOffhandItem();

        boolean holdingSkyburst = isSkyburstCrossbow(mainHand, player)
                || isSkyburstCrossbow(offHand, player);

        if (!holdingSkyburst) {
            return;
        }

        if (displayRocket == null) {
            displayRocket = new ItemStack(Items.FIREWORK_ROCKET);
        }

        int totalRockets = SkyburstHelper.countTotalFireworks(player);

        int x = (graphics.guiWidth() / 2) + 98;
        int y = graphics.guiHeight() - 20;

        graphics.item(displayRocket, x, y);

        int color = totalRockets == 0 ? 0xFFFF5555 : (totalRockets <= 3 ? 0xFFFFFF55 : 0xFFFFFFFF);
        String countText = String.valueOf(totalRockets);

        graphics.text(mc.font, countText, x + 18, y + 4, color, true);
    }

    private static boolean isSkyburstCrossbow(ItemStack stack, Player player) {
        return stack.getItem() instanceof CrossbowItem
                && ModEnchantments.hasSkyburst(stack, player.level().registryAccess());
    }
}