package fr.geoventure.geospace.fork.client;

import fr.geoventure.geospace.fork.ForkContent;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.client.Hud;
import fr.geoventure.geocore.gui.GuiDraw;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;

/**
 * hbm-space's two effect overlays ({@code ModEventHandlerClient}): while {@code flashbang} is active the whole screen is
 * covered by {@code overlay_flashbang.png} ({@code RenderScreenOverlay.renderFlashbangOverlay}, alpha-blended); while
 * {@code nitan} is active the health row is drawn over by the 81 x 12 "taint" bar of hbm-space's {@code overlay_misc.png}
 * (its cell 146,18; {@code renderTaintBar}, at {@code width / 2 - 92, height - 41}, after the hearts).
 */
public final class ForkHud {

    private ForkHud() {}

    private static final Identifier FLASHBANG = Ids.of("geospace", "textures/misc/overlay_flashbang.png");
    private static final Identifier TAINT_BAR = Ids.of("geospace", "textures/misc/overlay_taint_bar.png");

    public static void init() {
        Hud.addBeforeChat("geospace", "fork_effects", ForkHud::render);
    }

    private static void render(GuiGraphicsExtractor graphics) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || mc.gui.hud.isHidden()) return;
        int width = mc.getWindow().getGuiScaledWidth();
        int height = mc.getWindow().getGuiScaledHeight();

        // 1.7 drew it in the HEALTH Post event, only where hearts are drawn (survival / adventure)
        if (fr.geoventure.geocore.world.Effects.hasRegistered(player, ForkContent.NITAN_EFFECT.get())
                && !player.isCreative() && !player.isSpectator()) {
            GuiDraw.blit(graphics, TAINT_BAR, width / 2 - 92, height - 41, 0F, 0F, 81, 12, 81, 12);
        }
        if (fr.geoventure.geocore.world.Effects.hasRegistered(player, ForkContent.FLASHBANG_EFFECT.get())) {
            GuiDraw.blitUvFullscreen(graphics, FLASHBANG, 0F, 0F, 1F, 1F);
        }
    }
}
