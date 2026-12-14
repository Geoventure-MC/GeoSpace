package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.BlockTag;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Loot;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

/**
 * NTM: Space's blocks, registered through GeoCore's registration chain under {@code geospace:} and listed in GEONTM's
 * creative tabs, as hbm-space listed them in 1.7's ({@code MainRegistry.blockTab}).
 *
 * <p>Values are hbm-space's {@code ModBlocks} ones; resistance is written as 1.7 stated it, as GEONTM writes its own.
 */
public final class SpaceBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NtmSpace.MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NtmSpace.MOD_ID);
    private static final Registrar REG = Registrar.of(BLOCKS, ITEMS);

    /** 1.7: {@code BlockGeneric(Material.rock)}, hardness 1.5, resistance 10, stone sound. */
    public static final RegistryObject<Block> MOON_ROCK = REG.simpleBlock("moon_rock",
                    p -> p.strength(1.5F, 10.0F).sound(net.minecraft.world.level.block.SoundType.STONE).requiresCorrectToolForDrops())
            .transform(Presets.cubeAll()).loot(Loot.self()).tag(BlockTag.PICKAXE);
    public static final RegistryObject<BlockItem> MOON_ROCK_ITEM = REG.blockItem(MOON_ROCK).tab(GeoNtmTab.BLOCKS);

    // ore_brine: registry/BodyOreBlocks owns the per-body ore family

    private SpaceBlocks() {}

    public static void init() {}
}
