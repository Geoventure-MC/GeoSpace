package fr.geoventure.geospace.gametest;

import fr.geoventure.geontm.inventory.FluidContainerStack;
import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.RecipesCommon.MaterialStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.AssemblyMachineRecipes;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec;
import fr.geoventure.geontm.inventory.recipes.loader.RecipeIngredients;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geocore.world.RecipeTables;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;

/**
 * hbm-space's changes to GEONTM's assembly machine table ({@code AssemblyMachineRecipes}), checked against values written
 * down from hbm-space's source: every enabled added or changed row as loaded from its file (name, output and count, duration,
 * power, item inputs, fluid inputs, expensive-mode inputs, 528 pool, condition), the row the table's own lookup
 * ({@link AssemblyMachineRecipes#getRecipe}) returns for each name under the current 528 mode, the changed rows at GEONTM's
 * display position, and the absence of the rows hbm-space dropped (the old custom-missile thruster and fuselage rows,
 * the lunar miner). The rows come from {@code src/recipes} ({@code AssemblyMachineTable}).
 */
public final class RecipeChangeAssemblyGameTests {

    private static final GameTests.Suite TESTS = SpaceGameTests.TESTS;

    public static final GameTests.Function ROWS = TESTS.function("recipe_change_assembly_machine", 40,
            () -> RecipeChangeAssemblyGameTests::rows);

