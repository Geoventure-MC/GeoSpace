package fr.geoventure.geospace.world;

import fr.geoventure.geocore.world.RegistryLookups;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.registry.DeferredRegister;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import com.mojang.serialization.MapCodec;
import fr.geoventure.geontm.world.feature.compat.LegacyFeature;
import net.minecraft.world.level.levelgen.feature.Feature;

/** Saplings place the same configured tree that /place feature and world-generation data select. */
public final class TektoTrees {
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(() -> Registries.FEATURE_TYPE, "geospace");
    public static final LegacyFeature.Entry<RubberPlantFeature.Config> RUBBER_PLANT = OverworldFlora.type(FEATURES, "rubber_plant", RubberPlantFeature::new);
    public static final LegacyFeature.Entry<TektoTreeFeature.Shape> TTREE = OverworldFlora.type(FEATURES, "ttree", TektoTreeFeature::new);
    public static final ResourceKey<Feature> VINYL_TREE = key("sapling_vinyl");
    public static final ResourceKey<Feature> PVC_TREE = key("sapling_pvc");

    private TektoTrees() {}

    private static ResourceKey<Feature> key(String name) {
        return ResourceKey.create(Registries.FEATURE, Ids.of("geospace", name));
    }

    /** The regular TreeGrower selection draw precedes the configured feature's own draws. */
    public static boolean sapling(ServerLevel level, BlockPos pos, boolean pvc, RandomSource random) {
        random.nextFloat();
        var key = pvc ? PVC_TREE : VINYL_TREE;
        var tree = RegistryLookups.holder(
                level.registryAccess(), Registries.FEATURE, key).value();
        return tree.place(level, level.getChunkSource().getGenerator(), random, pos);
    }

    public static void init() {}
}
