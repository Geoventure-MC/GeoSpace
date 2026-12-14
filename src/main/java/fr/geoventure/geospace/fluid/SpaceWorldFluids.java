package fr.geoventure.geospace.fluid;

import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.registry.LaytheTektoBlocks;
import fr.geoventure.geospace.registry.SpaceFluidBlocks;
import fr.geoventure.geocore.dejson.Models;
import fr.geoventure.geocore.dejson.Slots;
import fr.geoventure.geocore.fluid.FluidBlock;
import fr.geoventure.geocore.fluid.WorldFluids;
import fr.geoventure.geocore.fluid.WorldFluids.Physics;
import fr.geoventure.geocore.fluid.WorldFluids.Spec;
import net.minecraft.world.level.block.state.BlockBehaviour;

/**
 * hbm-space's placeable world fluids ({@code ModBlocks} 2649-2666): the Forge {@code Fluid}s it registered for Eve's
 * mercury seas, Ike's bromine lakes and Tekto's carbon tetrachloride sea, as GeoCore {@link WorldFluids}, the way
 * GEONTM declares its own ({@code fr.geoventure.geontm.blocks.fluid.ModWorldFluids}). All three are a {@code GenericFluid} (only the
 * density, viscosity and temperature setters) carried by a {@code GenericFluidBlock}: a {@code BlockFluidClassic}
 * with Forge's defaults (8 quanta, tick rate viscosity / 200, render pass 1, no light) of {@code Material.water}
 * (water physics).
 *
 * <p>The fluids take 1.7's Forge fluid names in this namespace ({@code geospace:mercury_fluid}, flowing
 * {@code geospace:flowing_mercury_fluid}), which no network fluid ({@code geospace:<FluidType key>},
 * {@code geontm:mercury}) uses. The block ids stay the 1.7 block names. These are world blocks, not duct fluids: the
 * buckets' 1.7 {@code FluidContainerRegistry} link to {@code geontm:mercury}, {@code geospace:bromine} and
 * {@code geospace:ccl} is unchanged ({@code SpaceFluidContainers}).
 */
public final class SpaceWorldFluids {

    private SpaceWorldFluids() {}

    private static final String NS = NtmSpace.MOD_ID;

    /** 1.7 {@code GenericFluid("mercury_fluid").setDensity(1840).setViscosity(1000).setTemperature(273)}. */
    public static final WorldFluids.Handle MERCURY = WorldFluids.declare(NS, Spec.of("mercury_fluid")
                    .name("fluid.geospace.mercury_fluid", "Mercury")
                    .sprites("geospace:blocks/mercury_still", "geospace:blocks/mercury_flowing")
                    .density(1840).viscosity(1000).temperature(273).physics(Physics.WATER),
            () -> SpaceFluidBlocks.MERCURY_BLOCK.get(), () -> SpaceFluidBlocks.BUCKET_MERCURY.get());

    /** 1.7 {@code GenericFluid("bromine_fluid").setDensity(3000).setViscosity(3000).setTemperature(273)}: tick 15. */
    public static final WorldFluids.Handle BROMINE = WorldFluids.declare(NS, Spec.of("bromine_fluid")
                    .name("fluid.geospace.bromine_fluid", "Alkyl Bromide")
                    .sprites("geospace:blocks/bromine_still", "geospace:blocks/bromine_flowing")
                    .density(3000).viscosity(3000).temperature(273).physics(Physics.WATER),
            () -> SpaceFluidBlocks.BROMINE_BLOCK.get(), () -> SpaceFluidBlocks.BUCKET_BROMINE.get());

    /**
     * 1.7 {@code GenericFluid("ccl_fluid").setDensity(1840).setViscosity(1000).setTemperature(273)}; its block's
     * sprites are {@code ccl} (still) and {@code ccl_flowing}.
     */
    public static final WorldFluids.Handle CCL = WorldFluids.declare(NS, Spec.of("ccl_fluid")
                    .name("fluid.geospace.ccl_fluid", "CCL")
                    .sprites("geospace:blocks/ccl", "geospace:blocks/ccl_flowing")
                    .density(1840).viscosity(1000).temperature(273).physics(Physics.WATER),
            () -> LaytheTektoBlocks.CCL_BLOCK.get(), () -> SpaceFluidBlocks.BUCKET_CCL.get());

    /** Loads the declarations; called from {@code SpaceEntry.declare} before the blocks that carry them. */
    public static void init() {
        WorldFluids.enableMilk();
        Fluids.registerAlias(MERCURY::source, () -> Fluids.MERCURY);
        Fluids.registerAlias(BROMINE::source, () -> SpaceFluids.BROMINE);
        Fluids.registerAlias(CCL::source, () -> SpaceFluids.CCL);
    }

    /**
     * GeoCore's world-fluid block properties (1.7 {@code BlockFluidBase}: no collision or shape, hardness 100, no
     * drops), {@code GenericFluidBlock}'s {@code setResistance(500F)} and {@code Material.water}'s replaceability.
     */
    public static BlockBehaviour.Properties properties(BlockBehaviour.Properties p, WorldFluids.Handle fluid) {
        return FluidBlock.properties(p, fluid).strength(100.0F, 500.0F).replaceable();
    }

    /**
     * A world fluid's blockstate: every level shows one model that only names the particle sprite (the fluid renderer
     * draws the fluid itself, as vanilla's water model does); no block item (1.7 had none).
     */
    public static Presets.BlockModel blockstate(String stillSprite) {
        return Presets.shape(Models.parented("minecraft:block/block",
                        Slots.of("particle", "geospace:blocks/" + stillSprite)))
                .noItem();
    }
}