    /**
     * file|name|output|count|duration|power|inputs|fluids|expensive inputs|528 pool|requires; "-" is none. An input is
     * an item id, {@code #tag}, {@code mat:<material>/<shape>}, {@code fc:<fluid>/<mB>} (1.7 fluid dictionary) or
     * {@code fi:<item>/<fluid>} (1.7 full container by fluid meta), then {@code x<count>}. Values from hbm-space's
     * AssemblyMachineRecipes (setup(duration, power), inputItems, inputFluids, inputItemsEx, setPools528; ass.exastro's
     * fluid is xenon in 528 mode and argon otherwise, so it is two files).
     */
    private static final String[] EXPECTED = {
            "alkylation|ass.alkylation|geospace:machine_alkylation|1|400|100|#c:plates/stainlessx12,mat:steel/shellx6,geontm:circuit_capacitorx8,geontm:catalyst_clayx12,geontm:coil_tungstenx8|-|#c:plates_welded/stainlessx4,geontm:item_expensive_steel_platingx4,geontm:circuit_capacitorx8,geontm:catalyst_clayx12,geontm:coil_tungstenx8|528.stainless|-",
            "astroturf|ass.astroturf|geospace:astroturf|16|100|100|minecraft:dirtx16,#c:ingots/any_plasticx1|-|-|-|-",
            "cryodistil|ass.cryodistil|geospace:machine_cryo_distill|1|600|100|mat:steel/castplatex2,#c:plates/stainlessx12,#c:ingots/any_plasticx4,#c:ingots/niobiumx4|-|geontm:item_expensive_heavy_framex2,#c:plates_welded/stainlessx4,#c:ingots/niobiumx4|528.stainless|-",
            "electrolyzer|ass.electrolyzer|geontm:machine_electrolyser|1|200|100|mat:steel/castplatex8,#c:plates/copperx16,#c:ingots/rubberx8,geontm:ingot_firebrickx16,geontm:arc_electrodex1,geontm:circuit_basicx4|-|geontm:item_expensive_heavy_framex4,#c:ingots/rubberx8,geontm:ingot_firebrickx16,geontm:coil_copperx16,geontm:circuit_analogx24|-|-",
            "entanglementkit|ass.entanglementkit|geontm:entanglement_kit|1|200|100|mat:dura_steel/castplatex4,#c:plates/copperx24,mat:gold/densewirex16|geospace:krypton/8000|-|-|-",
            "exastro|ass.exastro|geospace:item_expensive_astro|1|2000|100000|geospace:item_expensive_avionicsx2,geontm:circuit_controller_advancedx1,geospace:circuit_molychipx32,geospace:circuit_gaschipx16|geospace:argon/1000|-|-|!enable_528",
            "exastro_528|ass.exastro|geospace:item_expensive_astro|1|2000|100000|geospace:item_expensive_avionicsx2,geontm:circuit_controller_advancedx1,geospace:circuit_molychipx32,geospace:circuit_gaschipx16|geontm:xenon/1000|-|-|enable_528",
            "exavionics|ass.exavionics|geospace:item_expensive_avionics|1|1600|25000|geontm:item_expensive_circuitx2,geospace:circuit_capacitor_lanthaniumx16,geospace:circuit_avionicsx4,geontm:part_generic_glass_polarizedx32|geontm:perfluoromethyl/2000|-|-|-",
            "exstainlessbeam|ass.exstainlessbeam|geospace:item_expensive_stainless_beam|1|600|20000|#c:plates_welded/stainlessx8,mat:aluminium/castplatex8,mat:titanium/castplatex4,mat:steel/boltx32|geospace:krypton/1000|-|-|-",
            "exstainlessbeamalt|ass.exstainlessbeamalt|geospace:item_expensive_stainless_beam|1|600|20000|#c:plates_welded/stainlessx8,mat:aluminium/castplatex8,mat:titanium/castplatex4,mat:steel/boltx32|geospace:argon/1000|-|-|-",
            "gaschip|ass.gasChip|geospace:circuit_gaschip|1|50|250|geontm:plate_polymerx1,geospace:circuit_gaasx1,mat:gold/wirex1|-|-|-|-",
            "gasdock|ass.gasdock|geospace:gas_dock|1|200|100|mat:steel/weldedplatex5,#c:ingots/any_rubberx4,geontm:thruster_smallx1,geospace:circuit_avionicsx1|-|geontm:item_expensive_steel_platingx2,#c:ingots/any_rubberx4,geontm:thruster_smallx1,geospace:item_expensive_avionicsx1|-|-",
            "hfchip|ass.hfChip|geospace:circuit_hfchip|1|100|2000|geospace:nugget_hafniumx1,geospace:circuit_gaasx1,mat:gold/wirex2|-|-|-|-",
            "htr3|ass.htr3|geospace:machine_htr3|1|400|100|#c:plates_welded/any_resistant_alloyx4,mat:dura_steel/boltx16,mat:tungsten/weldedplatex8,geontm:motor_bismuthx1,#c:ingots/any_hardplasticx8,geospace:circuit_aerox2,mat:dura_steel/pipex8|-|geontm:item_expensive_lead_platingx8,mat:tungsten/weldedplatex8,geontm:motor_bismuthx4,#c:ingots/any_hardplasticx8,geontm:item_expensive_circuitx4|-|-",
            "htrf4neo|ass.htrf4neo|geospace:machine_htrf4neo|1|1200|100|#c:plates_welded/any_resistant_alloyx16,mat:copper/weldedplatex64,mat:schrabidate/densewirex64,#c:plates_welded/stainlessx16,geontm:circuit_bismoidx2,geospace:circuit_gaschipx4|-|geontm:item_expensive_ferro_platingx16,geontm:item_expensive_plasticx16,geospace:item_expensive_stainless_beamx16,geospace:circuit_gaschipx64|528.gaschip|-",
            "hydrobay|ass.hydrobay|geospace:hydrobay|1|200|100|#c:plates/stainlessx16,fc:minecraft:water/16000x1,mat:steel/pipex6,#c:glass_blocks/colorlessx8,minecraft:dirtx8,#c:ingots/any_plasticx2|-|geospace:item_expensive_stainless_beamx2,fc:minecraft:water/16000x1,mat:steel/pipex6,#c:glass_blocks/colorlessx8,minecraft:dirtx8,#c:ingots/any_plasticx4|528.stainless|-",
            "lpw2|ass.lpw2|geontm:machine_lpw2|1|600|100|mat:steel/weldedplatex16,mat:steel/boltx32,mat:titanium/shellx8,geontm:motor_deshx2,geontm:coil_goldx8,#c:ingots/any_hardplasticx8,geontm:circuit_advancedx2,mat:copper/pipex4|-|geontm:item_expensive_heavy_framex8,mat:titanium/shellx8,geontm:motor_deshx4,#c:ingots/any_hardplasticx8,geontm:item_expensive_circuitx4|-|-",
            "magma|ass.magma|geospace:machine_magma|1|400|100|geontm:steel_scaffoldx8,mat:tungsten/weldedplatex2,#c:plates/steelx32,geontm:drill_titaniumx1,geontm:motor_bismuthx1,geospace:circuit_gaschipx8|-|geospace:item_expensive_stainless_beamx6,mat:tungsten/weldedplatex4,geontm:drill_titaniumx1,geontm:motor_bismuthx4,geospace:circuit_gaschipx24|528.gaschip|-",
            "milkreformer|ass.milkreformer|geospace:machine_milk_reformer|1|600|100|mat:steel/castplatex14,#c:ingots/steelx2,geontm:motorx2,mat:steel/pipex8|-|geontm:item_expensive_steel_platingx4,geontm:motorx4,mat:steel/pipex8|-|-",
            "molychip|ass.molyChip|geospace:circuit_molychip|1|100|1500|geontm:powder_molysitex1,#c:billets/red_copperx1,mat:gold/wirex1|-|-|-|-",
            "mp_fuselage_10_15_balefire|ass.mp_fuselage_10_15_balefire|geontm:mp_fuselage_10_15_balefire|1|400|100|geontm:seg_10x1,geontm:seg_15x1,geontm:steel_scaffoldx9,#c:plates/titaniumx36,#c:plates/saturnitex9|-|-|-|-",
            "mp_fuselage_10_15_hydrogen|ass.mp_fuselage_10_15_hydrogen|geontm:mp_fuselage_10_15_hydrogen|1|400|100|geontm:seg_10x1,geontm:seg_15x1,geontm:steel_scaffoldx9,#c:plates/titaniumx36,#c:plates/ironx9|-|-|-|-",
            "mp_fuselage_10_15_kerosene|ass.mp_fuselage_10_15_kerosene|geontm:mp_fuselage_10_15_kerosene|1|400|100|geontm:seg_10x1,geontm:seg_15x1,geontm:steel_scaffoldx9,#c:plates/titaniumx36,#c:plates/steelx9|-|-|-|-",
            "mp_fuselage_10_15_solid|ass.mp_fuselage_10_15_solid|geontm:mp_fuselage_10_15_solid|1|400|100|geontm:seg_10x1,geontm:seg_15x1,geontm:steel_scaffoldx9,#c:plates/titaniumx36,#c:plates/aluminiumx9|-|-|-|-",
            "mp_fuselage_10_kerosene|ass.mp_fuselage_10_kerosene|geontm:mp_fuselage_10_kerosene|1|400|100|geontm:seg_10x2,geontm:steel_scaffoldx3,#c:plates/titaniumx12,#c:plates/steelx3|-|-|-|-",
            "mp_fuselage_10_long_kerosene|ass.mp_fuselage_10_long_kerosene|geontm:mp_fuselage_10_long_kerosene|1|400|100|geontm:seg_10x2,geontm:steel_scaffoldx6,#c:plates/titaniumx24,#c:plates/steelx6|-|-|-|-",
            "mp_fuselage_10_long_solid|ass.mp_fuselage_10_long_solid|geontm:mp_fuselage_10_long_solid|1|400|100|geontm:seg_10x2,geontm:steel_scaffoldx6,#c:plates/titaniumx24,#c:plates/aluminiumx6|-|-|-|-",
            "mp_fuselage_10_solid|ass.mp_fuselage_10_solid|geontm:mp_fuselage_10_solid|1|400|100|geontm:seg_10x2,geontm:steel_scaffoldx3,#c:plates/titaniumx12,#c:plates/aluminiumx3|-|-|-|-",
            "mp_fuselage_10_xenon|ass.mp_fuselage_10_xenon|geontm:mp_fuselage_10_xenon|1|400|100|geontm:seg_10x2,geontm:steel_scaffoldx3,#c:plates/titaniumx12,mat:copper/castplatex3|-|-|-|-",
            "mp_fuselage_15_20_kerosene|ass.mp_fuselage_15_20_kerosene|geontm:mp_fuselage_15_20_kerosene|1|400|100|geontm:seg_15x1,geontm:seg_20x1,geontm:steel_scaffoldx16,#c:plates/titaniumx64,#c:plates/steelx1|-|-|-|-",
            "mp_fuselage_15_20_solid|ass.mp_fuselage_15_20_solid|geontm:mp_fuselage_15_20_solid|1|400|100|geontm:seg_15x1,geontm:seg_20x1,geontm:steel_scaffoldx16,#c:plates/titaniumx64,#c:plates/aluminiumx1|-|-|-|-",
            "mp_fuselage_15_hydrogen|ass.mp_fuselage_15_hydrogen|geontm:mp_fuselage_15_hydrogen|1|400|100|geontm:seg_15x2,geontm:steel_scaffoldx12,#c:plates/titaniumx48,#c:plates/ironx1|-|-|-|-",
            "mp_fuselage_15_kerosene|ass.mp_fuselage_15_kerosene|geontm:mp_fuselage_15_kerosene|1|400|100|geontm:seg_15x2,geontm:steel_scaffoldx12,#c:plates/titaniumx48,#c:plates/steelx1|-|-|-|-",
            "mp_fuselage_15_solid|ass.mp_fuselage_15_solid|geontm:mp_fuselage_15_solid|1|400|100|geontm:seg_15x2,geontm:steel_scaffoldx12,#c:plates/titaniumx48,#c:plates/aluminiumx1|-|-|-|-",
            "mp_thruster_10_kerosene|ass.mp_thruster_10_kerosene|geontm:mp_thruster_10_kerosene|1|400|100|geontm:seg_10x1,mat:steel/pipex1,#c:ingots/tungstenx4,#c:plates/steelx4|-|-|-|-",
            "mp_thruster_10_solid|ass.mp_thruster_10_solid|geontm:mp_thruster_10_solid|1|400|100|geontm:seg_10x1,geontm:coil_tungstenx1,#c:ingots/dura_steelx4,#c:plates/steelx4|-|-|-|-",
            "mp_thruster_10_xenon|ass.mp_thruster_10_xenon|geontm:mp_thruster_10_xenon|1|400|100|geontm:seg_10x1,#c:plates/steelx4,mat:steel/pipex12,geontm:arc_electrode_lanthaniumx1|-|-|-|-",
            "mp_thruster_15_balefire|ass.mp_thruster_15_balefire|geontm:mp_thruster_15_balefire|1|400|100|geontm:seg_15x1,geontm:plate_polymerx16,geontm:pwr_fuelx2,#c:ingots/deshx16,#c:plates/saturnitex24,mat:copper/castplatex4,geontm:ingot_uranium_fuelx8|-|-|-|-",
            "mp_thruster_15_balefire_large|ass.mp_thruster_15_balefire_large|geontm:mp_thruster_15_balefire_large|1|400|100|geontm:seg_15x1,geontm:plate_polymerx16,geontm:pwr_fuelx2,#c:ingots/deshx24,#c:plates/saturnitex32,mat:copper/castplatex4,geontm:ingot_uranium_fuelx8|-|-|-|-",
            "mp_thruster_15_balefire_short|ass.mp_thruster_15_balefire_short|geontm:mp_thruster_15_balefire_short|1|400|100|geontm:seg_15x1,geontm:plate_polymerx8,geontm:pwr_fuelx1,#c:ingots/deshx8,#c:plates/saturnitex12,mat:copper/castplatex2,geontm:ingot_uranium_fuelx4|-|-|-|-",
            "mp_thruster_15_hydrogen|ass.mp_thruster_15_hydrogen|geontm:mp_thruster_15_hydrogen|1|400|100|geontm:seg_15x1,mat:steel/pipex1,#c:ingots/tungstenx8,#c:plates/steelx6,#c:ingots/saturnitex4|-|-|-|-",
            "mp_thruster_15_hydrogen_dual|ass.mp_thruster_15_hydrogen_dual|geontm:mp_thruster_15_hydrogen_dual|1|400|100|geontm:seg_15x1,mat:steel/pipex1,#c:ingots/tungstenx4,#c:plates/steelx6,#c:ingots/saturnitex1|-|-|-|-",
            "mp_thruster_15_kerosene|ass.mp_thruster_15_kerosene|geontm:mp_thruster_15_kerosene|1|400|100|geontm:seg_15x1,mat:steel/pipex1,#c:ingots/tungstenx8,#c:plates/steelx6,#c:ingots/deshx4|-|-|-|-",
            "mp_thruster_15_kerosene_dual|ass.mp_thruster_15_kerosene_dual|geontm:mp_thruster_15_kerosene_dual|1|400|100|geontm:seg_15x1,mat:steel/pipex1,#c:ingots/tungstenx4,#c:plates/steelx6,#c:ingots/deshx1|-|-|-|-",
            "mp_thruster_15_kerosene_triple|ass.mp_thruster_15_kerosene_triple|geontm:mp_thruster_15_kerosene_triple|1|400|100|geontm:seg_15x1,mat:steel/pipex1,#c:ingots/tungstenx6,#c:plates/steelx6,#c:ingots/deshx2|-|-|-|-",
            "mp_thruster_15_solid|ass.mp_thruster_15_solid|geontm:mp_thruster_15_solid|1|400|100|geontm:seg_15x1,#c:plates/steelx6,#c:ingots/dura_steelx6,geontm:coil_tungstenx3|-|-|-|-",
            "mp_thruster_15_solid_hexdecuple|ass.mp_thruster_15_solid_hexdecuple|geontm:mp_thruster_15_solid_hexdecuple|1|400|100|geontm:seg_15x1,#c:plates/steelx6,#c:ingots/dura_steelx12,geontm:coil_tungstenx6|-|-|-|-",
            "mp_thruster_20_kerosene|ass.mp_thruster_20_kerosene|geontm:mp_thruster_20_kerosene|1|400|100|geontm:seg_20x1,mat:steel/pipex1,#c:ingots/tungstenx8,#c:plates/steelx6,#c:ingots/deshx2|-|-|-|-",
            "mp_thruster_20_kerosene_dual|ass.mp_thruster_20_kerosene_dual|geontm:mp_thruster_20_kerosene_dual|1|400|100|geontm:seg_20x1,mat:steel/pipex1,#c:ingots/tungstenx12,#c:plates/steelx8,#c:ingots/deshx4|-|-|-|-",
            "mp_thruster_20_kerosene_triple|ass.mp_thruster_20_kerosene_triple|geontm:mp_thruster_20_kerosene_triple|1|400|100|geontm:seg_20x1,mat:steel/pipex1,#c:ingots/tungstenx16,#c:plates/steelx12,#c:ingots/deshx6|-|-|-|-",
            "mp_thruster_20_solid|ass.mp_thruster_20_solid|geontm:mp_thruster_20_solid|1|400|100|geontm:seg_20x1,geontm:coil_tungstenx8,#c:ingots/dura_steelx16,#c:plates/steelx1|-|-|-|-",
            "mp_thruster_20_solid_multi|ass.mp_thruster_20_solid_multi|geontm:mp_thruster_20_solid_multi|1|400|100|geontm:seg_20x1,geontm:coil_tungstenx12,#c:ingots/dura_steelx18,#c:plates/steelx1|-|-|-|-",
            "mp_thruster_20_solid_multier|ass.mp_thruster_20_solid_multier|geontm:mp_thruster_20_solid_multier|1|400|100|geontm:seg_20x1,geontm:coil_tungstenx16,#c:ingots/dura_steelx20,#c:plates/steelx1|-|-|-|-",
            "orbitalstationcomputer|ass.orbitalstationcomputer|geospace:orbital_station_computer|1|200|100|mat:aluminium/castplatex4,#c:plates/stainlessx4,#c:ingots/any_hardplasticx2,#c:dusts/quartzx4,geospace:circuit_molychipx4,geospace:circuit_aerox4|-|mat:aluminium/castplatex4,#c:plates_cast/stainlessx4,geontm:item_expensive_plasticx2,#c:dusts/quartzx16,geospace:item_expensive_astrox2|528.stainless|-",
            "orbitalstationport|ass.orbitalstationport|geospace:orbital_station_port|1|400|100|mat:titanium/weldedplatex6,geontm:motorx4,#c:glass_blocks/colorlessx8,#c:ingots/any_plasticx8,geontm:circuit_basicx4,#c:plates/stainlessx4|-|geospace:item_expensive_stainless_beamx8,geontm:motorx4,#c:glass_blocks/colorlessx8,#c:ingots/any_plasticx8,geontm:item_expensive_circuitx2|528.stainless|-",
            "platenickel|ass.platenickel|geospace:plate_nickel|1|60|100|#c:ingots/nickel_purex1|-|-|-|-",
            "platestainless|ass.platestainless|geospace:plate_stainless|1|60|100|#c:ingots/stainless_steelx1|-|-|-|-",
            "radiator|ass.radiator|geospace:machine_radiator|1|400|100|mat:aluminium/castplatex6,#c:plates/stainlessx6,mat:copper/pipex4,geontm:thermo_elementx3|-|-|-|-",
            "relaysat|ass.relaysat|geontm:sat_relay|1|1200|25000|mat:aluminium/shellx16,geontm:photo_panelx16,geontm:circuit_basicx24,geontm:part_generic_ldex16,geontm:circuit_controllerx1|-|-|-|-",
            "satdysonrelay|ass.satdysonrelay|geospace:sat_dyson_relay|1|600|100|#c:plates/saturnitex24,geontm:motor_bismuthx2,geontm:circuit_advancedx8,fi:geontm:fluid_barrel/geontm:kerosenex1,geontm:thruster_smallx1,mat:bscco/densewirex64,geontm:battery_lithiumx1|-|-|-|-",
            "solarpanel|ass.solarpanel|geospace:machine_solar|1|100|100|#c:plates/stainlessx4,geontm:photo_panelx4,#c:ingots/any_plasticx2,mat:red_copper/wirex8|-|-|-|-",
            "stardar|ass.stardar|geospace:machine_stardar|1|200|100|geontm:motorx4,mat:gold/castplatex16,geontm:photo_panelx32,geontm:magnetronx32,#c:concretesx16,geontm:steel_scaffoldx8,geontm:circuit_basicx4|-|geontm:motorx4,mat:gold/castplatex16,geontm:photo_panelx32,geontm:magnetronx32,geontm:item_expensive_heavy_framex2,geontm:item_expensive_circuitx4|528.aluminium|-",
            "vacuumcircuit|ass.vacuumcircuit|geospace:machine_vacuum_circuit|1|200|100|mat:steel/weldedplatex4,mat:tungsten/wirex16,geontm:turbine_titaniumx1,geontm:circuit_advancedx2|-|-|-|-",
    };

