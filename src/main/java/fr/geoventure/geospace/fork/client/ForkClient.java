package fr.geoventure.geospace.fork.client;

import fr.geoventure.geontm.client.render.CondenserRenderer;
import fr.geoventure.geontm.client.render.DamagedView;
import fr.geoventure.geontm.client.render.RenderChungus;
import fr.geoventure.geontm.inventory.gui.GUISILEX;
import fr.geoventure.geospace.client.DuoDecAura;
import fr.geoventure.geospace.client.SatelliteTooltips;
import fr.geoventure.geospace.fork.ForkCapes;
import fr.geoventure.geospace.fork.ForkContent;
import fr.geoventure.geospace.fork.machine.DamagedMachines.Damageable;
import fr.geoventure.geocore.client.ClientRegistrations;
import fr.geoventure.geocore.render.VanillaRenderers;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.client.Capes;

/**
 * Client side of hbm-space's non-space fork content: the two capes hbm-space's {@code RenderAccessoryUtility} added,
 * for {@code DUODEC_} (Gwen, {@code CapeGwen}) and {@code MellowRPG8} ({@code CapeMellow}). Registered after GEONTM's
 * provider, which names neither player, so 1.7's order (every GEONTM cape first) holds.
 *
 * <p>Not reproduced: hbm-space also dropped GEONTM's "Player*" test cape; that only dresses development clients and GEONTM's
 * port keeps it (it also covers the {@code Dev} client name), so it stays.
 */
public final class ForkClient {

    private ForkClient() {}

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        GUISILEX.waveCoefficient = 0.05F;
        Capes.register(ForkCapes::texture);
        DuoDecAura.init();
        SatelliteTooltips.init();
        // hbm-space RenderChungus / RenderCondenser: a damaged machine draws its wreck (chungus_destroyed with the
        // turbine's own placement, culled; condenser_damaged turned another 180 degrees, unculled)
        RenderChungus.DAMAGED = new DamagedView(
                be -> be instanceof Damageable d && d.isDamaged(),
                "geospace:models/machines/chungus_destroyed.obj", "geospace:textures/models/machines/chungus_destroyed.png", 0F, true);
        CondenserRenderer.DAMAGED = new DamagedView(
                be -> be instanceof Damageable d && d.isDamaged(),
                "geospace:models/machines/condenser_damaged.obj", "geospace:textures/models/machines/condenser_damaged.png", 180F, false);
        // hbm-space's flashbang / nitan overlays
        ForkHud.init();
        // part 3: wings fold while riding, the refueler's tank overlay, the compressor tube's gas line
        ForkBaseClient.init();
        // hbm-space's airliner and B2X bombers
        ForkBomberSkins.init();
        // hbm-space's bobbleheads: GEONTM's commemorative panel, GEONTM's figure
        fr.geoventure.geospace.fork.bobble.BlockSpaceBobble.OPEN_SCREEN = type -> net.minecraft.client.Minecraft.getInstance().gui
                .setScreen(new fr.geoventure.geontm.inventory.gui.GUIScreenBobble(type.name, type.contribution, type.inscription));
        fr.geoventure.geontm.client.render.item.CustomItemRenderers.register("geospace:bobblehead", RenderSpaceBobble.Item::new);
        fr.geoventure.geocore.client.ClientRegistrations.renderers(renderers -> fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers.regGem(
                fr.geoventure.geospace.client.render.machine.MachineRenderers.sink(renderers),
                fr.geoventure.geospace.fork.ForkContent.BOBBLEHEAD_BE.get(), RenderSpaceBobble::new));
        // The blast is invisible, like the shared balefire logic entity, but still needs a renderer binding.
        ClientRegistrations.renderers(renderers -> renderers.entity(
                ForkContent.ANTIMATTER_BLAST.get(), VanillaRenderers.noop()));
        // hbm-space's antimatter bomb: GUINukeAntimatter + RenderAntimatter
        fr.geoventure.geocore.client.ClientRegistrations.screens(screens ->
                screens.register(fr.geoventure.geospace.fork.ForkContent.NUKE_ANTIMATTER_MENU.get(), GUINukeAntimatter::new));
        fr.geoventure.geocore.client.ClientRegistrations.renderers(renderers -> fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers.regGem(
                fr.geoventure.geospace.client.render.machine.MachineRenderers.sink(renderers),
                fr.geoventure.geospace.fork.ForkContent.NUKE_ANTIMATTER_BE.get(), RenderAntimatter::new));
    }
}
