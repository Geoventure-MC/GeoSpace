package fr.geoventure.geospace.fork;

import net.minecraft.world.entity.EntityTypes;

import fr.geoventure.geontm.entity.mob.EntityQuackos;
import fr.geoventure.geontm.entity.projectile.EntityChemical;
import fr.geoventure.geontm.items.armor.ArmorDNT;
import fr.geoventure.geontm.items.machine.ItemMold;
import fr.geoventure.geontm.items.machine.ModMoldItems;
import fr.geoventure.geospace.breathing.Breathing;
import fr.geoventure.geospace.config.SpaceConfig;
import fr.geoventure.geospace.inventory.material.SpaceAlloyMaterials;
import fr.geoventure.geospace.registry.SpaceItems;
import net.minecraft.world.item.ItemStack;
import fr.geoventure.geontm.blocks.ModPowerGenBlocks;
import fr.geoventure.geontm.blocks.generic.BlockBobble.BobbleType;
import fr.geoventure.geontm.blocks.machine.MachineCapacitor;
import fr.geoventure.geontm.blocks.machine.ModMachineBlocks;
import fr.geoventure.geontm.blocks.multiblock.BlockMultiblockCore;
import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.entity.item.EntityTntNtm;
import fr.geoventure.geontm.entity.mob.EntityGhost;
import fr.geoventure.geontm.handler.ability.IToolAreaAbility;
import fr.geoventure.geontm.items.block.EnergyNetBlockItem;
import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geontm.tileentity.machine.MachineFluidContainerIO;
import fr.geoventure.geontm.tileentity.machine.TileEntityGeiger;
import fr.geoventure.geontm.tileentity.network.TileEntityCranePartitioner;
import fr.geoventure.geontm.tileentity.network.pneumatic.TileEntityPneumoTube;
import fr.geoventure.geontm.util.ContaminationUtil;
import fr.geoventure.geontm.world.feature.ImpactAftermathFeature;
import fr.geoventure.geontm.world.gen.NTMStructureDeclarations;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.data.GeoCoreComponent;
import fr.geoventure.geocore.dejson.Variants;
import fr.geoventure.geocore.dejson.Models;
import fr.geoventure.geocore.hook.Verdict;
import fr.geoventure.geocore.registry.BlockTag;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Loot;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.world.Compat;
import fr.geoventure.geocore.world.ItemModels;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;

/**
 * The rest of hbm-space's small changes to base-GEONTM classes (fork-content triage item 7, part 3), each through an GEONTM
 * tunable or hook so it holds only while NTM: Space is installed:
 * <ul>
 *   <li>{@code BlockDummyable}: multiblocks placed against walls and ceilings, and a player standing inside a machine
 *       they just placed walks out of it ({@code BlockMultiblockCore.wallPlacement/walkOutAfterPlacing}, V-175);</li>
 *   <li>{@code CranePartitioner}: 96 queue and 8 declog slots (V-176);</li>
 *   <li>{@code PneumoTube}: a compressor takes any non-corrosive, non-antimatter gas a fluid identifier picks (V-177);</li>
 *   <li>{@code MachineCapacitor}: the creative, decorative {@code capacitor_complex};</li>
 *   <li>{@code IToolAreaAbility}: with {@code recursiveStone} off the vein miner also stops at anything in the "stone"
 *       or "cobblestone" ore dictionary entries (the {@code c:stones} / {@code c:cobblestones} item tags, V-180);</li>
 *   <li>{@code EntityTNTPrimedBase}: primed charges tumble (V-181);</li>
 *   <li>{@code EntityGhost}: ghosts watch the nearest player (V-182);</li>
 *   <li>{@code TileEntityGeiger}: clicks below 1 RAD/s only with the dose's probability (V-183);</li>
 *   <li>{@code FluidLoaderFillableItem}: an armor piece in a tank's unload slot fills its modules (V-185);</li>
 *   <li>{@code ContaminationUtil.isRadImmune}: the ocelot (and so the cat, 1.7's tamed ocelot) is no longer immune
 *       (H-76; hbm-space's nuclear creeper and Quackos keep it through {@code IRadiationImmune});</li>
 *   <li>{@code BlockBobble}: hbm-space's credit and scrap edits to GEONTM's PEEP, MICROWAVE and MELLOW (E-096).</li>
 * </ul>
 * The client half (wings, refueler overlay, tube tooltip) is {@code client/ForkBaseClient}.
 */
public final class ForkBaseChanges {