    /** GEONTM rows hbm-space comments out ("we keep the old recipes for these": the old mpt/mpf parts) or drops. */
    private static final String[] REMOVED = {
            "ass.mpt10kero", "ass.mpt10solid", "ass.mpt10xenon", "ass.mpt15kero", "ass.mpt15kerodual",
            "ass.mpt15kerotriple", "ass.mpt15solid", "ass.mpt15solid16", "ass.mpt15hydro", "ass.mpt15hydrodual",
            "ass.mpt15bfshort", "ass.mpt15bf", "ass.mpt15bflarge", "ass.mpt20kero", "ass.mpt20kerodual",
            "ass.mpt20kerotriple", "ass.mpt20solid", "ass.mpt20solidmulti", "ass.mpt20solidmultier",
            "ass.mpf10kero", "ass.mpf10kerolong", "ass.mpf10solid", "ass.mpf10solidlong", "ass.mpf10xenon",
            "ass.mpf1015kero", "ass.mpf1015solid", "ass.mpf1015hydro", "ass.mpf1015bf", "ass.mpf15kero",
            "ass.mpf15solid", "ass.mpf15hydro", "ass.mpf1520kero", "ass.mpf1520solid", "ass.lunarminer",
    };

    private RecipeChangeAssemblyGameTests() {}

