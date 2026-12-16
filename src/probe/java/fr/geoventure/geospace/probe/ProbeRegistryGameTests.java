package fr.geoventure.geospace.probe;

import static fr.geoventure.geospace.probe.ProbeHookGameTests.expect;
import static fr.geoventure.geospace.probe.ProbeHookGameTests.finish;

import fr.geoventure.geontm.api.registry.NamedRegistry;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.items.machine.ItemFELCrystal;
import fr.geoventure.geocore.gametest.GameTests;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/**
 * Two addons in one registry, one data map, one fluid, one recipe table, one dimension list (scratchpad
 * m2/probe-hook-families.md): both contributions are there, in the documented order, and a second claim on what one
 * already owns is refused or loses by the documented rule.
 */
public final class ProbeRegistryGameTests {

    private ProbeRegistryGameTests() {}

    public static void init() {}

    public static final GameTests.Function NAMED = ProbeGameTests.TESTS.function("registries_both_addons", 20,
            () -> ProbeRegistryGameTests::named);
    public static final GameTests.Function FLUIDS = ProbeGameTests.TESTS.function("fluids_traits_patches_both", 20,
            () -> ProbeRegistryGameTests::fluids);
    public static final GameTests.Function DATA = ProbeGameTests.TESTS.function("data_maps_recipes_fuels_both", 20,
            () -> ProbeRegistryGameTests::data);
    public static final GameTests.Function WORLD = ProbeGameTests.TESTS.function("world_types_dimensions_both", 20,
            () -> ProbeRegistryGameTests::world);
    public static final GameTests.Function SUBSTITUTIONS = ProbeGameTests.TESTS.function("substitutions_switches_both", 20,
            () -> ProbeRegistryGameTests::substitutions);

    // ---------------------------------------------------------------------------------------------- registries

    /** Both names present, NTM: Space's registered first, and a second registration of NTM: Space's name refused. */
    private static <T> void named(List<String> errors, String kind, NamedRegistry<T> registry, String space, String probe) {
        T own = registry.get(space);
        List<T> values = registry.values();
        if (own == null || registry.get(probe) == null) {
            errors.add(kind + ": " + space + "=" + own + ", " + probe + "=" + registry.get(probe));
            return;
        }
        if (values.indexOf(own) >= values.indexOf(registry.get(probe))) errors.add(kind + ": the probe's entry precedes NTM: Space's");
        try {
            registry.register(own);
            errors.add(kind + ": " + space + " registered twice without an error");
        } catch (IllegalStateException expected) {
            // the documented rule: a duplicate name is a start-up error
        }
    }

    private static void refused(List<String> errors, String what, Runnable registration) {
        try {
            registration.run();
            errors.add(what + " was accepted twice");
        } catch (IllegalStateException | IllegalArgumentException expected) {
            // refused, as documented
        }
    }

