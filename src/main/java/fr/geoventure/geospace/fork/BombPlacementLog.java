package fr.geoventure.geospace.fork;

import fr.geoventure.geontm.blocks.bomb.BlockChargeBase;
import fr.geoventure.geontm.blocks.bomb.BlockDynamite;
import fr.geoventure.geontm.blocks.bomb.BlockFireworks;
import fr.geoventure.geontm.blocks.bomb.BlockFissureBomb;
import fr.geoventure.geontm.blocks.bomb.BlockSemtex;
import fr.geoventure.geontm.blocks.bomb.BlockTNT;
import fr.geoventure.geontm.blocks.bomb.BlockVolcano;
import fr.geoventure.geontm.blocks.bomb.BombFlameWar;
import fr.geoventure.geontm.blocks.bomb.BombFloat;
import fr.geoventure.geontm.blocks.bomb.BombMulti;
import fr.geoventure.geontm.blocks.bomb.BombThermo;
import fr.geoventure.geontm.blocks.bomb.ExplosiveCharge;
import fr.geoventure.geontm.blocks.bomb.Landmine;
import fr.geoventure.geontm.blocks.bomb.NukeBalefire;
import fr.geoventure.geontm.blocks.bomb.NukeBoy;
import fr.geoventure.geontm.blocks.bomb.NukeFleija;
import fr.geoventure.geontm.blocks.bomb.NukeGadget;
import fr.geoventure.geontm.blocks.bomb.NukeMan;
import fr.geoventure.geontm.blocks.bomb.NukeMike;
import fr.geoventure.geontm.blocks.bomb.NukeN2;
import fr.geoventure.geontm.blocks.bomb.NukePrototype;
import fr.geoventure.geontm.blocks.bomb.NukeSolinium;
import fr.geoventure.geontm.blocks.bomb.NukeTsar;
import fr.geoventure.geontm.config.GeneralConfig;
import fr.geoventure.geocore.world.BlockPlaces;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;

/**
 * hbm-space's {@code [BOMBPL]} admin log: the 24 bomb blocks it gave an {@code onBlockPlacedBy} log line (22 bomb
 * classes, {@code ExplosiveCharge} and its own {@code NukeAntimatter}) write "{@code [BOMBPL]<name> placed at x / y / z! by <player>}" when
 * {@code 1.18_enableExtendedLogging} is on (default off). One GeoCore {@link BlockPlaces} listener instead of 23 edits.
 */
public final class BombPlacementLog {

    private BombPlacementLog() {}

    /** The hbm-space classes with the log line (each also covers its GEONTM subclasses, as 1.7's override did). */
    static final List<Class<? extends Block>> LOGGED = List.of(BlockChargeBase.class, BlockDynamite.class, BlockFireworks.class,
            BlockFissureBomb.class, BlockSemtex.class, BlockTNT.class, BlockVolcano.class, BombFlameWar.class, BombFloat.class,
            BombMulti.class, BombThermo.class, Landmine.class, NukeBalefire.class, NukeBoy.class, NukeFleija.class,
            NukeGadget.class, NukeMan.class, NukeMike.class, NukeN2.class, NukePrototype.class, NukeSolinium.class,
            NukeTsar.class, ExplosiveCharge.class, fr.geoventure.geospace.fork.antimatter.NukeAntimatter.class);

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        BlockPlaces.onPlace((placer, level, pos, state) -> {
            if (GeneralConfig.enableExtendedLogging && logged(state.getBlock())) {
                fr.geoventure.geontm.Constants.LOG.info(message(state.getBlock(), pos, placer));
            }
        });
    }

    public static boolean logged(Block block) {
        for (Class<? extends Block> type : LOGGED) if (type.isInstance(block)) return true;
        return false;
    }

    /** 1.7: {@code "[BOMBPL]" + getLocalizedName() + " placed at " + x + " / " + y + " / " + z + "! " + "by " + name}. */
    public static String message(Block block, BlockPos pos, Entity placer) {
        String name = placer == null ? "null" : placer.getName().getString();
        return "[BOMBPL]" + block.getName().getString() + " placed at " + pos.getX() + " / " + pos.getY() + " / " + pos.getZ()
                + "! " + "by " + name;
    }
}