    public static void init() {}

    private static void rows(GameTestHelper helper) {
        AssemblyMachineRecipes table = AssemblyMachineRecipes.INSTANCE;
        table.registerRecipes();
        List<String> errors = new ArrayList<>();
        for (String line : EXPECTED) {
            String[] f = line.split("\\|", -1);
            String file = "geospace:assembly_machine/" + f[0];
            GenericRecipe recipe = entry(table, file);
            if (!inForce(f, file)) {
                if (recipe != null) errors.add(file + " loaded while its requirements fail");
                continue;
            }
            if (recipe == null) {
                errors.add(file + " not loaded");
                continue;
            }
            check(errors, file, "name", f[1], recipe.getInternalName());
            ItemStack out = recipe.outputItem != null && recipe.outputItem.length == 1 ? recipe.outputItem[0] : ItemStack.EMPTY;
            check(errors, file, "output", f[2] + "x" + f[3],
                    out.isEmpty() ? "empty" : BuiltInRegistries.ITEM.getKey(out.getItem()) + "x" + out.getCount());
            check(errors, file, "duration", f[4], String.valueOf(recipe.duration));
            check(errors, file, "power", f[5], String.valueOf(recipe.power));
            check(errors, file, "inputs", f[6], stacks(recipe.normalInputItems()));
            check(errors, file, "fluids", f[7], fluids(recipe.normalInputFluids()));
            check(errors, file, "expensive", f[8], recipe.inputItemEx == null ? "-" : stacks(recipe.inputItemEx));
            check(errors, file, "528 pool", f[9], recipe.blueprintPools528 == null ? "-" : String.join(",", recipe.blueprintPools528));
            check(errors, file, "requires", f[10], recipe.requires == null ? "-" : String.join(",", recipe.requires));
        }
        // the table's lookup: each name resolves to the row in force under the current 528 mode
        for (String line : EXPECTED) {
            String[] f = line.split("\\|", -1);
            if (!inForce(f, f[0])) continue;
            GenericRecipe row = table.getRecipe(f[1]);
            if (row == null || !stacks(row.normalInputItems()).equals(f[6]) || !fluids(row.normalInputFluids()).equals(f[7])) {
                errors.add(f[1] + " in the table is not " + f[0] + ": " + (row == null ? "missing" : GenericRecipeCodec.describe(row)));
            }
        }
        // a replacing row takes the position of GEONTM's row it replaces (orderOf in the addon's source), 1.7's line order
        checkOrder(errors, table, "ass.entanglementkit", 45 * AssemblyMachineRecipes.ORDER_STRIDE);
        checkOrder(errors, table, "ass.electrolyzer", 95 * AssemblyMachineRecipes.ORDER_STRIDE);
        checkOrder(errors, table, "ass.relaysat", 348 * AssemblyMachineRecipes.ORDER_STRIDE);
        for (String name : REMOVED) {
            if (table.getRecipe(name) != null) errors.add(name + " is still in the table");
        }
        RecipeChangeGameTests.finish(helper, errors);
    }