    private static final String NS = NtmSpace.MOD_ID;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NS);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NS);
    public static final DeferredRegister.BlockEntityTypes BLOCK_ENTITIES = DeferredRegister.createBlockEntityTypes(NS);
    private static final Registrar REG = Registrar.of(BLOCKS, ITEMS, BLOCK_ENTITIES);

    /** Kept registered so stacks that carry it still load. */
    public static final GeoCoreComponent<CapacitorCharge> CAPACITOR_STATE =
            GeoCoreComponent.of(NS, "capacitor_state", CapacitorCharge.CODEC);

    /** hbm-space {@code capacitor_complex}: a decorative {@code MachineCapacitor}, creative only. */
    public static final RegistryObject<MachineCapacitor> CAPACITOR_COMPLEX = REG.block("capacitor_complex",
                    MachineCapacitor::new,
                    p -> p.strength(5.0F, 10.0F).sound(SoundType.METAL).requiresCorrectToolForDrops().noOcclusion())
            .transform(Presets.statesOnly(Variants.facingUp()))
            .icon(d -> d.models(Models.blockItem(NS + ":block/capacitor_complex")))
            .loot(Loot.self()).tag(BlockTag.PICKAXE);
    public static final RegistryObject<BlockItem> CAPACITOR_COMPLEX_ITEM = REG.<BlockItem>item("capacitor_complex",
                    (Item.Properties p) -> new EnergyNetBlockItem(CAPACITOR_COMPLEX.get(), Compat.blockDescription(p),
                            stack -> List.of()))
            .tab(GeoNtmTab.MACHINES);

    private ForkBaseChanges() {}

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        EntityChemical.seedSlurrySingleBlock = true;
        ArmorDNT.SILENT_ATTACK.register(source ->
                source.is(Breathing.OXYPRIME));
        BlockMultiblockCore.wallPlacement = true;
        BlockMultiblockCore.walkOutAfterPlacing = true;
        NTMStructureDeclarations.meteorDungeonWeight = 0;
        ImpactAftermathFeature.recoveryChanceOverride = 4;
        TileEntityCranePartitioner.inputCount = 96;
        TileEntityCranePartitioner.outputCount = 8;
        TileEntityPneumoTube.anyGas = true;
        // the damaged machines' wrecks on GEONTM's items (MachineItemDeclarations)
        ItemModels.alias(ModPowerGenBlocks.MACHINE_CHUNGUS, NS, "machine_chungus");
        ItemModels.alias(ModMachineBlocks.machine_condenser_powered, NS, "machine_condenser_powered");
        EntityTntNtm.spin = true;
        EntityGhost.watchPlayers = true;
        EntityQuackos.serverSafety = () -> SpaceConfig.serverSafety;
        TileEntityGeiger.probabilisticClicks = true;
        // hbm-space ItemDosimeter: below 1 RAD/s a click only as likely as the dose (V-186)
        fr.geoventure.geontm.items.tool.ItemDosimeter.probabilisticClicks = true;
        // hbm-space ItemGeigerCounter: the same gate on the handheld counter (V-188)
        fr.geoventure.geontm.items.tool.ItemGeigerCounter.probabilisticClicks = true;
        // hbm-space BlockGasBase.randomDisplayTick: the ash glasses show a gas cloud when rand.nextInt(9) == 1 (V-187)
        fr.geoventure.geontm.blocks.generic.BlockGasBase.ashGlassesParticleChance = 9;
        MachineFluidContainerIO.fillArmorMods = true;
        TagKey<Item> stones = TagKey.create(Registries.ITEM, Ids.of("c", "stones"));
        TagKey<Item> cobblestones = TagKey.create(Registries.ITEM, Ids.of("c", "cobblestones"));
        // hbm-space: OreDictionary.getOres(KEY_STONE / KEY_COBBLESTONE) holds the block's item. Widened, not replaced, so
        // another addon's widening (before or after this one) stays (the probe's coexistence test)
        IToolAreaAbility.RECURSION_STONE.updateAndGet(previous -> previous.or(state -> state.is(Blocks.STONE)
                || state.is(Blocks.COBBLESTONE)
                || new net.minecraft.world.item.ItemStack(state.getBlock()).is(stones)
                || new net.minecraft.world.item.ItemStack(state.getBlock()).is(cobblestones)));
        // hbm-space ContaminationUtil.isRadImmune: the class list is gone; of its entries only the ocelot lost immunity
        ContaminationUtil.RAD_IMMUNE.register(entity -> entity.getType() == EntityTypes.OCELOT || entity.getType() == EntityTypes.CAT
                ? Verdict.DENY : Verdict.PASS);
        bobbleCredits();
    }

    /** Extends the registered native blade mold, retaining its titanium and tungsten casts. */
    public static void registered() {
        var blade = (ItemMold.MoldMulti) ModMoldItems.mold_blade.get().mold;
        blade.add(SpaceAlloyMaterials.STAINLESS,
                () -> new ItemStack(SpaceItems.BLADE_SYNGAS.get()));
    }

    /** hbm-space {@code BlockBobble.BobbleType}: the credits and plastic scraps it changed on GEONTM's own figures. */
    static void bobbleCredits() {
        BobbleType.PEEP.contribution = "Coilgun, Leadburster, Congo Lake models, and the 737";
        BobbleType.PEEP.scrap = "CPU_CLOCK";
        BobbleType.MICROWAVE.scrap = "BRIDGE_BIOS";
        BobbleType.MELLOW.contribution = "Celestial mechanics, rocketry,$atmospheric chemistry, orbital stations,$Dyson swarms";
    }
}
