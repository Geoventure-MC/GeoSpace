package fr.geoventure.geospace.fluid;

import fr.geoventure.geontm.blocks.fluid.ModWorldFluids;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.dejson.Tags;
import fr.geoventure.geocore.fluid.WorldFluids;

/** Conventional token-fluid memberships and the water physics of Space's substituted Schrabidic acid. */
public final class SpaceFluidTags {
    static {
        WorldFluids.physicsTags(ModWorldFluids.SCHRABIDIC, WorldFluids.Physics.WATER);
        Tags.member("fluid", "c", "milk", NtmSpace.MOD_ID + ":milk");
        Tags.member("fluid", "c", "honey", NtmSpace.MOD_ID + ":honey");
    }

    private SpaceFluidTags() {}
}
