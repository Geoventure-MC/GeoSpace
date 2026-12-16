package fr.geoventure.geospace.world;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.registry.LeftoverContent;
import fr.geoventure.geocore.registry.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import com.mojang.serialization.MapCodec;
import fr.geoventure.geontm.world.feature.compat.FeatureConfiguration;
import fr.geoventure.geontm.world.feature.compat.LegacyFeature;
import java.util.function.Supplier;

/** Space's one-in-32 strawberry and mint patches; their biome selection is declared by OverworldFloraData. */
public final class OverworldFlora {
    public static final int FLOWER_ODDS = 32;
    /** 26.3 : le registre {@code feature_type} reçoit le codec du type ; la configuration est dans les données. */
    public static final DeferredRegister<MapCodec<? extends Feature>> FEATURES = DeferredRegister.create(() -> Registries.FEATURE_TYPE, NtmSpace.MOD_ID);
    public static final LegacyFeature.Entry<WildFlowerPatch.None> STRAWBERRY = type(FEATURES, "strawberry",
            () -> new WildFlowerPatch(LeftoverContent.PLANT_FLOWER_STRAWBERRY));
    public static final LegacyFeature.Entry<WildFlowerPatch.None> MINT = type(FEATURES, "mint",
            () -> new WildFlowerPatch(LeftoverContent.PLANT_FLOWER_MINT));

    static <C extends FeatureConfiguration> LegacyFeature.Entry<C> type(DeferredRegister<MapCodec<? extends Feature>> register,
                                                                        String id, Supplier<? extends LegacyFeature<C>> factory) {
        LegacyFeature.Entry<C> entry = new LegacyFeature.Entry<>(factory);
        register.register(id, entry::codec);
        return entry;
    }

    private OverworldFlora() {}
    public static void init() {}
}