    private static boolean inForce(String[] fields, String file) {
        return RecipeTables.holds("-".equals(fields[10]) ? List.of() : List.of(fields[10].split(",")), file);
    }

    /** The loaded row of an enabled file. */
    private static GenericRecipe entry(AssemblyMachineRecipes table, String id) {
        for (RecipeTables.Entry<GenericRecipe> entry : table.table.entries()) {
            if (entry.id().equals(id)) {
                GenericRecipe recipe = entry.value();
                recipe.bindStacks();
                return recipe;
            }
        }
        return null;
    }

    private static void checkOrder(List<String> errors, AssemblyMachineRecipes table, String name, int order) {
        GenericRecipe row = table.getRecipe(name);
        if (row == null || row.order != order) errors.add(name + " order " + (row == null ? "missing" : row.order) + ", GEONTM's is " + order);
    }

    private static void check(List<String> errors, String file, String what, String expected, String actual) {
        if (!expected.equals(actual)) errors.add(file + " " + what + ": expected " + expected + ", got " + actual);
    }

    private static String stacks(AStack[] stacks) {
        if (stacks == null || stacks.length == 0) return "-";
        List<String> out = new ArrayList<>();
        for (AStack stack : stacks) out.add(stack(stack) + "x" + stack.stacksize);
        return String.join(",", out);
    }

    private static String stack(AStack stack) {
        if (stack instanceof TagStack tag) return "#" + tag.tag.location();
        if (stack instanceof MaterialStack material) {
            return "mat:" + material.material.name + "/" + material.shape.name().toLowerCase(Locale.ROOT);
        }
        if (stack instanceof FluidContainerStack container) {
            return "fc:" + fluid(Fluids.fromName(container.fluid())) + "/" + container.amount();
        }
        if (stack instanceof RecipeIngredients.FluidItem item) {
            return "fi:" + BuiltInRegistries.ITEM.getKey(item.item) + "/" + fluid(item.fluid);
        }
        if (stack instanceof ComparableStack comparable) return String.valueOf(BuiltInRegistries.ITEM.getKey(comparable.item));
        return "?" + stack.getClass().getSimpleName();
    }

    private static String fluids(FluidStack[] fluids) {
        if (fluids == null || fluids.length == 0) return "-";
        List<String> out = new ArrayList<>();
        for (FluidStack stack : fluids) out.add(fluid(stack.type) + "/" + stack.fill);
        return String.join(",", out);
    }

    private static String fluid(FluidType type) {
        return String.valueOf(BuiltInRegistries.FLUID.getKey(Fluids.toVanilla(type)));
    }
}
