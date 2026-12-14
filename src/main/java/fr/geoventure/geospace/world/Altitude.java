package fr.geoventure.geospace.world;

import net.minecraft.world.level.Level;

/**
 * hbm-space's leaving-the-atmosphere heights assume a world ending at y 320; in a taller one (Lithosphere) they sit as
 * far above its top, clear of its terrain.
 */
public final class Altitude {

    private static final int VANILLA_TOP = 320;

    private Altitude() {}

    /** {@code y} as those heights read it: lowered by how far this level's build top exceeds vanilla's. */
    public static double of(Level level, double y) {
        return y - Math.max(0, level.getMaxBuildHeight() - VANILLA_TOP);
    }
}