    private static void named(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        named(errors, "satellite type", fr.geoventure.geontm.saveddata.satellites.SatelliteType.REGISTRY, "geospace:dyson_relay", ProbeRecords.NAME);
        named(errors, "bomber payload", fr.geoventure.geontm.entity.logic.BomberPayload.REGISTRY, "geospace:airliner", ProbeRecords.NAME);
        named(errors, "bomblet kind", fr.geoventure.geontm.entity.projectile.EntityBombletZeta.KINDS, "geospace:jet", ProbeRecords.NAME);
        named(errors, "warhead type", fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.WarheadType.REGISTRY, "geospace:apollo", ProbeRecords.NAME);
        named(errors, "missile fuel", fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.FuelType.REGISTRY, "geospace:hydrazine", ProbeRecords.NAME);
        named(errors, "FEL wavelength", ItemFELCrystal.EnumWavelengths.REGISTRY, "XRAY", "geoprobe:far_uv");

        // the two spectra interleave by strength (NTM: Space moved GAMMA and DRX up for its X-ray; the probe's sits below)
        var w = fr.geoventure.geontm.items.machine.ItemFELCrystal.EnumWavelengths.class;
        double uv = fr.geoventure.geontm.items.machine.ItemFELCrystal.EnumWavelengths.UV.strength();
        double probe = ProbeRecords.WAVELENGTH.strength();
        double xray = ItemFELCrystal.EnumWavelengths.byName("XRAY").strength();
        double gamma = fr.geoventure.geontm.items.machine.ItemFELCrystal.EnumWavelengths.GAMMA.strength();
        expect(errors, uv < probe && probe < xray && xray < gamma && gamma == 5D, w.getSimpleName() + " strengths " + uv + " < "
                + probe + " < " + xray + " < " + gamma);

        // name-keyed tables of their own kind
        expect(errors, fr.geoventure.geontm.items.machine.ItemCassette.TrackType.byName("geospace:DISEMBODIED") != null
                && fr.geoventure.geontm.items.machine.ItemCassette.TrackType.byName("geoprobe:PROBE") == ProbeRecords.TRACK, "siren tracks");
        refused(errors, "siren track geospace:DISEMBODIED", () -> fr.geoventure.geontm.items.machine.ItemCassette.TrackType.register(
                "geospace:DISEMBODIED", "x", null, fr.geoventure.geontm.items.machine.ItemCassette.SoundType.LOOP, 0, 1));
        expect(errors, fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumBurnFunc.values().stream().anyMatch(f -> f.name().equals("SLOW_LINEAR"))
                && fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumBurnFunc.values().contains(ProbeRecords.BURN), "RBMK burn functions");
        refused(errors, "RBMK burn function SLOW_LINEAR", () -> fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumBurnFunc.register(
                "SLOW_LINEAR", "x", null, (a, b, c, d) -> 0));
        expect(errors, fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumDepleteFunc.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
                new com.google.gson.JsonPrimitive("CF_SLOPE")).result().isPresent()
                && fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumDepleteFunc.CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE,
                new com.google.gson.JsonPrimitive("geoprobe:FLAT")).result().orElse(null) == ProbeRecords.DEPLETE, "RBMK depletion functions");
        refused(errors, "RBMK depletion function CF_SLOPE", () -> fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumDepleteFunc.register("CF_SLOPE", e -> e));
        expect(errors, fr.geoventure.geontm.inventory.material.Mats.matByName.containsKey("rich_magma")
                && fr.geoventure.geontm.inventory.material.Mats.matByName.get("probium") == ProbeRecords.MATERIAL, "materials");
        refused(errors, "material rich_magma", () -> fr.geoventure.geontm.inventory.material.Mats.register(ProbeRecords.MATERIAL_ID + 1, "rich_magma"));
        refused(errors, "material id " + ProbeRecords.MATERIAL_ID, () -> fr.geoventure.geontm.inventory.material.Mats.register(ProbeRecords.MATERIAL_ID, "probium2"));
        expect(errors, fr.geoventure.geontm.hazard.HazardRegistry.getType(fr.geoventure.geocore.Ids.of("geospace", "neutron")) != null
                && fr.geoventure.geontm.hazard.HazardRegistry.getType(fr.geoventure.geocore.Ids.of("geoprobe", "probe")) == ProbeRecords.HAZARD, "hazard types");
        refused(errors, "hazard type geospace:neutron", () -> fr.geoventure.geontm.hazard.HazardRegistry.registerType(
                fr.geoventure.geocore.Ids.of("geospace", "neutron"), new ProbeRecords.ProbeHazard()));
        expect(errors, fr.geoventure.geospace.tileentity.dyson.TileEntityDysonLauncher.SPINLAUNCH == fr.geoventure.geontm.particle.helper.GeoNtmEffectNT.byName("geospace:spinlaunch")
                && fr.geoventure.geontm.particle.helper.GeoNtmEffectNT.byName(ProbeRecords.NAME) == ProbeRecords.PARTICLE, "GEONTM particle effects");
        refused(errors, "particle effect geospace:spinlaunch", () -> fr.geoventure.geontm.particle.helper.GeoNtmEffectNT.register("geospace:spinlaunch"));

        // computer components: one per block entity class, both served
        var all = fr.geoventure.geontm.api.computer.ComputerComponents.all();
        expect(errors, all.stream().anyMatch(c -> c.type() == fr.geoventure.geospace.tileentity.machine.TileEntityMachineStardar.class)
                && all.contains(ProbeRecords.COMPONENT), "computer components: " + all.size());
        refused(errors, "computer component for the StarDar", () -> fr.geoventure.geontm.api.computer.ComputerComponents.register(
                fr.geoventure.geospace.tileentity.machine.TileEntityMachineStardar.class, "probe", java.util.Map.of()));

        // vanilla registries through GeoCore: both mods' entity types and mob effects
        expect(errors, BuiltInRegistries.MOB_EFFECT.getOptional(fr.geoventure.geocore.Ids.of("geospace", "nitan")).isPresent()
                && BuiltInRegistries.MOB_EFFECT.getOptional(fr.geoventure.geocore.Ids.of("geoprobe", "probe")).isPresent(), "mob effects");
        expect(errors, BuiltInRegistries.ENTITY_TYPE.getOptional(fr.geoventure.geocore.Ids.of("geospace", "entity_moon_cow")).isPresent()
                && BuiltInRegistries.ENTITY_TYPE.getOptional(fr.geoventure.geocore.Ids.of("geoprobe", "probe_cow")).isPresent(), "entity types");
        finish(helper, errors, "registries");
    }

    // ---------------------------------------------------------------------------------------------- fluids

    private static void fluids(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        FluidType space = fr.geoventure.geospace.fluid.SpaceFluids.EARTHAIR;
        FluidType probe = ProbeRecords.PROBE_FUEL;
        expect(errors, Fluids.byRegistryName(space.getRegistryName()) == space && Fluids.byRegistryName("geoprobe:probe_fuel") == probe
                && Fluids.networkId(space) != Fluids.networkId(probe) && !probe.isForeign(), "Fluids.register: both addons' fluids");
        // the probe's property file names a trait and a flag the probe registered
        ProbeRecords.ProbeTrait marker = probe.getTrait(ProbeRecords.ProbeTrait.class);
        expect(errors, probe.getTemperature() == 77 && marker != null && marker.level == 3 && probe.hasTrait(ProbeRecords.ProbeFlag.class),
                "probe_fuel properties: " + fr.geoventure.geontm.inventory.fluid.FluidProperties.write(probe));
        refused(errors, "fluid trait geospace:rocket", () -> fr.geoventure.geontm.inventory.fluid.FluidProperties.registerTrait("geospace:rocket",
                Object.class, json -> new Object(), trait -> new com.google.gson.JsonObject()));
        refused(errors, "fluid flag geospace:uk", () -> fr.geoventure.geontm.inventory.fluid.FluidProperties.registerFlag("geospace:uk", new Object()));

        // both patches of GEONTM's kerosene, in patch-namespace order: geoprobe's, then ntmspace's (whose rocket trait wins)
        checkKerosene(errors, "after the datapack load");
        // the same state from the jars' bundled patches before any world, whichever addon declared first
        var loaded = fr.geoventure.geontm.inventory.fluid.FluidProperties.patchFiles();
        try {
            fr.geoventure.geontm.inventory.fluid.FluidProperties.applyBundledPatches(ProbeRecords.class, ProbeEntry.MOD_ID);
            checkKerosene(errors, "from the bundled patches");
        } finally {
            fr.geoventure.geontm.inventory.fluid.FluidProperties.applyPatches(loaded);
        }
        checkKerosene(errors, "after the datapack patches were put back");
        finish(helper, errors, "fluids");
    }

    private static void checkKerosene(List<String> errors, String when) {
        FluidType kerosene = Fluids.KEROSENE;
        var rocket = kerosene.getTrait(fr.geoventure.geospace.fluid.trait.FT_Rocket.class);
        var marker = kerosene.getTrait(ProbeRecords.ProbeTrait.class);
        expect(errors, rocket != null && rocket.getISP() == 308 && marker != null && marker.level == 5
                && kerosene.hasTrait(ProbeRecords.ProbeFlag.class), "kerosene " + when + ": "
                + fr.geoventure.geontm.inventory.fluid.FluidProperties.write(kerosene));
    }

    // ---------------------------------------------------------------------------------------------- data

    private static void data(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        var level = helper.getLevel();
        // value map patches: applied after GEONTM's file, by patch namespace (geoprobe, then ntmspace)
        var fuel = fr.geoventure.geontm.api.data.DiFurnaceDataMaps.DIFURNACE_FUEL;
        Integer coke = fuel.get(item("geospace", "powder_coke_coal"));
        Integer feather = fuel.get(Items.FEATHER);
        Integer briquette = fuel.get(item("geontm", "briquette_wood"));
        Integer coal = fuel.get(Items.COAL);
        expect(errors, Integer.valueOf(400).equals(coke) && Integer.valueOf(50).equals(feather) && briquette == null
                && Integer.valueOf(200).equals(coal), "geontm:difurnace_fuel: NTM: Space's coke " + coke + " (400), probe's feather "
                + feather + " (50), removed briquette " + briquette + ", GEONTM's coal " + coal);

        // recipe removals of both addons, and the recipes each left alone
        expect(errors, !fr.geoventure.geocore.world.Recipes.hasRecipe(level, "geontm", "chemical_plant/biogas"), "NTM: Space's removal of geontm:chemical_plant/biogas");
        expect(errors, !fr.geoventure.geocore.world.Recipes.hasRecipe(level, "geontm", "chemical_plant/cobble"), "the probe's removal of geontm:chemical_plant/cobble");
        expect(errors, !fr.geoventure.geocore.world.Recipes.hasRecipe(level, "geospace", "crafting/billet_bk247_from_nuggets_shapeless"),
                "the probe's removal of an NTM: Space recipe");
        expect(errors, fr.geoventure.geocore.world.Recipes.hasRecipe(level, "geospace", "crafting/billet_bk247_from_nuggets"),
                "an NTM: Space recipe the probe did not remove is gone");
        // one GEONTM table with both addons' rows
        var plant = fr.geoventure.geontm.inventory.recipes.ChemicalPlantRecipes.INSTANCE;
        plant.registerRecipes();
        expect(errors, plant.getRecipe("chem.ammonia") != null && plant.getRecipe("chem.probe_gas") != null, "chemical plant rows of both addons");
        // NTM: Space's own table with the probe's row
        var alkylation = fr.geoventure.geospace.recipe.AlkylationRecipes.INSTANCE;
        FluidType gas = Fluids.fromVanilla(BuiltInRegistries.FLUID.getOptional(fr.geoventure.geocore.Ids.of("geoprobe", "probe_gas")).orElseThrow());
        var probeRow = alkylation.getOutput(gas);
        expect(errors, alkylation.getOutput(Fluids.AROMATICS) != null && probeRow != null && probeRow.out2().type == ProbeRecords.PROBE_FUEL,
                "geospace:alkylation: NTM: Space's aromatics row and the probe's row " + probeRow);

        // furnace fuels: the probe's feather beside NTM: Space's flora
        String floraId = fr.geoventure.geospace.registry.FloraBlocks.BURN_TIMES.keySet().iterator().next();
        int flora = fr.geoventure.geocore.world.Compat.burnDuration(level, new ItemStack(item(floraId)));
        int probeFuel = fr.geoventure.geocore.world.Compat.burnDuration(level, new ItemStack(Items.FEATHER));
        expect(errors, flora == fr.geoventure.geospace.registry.FloraBlocks.BURN_TIMES.get(floraId) && probeFuel == ProbeWorld.FEATHER_BURN,
                "furnace fuels: " + floraId + " " + flora + ", feather " + probeFuel);
        finish(helper, errors, "data");
    }

    private static net.minecraft.world.item.Item item(String namespace, String path) {
        return BuiltInRegistries.ITEM.getOptional(fr.geoventure.geocore.Ids.of(namespace, path)).orElseThrow();
    }

    private static net.minecraft.world.item.Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(fr.geoventure.geocore.Ids.parse(id)).orElseThrow();
    }

    // ---------------------------------------------------------------------------------------------- world

    private static void world(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        var server = helper.getLevel().getServer();
        var mun = fr.geoventure.geospace.world.SpaceDimensions.MUN;
        var probe = ProbeWorld.LEVEL;
        expect(errors, fr.geoventure.geocore.world.Dimensions.isDeclared(mun) && fr.geoventure.geocore.world.Dimensions.isDeclared(probe),
                "Dimensions.dimension: both declared");
        // the GameTest world has the vanilla levels only; the harness scenario ProbeCoexistence visits both addons' levels
        expect(errors, fr.geoventure.geocore.world.TimeOfDay.hasOwnClock(mun) && fr.geoventure.geocore.world.TimeOfDay.hasOwnClock(probe)
                && !fr.geoventure.geocore.world.TimeOfDay.hasOwnClock(net.minecraft.world.level.Level.OVERWORLD), "TimeOfDay.ownClock");
        // world types: an overworld built from either addon's parameter list is stable, vanilla's preset is not a world type
        expect(errors, stable(server, "geospace:martian") && stable(server, "geoprobe:probe") && !stable(server, "minecraft:overworld"),
                "WorldTypes: martian " + stable(server, "geospace:martian") + ", probe " + stable(server, "geoprobe:probe"));
        finish(helper, errors, "world");
    }

    private static boolean stable(net.minecraft.server.MinecraftServer server, String preset) {
        com.google.gson.JsonObject stem = com.google.gson.JsonParser.parseString("""
                {"type": "minecraft:overworld", "generator": {"type": "minecraft:noise", "settings": "minecraft:overworld",
                 "biome_source": {"type": "minecraft:multi_noise", "preset": "%s"}}}""".formatted(preset)).getAsJsonObject();
        var ops = net.minecraft.resources.RegistryOps.create(com.mojang.serialization.JsonOps.INSTANCE, server.registryAccess());
        var parsed = net.minecraft.world.level.dimension.LevelStem.CODEC.parse(ops, stem).result();
        return parsed.isPresent() && fr.geoventure.geocore.world.WorldTypes.isStableOverworld(
                net.minecraft.world.level.dimension.LevelStem.OVERWORLD, parsed.get());
    }

    // ---------------------------------------------------------------------------------------------- substitutions

    private static void substitutions(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        // each addon substitutes its own GEONTM ids, built from GEONTM's registration properties
        expect(errors, item(ProbeEntry.SUBSTITUTED_ITEM) instanceof ProbeEntry.ProbeSubstitutedItem, ProbeEntry.SUBSTITUTED_ITEM + " "
                + item(ProbeEntry.SUBSTITUTED_ITEM).getClass().getName());
        expect(errors, item("geontm:oil_detector") instanceof fr.geoventure.geospace.fork.SpaceOilDetector, "geontm:oil_detector "
                + item("geontm:oil_detector").getClass().getName());
        var fan = BuiltInRegistries.BLOCK.getOptional(fr.geoventure.geocore.Ids.parse("geontm:fan")).orElseThrow();
        expect(errors, fan instanceof fr.geoventure.geospace.block.SpaceMachineFan, "geontm:fan " + fan.getClass().getName());

        // GEONTM's switches: the vein miner's stop predicate widened by both addons (GEONTM stone, NTM: Space cobblestone,
        // the probe calcite), NTM: Space's plain switches as it set them
        var stop = fr.geoventure.geontm.handler.ability.IToolAreaAbility.RECURSION_STONE.get();
        expect(errors, stop.test(Blocks.STONE.defaultBlockState()) && stop.test(Blocks.COBBLESTONE.defaultBlockState())
                && stop.test(Blocks.CALCITE.defaultBlockState()) && !stop.test(Blocks.DIRT.defaultBlockState()),
                "IToolAreaAbility.RECURSION_STONE is not the union of both widenings");
        expect(errors, fr.geoventure.geontm.tileentity.network.TileEntityCranePartitioner.inputCount == 96
                && fr.geoventure.geontm.blocks.multiblock.BlockMultiblockCore.wallPlacement, "NTM: Space's switches");
        finish(helper, errors, "substitutions");
    }
}
