package ormanu.qcontent.client.hud;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import ormanu.qcontent.config.QConfig;
import ormanu.qcontent.enchantment.ModEnchantments;
import ormanu.qcontent.util.SkyburstHelper;

public class FireworkHudOverlay {
    public static final Identifier HUD_ID =
            Identifier.fromNamespaceAndPath("qcontent", "firework_counter");

    // Uses vanilla's offhand slot sprites directly so resource packs (including dark mode) apply automatically
    private static final Identifier VANILLA_OFFHAND_RIGHT =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_right");
    private static final Identifier VANILLA_OFFHAND_LEFT =
            Identifier.withDefaultNamespace("hud/hotbar_offhand_left");

    private static final int SPRITE_WIDTH = 29;
    private static final int SPRITE_HEIGHT = 24;

    private static ItemStack displayRocket;

    public static void register() {
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.HOTBAR,
                HUD_ID,
                FireworkHudOverlay::render
        );
    }

    private static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        if (!QConfig.fireworkHudEnabled) {
            return;
        }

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
        String countText = String.valueOf(totalRockets);

        int screenWidth = graphics.guiWidth();
        int screenHeight = graphics.guiHeight();
        int textWidth = mc.font.width(countText);
        int hudWidth = SPRITE_WIDTH + 4 + textWidth;
        int hudHeight = SPRITE_HEIGHT;
        int margin = 8;

        // Flip sprite orientation for left-side anchors so the rounded edge faces outward
        boolean useLeftSprite = QConfig.fireworkHudAnchor == QConfig.HudAnchor.TOP_LEFT
                || QConfig.fireworkHudAnchor == QConfig.HudAnchor.BOTTOM_LEFT;
        Identifier slotSprite = useLeftSprite ? VANILLA_OFFHAND_LEFT : VANILLA_OFFHAND_RIGHT;

        int baseX;
        int baseY;

        switch (QConfig.fireworkHudAnchor) {
            case HOTBAR_RIGHT -> {
                baseX = (screenWidth / 2) + 91; // Sits right beside the hotbar's right edge (182 / 2 = 91)
                baseY = screenHeight - 23;
            }
            case ABOVE_HOTBAR -> {
                baseX = (screenWidth / 2) - (hudWidth / 2);
                baseY = screenHeight - 54 - hudHeight;
            }
            case TOP_LEFT -> {
                baseX = margin;
                baseY = margin;
            }
            case TOP_RIGHT -> {
                baseX = screenWidth - hudWidth - margin;
                baseY = margin;
            }
            case BOTTOM_LEFT -> {
                baseX = margin;
                baseY = screenHeight - hudHeight - margin;
            }
            case BOTTOM_RIGHT -> {
                baseX = screenWidth - hudWidth - margin;
                baseY = screenHeight - hudHeight - margin;
            }
            case CROSSHAIR -> {
                baseX = (screenWidth / 2) + 12;
                baseY = (screenHeight / 2) - (hudHeight / 2);
            }
            default -> {
                baseX = (screenWidth / 2) + 91;
                baseY = screenHeight - 23;
            }
        }

        int x = baseX + QConfig.fireworkHudOffsetX;
        int y = baseY + QConfig.fireworkHudOffsetY;

        // 1. Draw vanilla offhand slot sprite (29x24)
        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, slotSprite, x, y, SPRITE_WIDTH, SPRITE_HEIGHT);

        // 2. Center the 16x16 firework inside the slot area (vanilla uses +10 for right, +3 for left, +4 for Y)
        int itemX = x + (useLeftSprite ? 3 : 10);
        int itemY = y + 4;
        graphics.item(displayRocket, itemX, itemY);

        // 3. Draw rocket count vertically centered next to the slot
        int color = totalRockets == 0 ? 0xFFFF5555 : (totalRockets <= 3 ? 0xFFFFFF55 : 0xFFFFFFFF);
        int textY = y + (SPRITE_HEIGHT - mc.font.lineHeight) / 2 + 1;
        graphics.text(mc.font, countText, x + SPRITE_WIDTH + 4, textY, color, true);
    }

    private static boolean isSkyburstCrossbow(ItemStack stack, Player player) {
        return stack.getItem() instanceof CrossbowItem
                && ModEnchantments.hasSkyburst(stack, player.level().registryAccess());
    }
}