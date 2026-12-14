package fr.geoventure.geospace.gametest;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.CentrifugeRecipes;
import fr.geoventure.geontm.inventory.recipes.ChemicalPlantRecipes;
import fr.geoventure.geontm.inventory.recipes.CokerRecipes;
import fr.geoventure.geontm.inventory.recipes.CrackingRecipes;
import fr.geoventure.geontm.inventory.recipes.CrystallizerRecipes;
import fr.geoventure.geontm.inventory.recipes.DiFurnaceRecipes;
import fr.geoventure.geontm.inventory.recipes.ElectrolyserFluidRecipes;
import fr.geoventure.geontm.inventory.recipes.FractionRecipes;
import fr.geoventure.geontm.inventory.recipes.GasCentrifugeRecipes;
import fr.geoventure.geontm.inventory.recipes.HydrotreatingRecipes;
import fr.geoventure.geontm.inventory.recipes.LiquefactionRecipes;
import fr.geoventure.geontm.inventory.recipes.MixerRecipes;
import fr.geoventure.geontm.inventory.recipes.PyroOvenRecipes;
import fr.geoventure.geontm.inventory.recipes.RefineryRecipes;
import fr.geoventure.geontm.inventory.recipes.ReformingRecipes;
import fr.geoventure.geontm.inventory.recipes.SolidificationRecipes;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.gametest.GameTests;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The recipe-change family's chemistry tables (generated from {@code src/recipes}): every row hbm-space ("NTM: Space")
 * added, changed or removed in ChemicalPlant, Mixer, Crystallizer, Centrifuge, ElectrolyserFluid, Liquefaction,
 * Solidification, Fraction, Cracking, Reforming, Hydrotreating, VacuumRefinery, Coker, GasCentrifuge, PyroOven and
 * MachineRecipes, read back through each table's own lookup. The expected values are written here from hbm-space's
 * source classes (not from the JSON files), as one line per row in a fixed text form.
 */
public final class RecipeChangeChemGameTests {

    private static final GameTests.Suite TESTS = SpaceGameTests.TESTS;

    public static final GameTests.Function CHEMICAL_PLANT = TESTS.function("recipe_change_chem_chemical_plant", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::chemicalPlant));
    public static final GameTests.Function MIXER = TESTS.function("recipe_change_chem_mixer", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::mixer));
    public static final GameTests.Function CRYSTALLIZER = TESTS.function("recipe_change_chem_crystallizer", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::crystallizer));
    public static final GameTests.Function CENTRIFUGE = TESTS.function("recipe_change_chem_centrifuge", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::centrifuge));
    public static final GameTests.Function FLUID_TABLES = TESTS.function("recipe_change_chem_fluid_tables", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::fluidTables));
    public static final GameTests.Function ITEM_FLUID_TABLES = TESTS.function("recipe_change_chem_item_fluid_tables", 40,
            () -> helper -> run(helper, RecipeChangeChemGameTests::itemFluidTables));

    private RecipeChangeChemGameTests() {}

    public static void init() {}

    // ------------------------------------------------------------------------------------------------ chemical plant

    private static void chemicalPlant(List<String> errors) {
        ChemicalPlantRecipes table = ChemicalPlantRecipes.INSTANCE;
        table.registerRecipes();
        // name -> items | fluids in | items out | fluids out | duration | power  (hbm-space ChemicalPlantRecipes)
        String[][] rows = {
                {"chem.biogas", "geontm:biomassx16", "", "", "geontm:biogasx2000", "60", "100"},
                {"chem.rubber", "#c:dusts/sulfurx1,#c:dusts/zincx1", "geontm:unsaturatedsx500", "geontm:ingot_rubberx2", "", "100", "200"},
                {"chem.vinylrubber", "", "geospace:vinylx500,geontm:unsaturatedsx400", "geontm:ingot_rubberx2", "", "100", "400"},
                {"chem.coppersulf", "", "geospace:aqueous_copperx500", "geospace:powder_nickelx2,geontm:powder_copperx2", "geospace:coppersulfatex200", "50", "100"},
                {"chem.uraniumbromide", "#c:billets/u235x1,geontm:powder_brominex1,#c:ingots/asbestosx1", "geontm:hydrogenx4000", "", "geospace:uranium_bromidex4000", "200", "1000"},
                {"chem.thoriumbromide", "#c:billets/thoriumx1,geontm:powder_brominex1,#c:ingots/asbestosx1", "geontm:hydrogenx4000", "", "geospace:thorium_bromidex4000", "200", "1000"},
                {"chem.hydrazine", "", "geontm:nitric_acidx2000,geospace:ammoniax1000", "", "geospace:hydrazinex800", "250", "1000"},
                {"chem.ammonia", "", "geospace:nitrogenx600,minecraft:waterx1000", "", "geospace:ammoniax800", "50", "100"},
                {"chem.bloodfuel", "", "geospace:ammoniax350,geontm:bloodx800", "", "geospace:bloodgasx1000", "250", "1000"},
                {"chem.ammoniumnitrate", "", "geospace:ammoniax500,geospace:nitrogenx1000", "geospace:ammonium_nitratex4", "", "250", "1000"},
                {"chem.nmass", "geontm:pellet_chargedx1,geontm:ingot_euphemiumx1", "geontm:schrabidicx650,geontm:iongelx800", "", "geospace:nmassx1000,geontm:wastegasx2000", "250", "10000"},
                // ChemicalPlantTable quarters 1.7's four-cake batch: cake stacks to 1
                {"chem.masscake", "minecraft:sugarx" + 8 / 4 + ",minecraft:eggx" + 4 / 4,
                        "geospace:cmilkx" + 4000 / 4 + ",geospace:creamx" + 1000 / 4,
                        "minecraft:cakex" + 4 / 4, "", String.valueOf(200 / 4), "100"},
                {"chem.butter", "", "geospace:emilkx1000", "geospace:butterx1", "", "100", "100"},
                {"chem.strawberryicecream", "#c:foods/butterx2,minecraft:packed_icex1,#c:crops/strawberryx4", "geospace:creamx1000", "geospace:s_creamx4", "", "150", "100"},
                {"chem.minmusicecream", "#c:foods/butterx4,geospace:minmus_smoothx2,geospace:minmus_stonex2", "geospace:creamx1000", "geospace:min_creamx4", "", "150", "100"},
                {"chem.minmussmoothstone", "minecraft:icex4,geospace:mint_leavesx2,geospace:minmus_smoothx2", "geospace:milkx350,geospace:emilkx250", "geospace:minmus_smoothx4", "", "200", "1000"},
                {"chem.menthol", "geospace:mint_leavesx4", "geontm:steamx350", "geospace:ingot_mentholx2", "", "50", "100"},
                {"chem.mentholfromminmus", "geospace:minmus_smoothx40", "geontm:steamx350,geontm:sulfuric_acidx500", "geospace:ingot_mentholx15", "", "50", "300"},
                {"chem.mintslice", "geospace:billet_mentholx3,geospace:minmus_stonex1,minecraft:sugarx6", "geospace:milkx350", "geospace:chocolate_mint_billetx3", "", "50", "100"},
                {"chem.minmusstone", "geospace:minmus_smoothx2", "geontm:sulfuric_acidx500", "geospace:minmus_stonex2", "", "300", "500"},
                {"chem.soil", "geospace:ammonium_nitratex1,minecraft:gravelx8", "minecraft:waterx4000", "minecraft:dirtx8", "", "100", "1000"},
                {"chem.chloromethane", "", "geontm:gasx750,geontm:chlorinex250", "", "geospace:chloromethanex1000", "50", "1000"},
                {"chem.nitricacidalt", "", "minecraft:waterx500,geospace:ammoniax1000", "", "geontm:nitric_acidx1000", "50", "1000"},
                {"chem.hydrapiss", "geontm:rag_pissx1", "geontm:nitric_acidx2000", "", "geospace:hydrazinex800", "250", "1000"},
                {"chem.synleather", "#c:ingots/any_plasticx1,minecraft:stringx4", "geontm:peroxidex250", "minecraft:leatherx1", "", "200", "500"},
        };
        for (String[] row : rows) {
            GenericRecipe recipe = table.getRecipe(row[0]);
            if (recipe == null) {
                errors.add(row[0] + " missing");
                continue;
            }
            String got = String.join(" | ", stacks(recipe.inputItem), fluids(recipe.inputFluid), items(recipe.outputItem),
                    fluids(recipe.outputFluid), String.valueOf(recipe.duration), String.valueOf(recipe.power));
            String want = String.join(" | ", row[1], row[2], row[3], row[4], row[5], row[6]);
            if (!got.equals(want)) errors.add(row[0] + ": " + got + " != " + want);
        }
        // the cryo-distillery provides these in hbm-space (removed by another family's file; checked here as a whole)
        for (String gone : new String[] {"chem.oxygen", "chem.xenon", "chem.xenonoxy", "chem.birkeland"}) {
            if (table.getRecipe(gone) != null) errors.add(gone + " still present");
        }
    }

    // ------------------------------------------------------------------------------------------------ mixer

    private static void mixer(List<String> errors) {
        // output -> its rows in selector order: item in | fluids in | output mB | duration
        mixRows(errors, "geontm:nitric_acid",
                " | geospace:ammoniax1000,minecraft:waterx500 | 1000 | 50",
                "#c:dusts/niterx1 | geontm:sulfuric_acidx500 | 1000 | 50");
        mixRows(errors, "geontm:radiosolvent",
                " | geontm:reformgasx750,geontm:chlorinex250 | 1000 | 50",
                "geospace:geysir_chloricx1 | geontm:reformgasx500 | 5000 | 20");
        mixRows(errors, "geontm:oxyhydrogen", " | geontm:hydrogenx500,geontm:oxygenx500 | 1000 | 50");
        mixRows(errors, "geospace:smilk", "#c:crops/strawberryx4 | geospace:milkx500 | 500 | 50");
        mixRows(errors, "geospace:coffee", "geospace:powder_coffeex4 | minecraft:waterx500 | 100 | 50");
        mixRows(errors, "geospace:tea", "geospace:tea_leafx2 | minecraft:waterx500 | 200 | 50");
        mixRows(errors, "geospace:elbowgrease", " | geontm:reformgasx500,geontm:syngasx500 | 1000 | 50");
        mixRows(errors, "geospace:htco4", "geontm:nugget_technetiumx1 | geontm:nitric_acidx500 | 250 | 50");
        mixRows(errors, "geontm:redmud", "geospace:duna_sandsx4 | geospace:hclx1400 | 50 | 100");
        mixRows(errors, "geospace:dicyanoacetylene", " | geospace:ammoniax300,geontm:unsaturatedsx500 | 750 | 50");
        mixRows(errors, "geontm:ethanol", " | geospace:chloroethanex250,geontm:redmudx300 | 450 | 30");
        mixRows(errors, "geospace:scutterblood", "geospace:scuttertailx1 | geospace:hclx300 | 550 | 50");
        mixRows(errors, "geospace:conglomera", "geospace:stone_resource_conglomeratex1 | geospace:aqueous_nickelx250 | 1000 | 70");
        mixRows(errors, "geospace:aqueous_nickel", "#c:dusts/nickelx1 | geospace:brinex250 | 1000 | 80");
        mixRows(errors, "geospace:aqueous_copper", "geontm:chunk_ore_malachitex1 | geospace:brinex250 | 1000 | 80");
        mixRows(errors, "geospace:vinyl",
                "geospace:pvc_logx1 | geontm:radiosolventx250 | 1000 | 20",
                "geospace:powder_pvcx1 | geontm:radiosolventx125 | 500 | 20",
                "geontm:powder_cadmiumx1 | geospace:hgasx500,geontm:unsaturatedsx250 | 500 | 20");
        mixRows(errors, "geospace:cbenz", "geospace:leaf_petx32 | geontm:radiosolventx500 | 250 | 20");
        mixRows(errors, "geospace:lithydro", "geontm:powder_lithiumx3 | geospace:brinex125 | 1000 | 100");
    }

    private static void mixRows(List<String> errors, String output, String... want) {
        MixerRecipes.MixerRecipe[] rows = MixerRecipes.getOutput(fluid(output));
        List<String> got = new ArrayList<>();
        if (rows != null) {
            for (MixerRecipes.MixerRecipe row : rows) {
                List<FluidStack> in = new ArrayList<>();
                if (row.input1 != null) in.add(row.input1);
                if (row.input2 != null) in.add(row.input2);
                got.add((row.solidInput == null ? "" : GenericRecipeCodec.describe(row.solidInput)) + " | "
                        + fluids(in.toArray(FluidStack[]::new)) + " | " + row.output + " | " + row.processTime);
            }
        }
        if (!got.equals(List.of(want))) errors.add("mixer " + output + ": " + got + " != " + List.of(want));
    }

    // ------------------------------------------------------------------------------------------------ crystallizer

    private static void crystallizer(List<String> errors) {
        // input item, acid -> output, acid mB, duration, input count  (hbm-space CrystallizerRecipes)
        crys(errors, "geospace:ore_fire", "geontm:peroxide", "geontm:crystal_phosphorusx1", 500, 600, 1);
        crys(errors, "geospace:crystal_mineral", "geontm:peroxide", "geontm:crystal_diamondx1", 500, 600, 1);
        crys(errors, "minecraft:cobblestone", "geontm:peroxide", "geontm:reinforced_stonex1", 500, 100, 1);
        crys(errors, "geospace:saltleaf", "geospace:scutterblood", "geontm:gem_sodalitex1", 1000, 600, 5);
        crys(errors, "geontm:chunk_ore_malachite", "geospace:coppersulfate", "geontm:crystal_copperx1", 350, 600, 1);
        crys(errors, "geospace:nickel_salts", "geontm:nitric_acid", "geospace:crystal_nickelx1", 500, 600, 1);
        crys(errors, "geospace:leaf_rubber", "geospace:hcl", "geontm:ingot_rubberx1", 500, 600, 64);
        String[][] fragments = {{"geontm:peroxide", "peroxide", "500"}, {"geontm:nitric_acid", "nitric", "500"},
                {"geontm:sulfuric_acid", "sulfuric", "500"}, {"geontm:solvent", "solvent", "500"},
                {"geospace:hcl", "hydrochloric", "500"}, {"geontm:schrabidic", "schrabidic", "1000"}};
        for (String[] f : fragments) {
            crys(errors, "geospace:mineral_dust", f[0], "geospace:mineral_fragment_" + f[1] + "x1", Integer.parseInt(f[2]), 300, 1);
        }
        for (String oil : new String[] {"geontm:woodoil", "geontm:fishoil", "geontm:lightoil"}) {
            crys(errors, "geontm:powder_coal", oil, "geontm:chemical_dye_blackx4", 100, 20, 1);
            crys(errors, "geospace:powder_coke_coal", oil, "geontm:chemical_dye_blackx4", 100, 20, 1);
        }
        // the cobblestone row reads the tag now (1.7 KEY_COBBLESTONE)
        CrystallizerRecipes.CrystallizerRecipe cobble = CrystallizerRecipes.getOutput(stack("minecraft:cobblestone"), fluid("geontm:peroxide"));
        if (cobble != null && !GenericRecipeCodec.describe(cobble.input).equals("#c:cobblestonesx1")) {
            errors.add("crystallizer cobblestone input " + GenericRecipeCodec.describe(cobble.input));
        }
    }

    private static void crys(List<String> errors, String input, String acid, String output, int amount, int duration, int count) {
        CrystallizerRecipes.CrystallizerRecipe recipe = CrystallizerRecipes.getOutput(stack(input, 64), fluid(acid));
        String want = output + " " + amount + " " + duration + " " + count;
        String got = recipe == null ? "none" : item(recipe.output) + " " + recipe.acidAmount + " " + recipe.duration + " "
                + recipe.input.stacksize;
        if (!got.equals(want)) errors.add("crystallizer " + input + "+" + acid + ": " + got + " != " + want);
    }

    // ------------------------------------------------------------------------------------------------ centrifuge

    private static void centrifuge(List<String> errors) {
        cent(errors, "geospace:ore_fire", "minecraft:blaze_powderx2,geontm:powder_firex2,geontm:ingot_phosphorusx1,minecraft:gravelx1");
        cent(errors, "geospace:mineral_fragment_peroxide", "geontm:powder_niobiumx4,geontm:powder_cobaltx2,geontm:powder_zirconiumx1,geontm:powder_berylliumx1");
        cent(errors, "geospace:mineral_fragment_nitric", "geospace:powder_galliumx4,geontm:powder_berylliumx2,geontm:powder_niobiumx1,geontm:fragment_lanthaniumx1");
        cent(errors, "geospace:mineral_fragment_sulfuric", "geontm:powder_berylliumx4,geontm:powder_niobiumx2,geospace:powder_galliumx1,geontm:fragment_lanthaniumx1");
        cent(errors, "geospace:mineral_fragment_solvent", "geontm:powder_cobaltx4,geospace:powder_galliumx2,geontm:powder_niobiumx1,geontm:powder_coltanx1");
        cent(errors, "geospace:mineral_fragment_hydrochloric", "geontm:powder_zirconiumx4,geontm:powder_neodymiumx2,geontm:powder_niobiumx1,geontm:powder_cobaltx1");
        cent(errors, "geospace:mineral_fragment_schrabidic", "geontm:powder_co60x1,geontm:nugget_bismuthx1,geontm:powder_asbestosx6,geontm:nugget_technetiumx1");
        cent(errors, "geospace:ferric_clay", "minecraft:clay_ballx1,minecraft:clay_ballx1,geontm:powder_ironx1,geontm:powder_ironx1");
        cent(errors, "geospace:ingot_magma", "geospace:bedrock_ore_fragment_galliumx4,geospace:bedrock_ore_fragment_arsenicx2,geontm:powder_meteorite_tinyx2,geontm:dust_tinyx3");
        cent(errors, "geospace:crystal_mineral", "geospace:mineral_dustx2,geontm:powder_ironx2,geontm:powder_aluminiumx2,geontm:powder_lithium_tinyx1");
        cent(errors, "geospace:crystal_nickel", "geospace:powder_nickelx2,geospace:powder_nickelx2,geontm:powder_ironx2,geontm:powder_titaniumx1");
        cent(errors, "geospace:crystal_niobium", "geontm:powder_niobiumx2,geontm:powder_niobiumx2,geontm:powder_ironx2,geospace:nugget_hafniumx1");
        cent(errors, "geospace:crystal_zinc", "geospace:powder_zincx2,geospace:powder_zincx2,geontm:sulfurx2,geontm:powder_aluminiumx1");
        cent(errors, "geospace:nickel_salts", "geontm:powder_ironx2,geospace:powder_nickelx2,geontm:powder_sodiumx1,geontm:sulfurx1");
    }

    private static void cent(List<String> errors, String input, String want) {
        ItemStack[] out = CentrifugeRecipes.getOutput(stack(input));
        String got = out == null ? "none" : items(out);
        if (!got.equals(want)) errors.add("centrifuge " + input + ": " + got + " != " + want);
    }

    // ------------------------------------------------------------------------------------------------ fluid-keyed tables

    private static void fluidTables(List<String> errors) {
        // ElectrolyserFluidRecipes: input mB, out1, out2, duration, byproducts
        electro(errors, "geospace:brine", "400 geontm:hydrogenx200 geontm:oxygenx200 40 geontm:powder_sodiumx2");
        electro(errors, "geospace:aqueous_nickel", "300 - - 40 geospace:powder_nickelx2,geontm:powder_ironx2,geontm:sulfurx4");
        electro(errors, "geospace:coppersulfate", "200 - geontm:oxygenx50 40 geontm:powder_copperx2,geontm:sulfurx2");
        electro(errors, "geospace:hcl", "1000 geontm:hydrogenx500 geontm:chlorinex500 40 ");
        electro(errors, "geospace:lithcarbonate", "1000 geontm:oxygenx12000 - 10 geontm:powder_lithiumx1,geontm:ingot_graphitex1");

        frac(errors, "geospace:conglomera", FractionRecipes.getFractions(fluid("geospace:conglomera")), "geospace:brinex25 geospace:aqueous_nickelx75");
        frac(errors, "geospace:hgas", FractionRecipes.getFractions(fluid("geospace:hgas")), "geospace:chloromethanex25 geontm:chlorinex85");
        frac(errors, "geospace:halolight", FractionRecipes.getFractions(fluid("geospace:halolight")), "geontm:phosgenex35 geospace:chloroethanex75");

        crack(errors, "geontm:oil_ds", "geontm:crackoil_dsx80 geontm:petroleumx20");
        crack(errors, "geontm:diesel_reform", "geontm:kerosene_reformx40 geontm:petroleumx30");
        crack(errors, "geontm:diesel_crack_reform", "geontm:kerosene_reformx40 geontm:petroleumx30");
        crack(errors, "geospace:chloroethane", "geospace:polythylenex50 geontm:chlorinex30");
        crack(errors, "geospace:elbowgrease", "geontm:mercuryx70 geontm:sourgasx50");
        crack(errors, "geospace:cbenz", "geontm:aromaticsx50 geontm:chlorinex30");
        if (CrackingRecipes.getCracking(fluid("geontm:gas")) != null) errors.add("cracking geontm:gas still present (commented out in hbm-space)");

        reform(errors, "geospace:halolight", "geontm:unsaturatedsx50,geontm:reformgasx35,geospace:hclx10");
        reform(errors, "geospace:hgas", "geontm:aromaticsx60,geospace:chloromethanex25,geospace:hclx10");

        hydro(errors, "geospace:ccl", "geontm:hydrogenx10@1 geospace:chloromethanex80,geospace:hclx20");
        hydro(errors, "geospace:cbenz", "geontm:hydrogenx10@1 geontm:xylenex50,geontm:chlorinex40");
        hydro(errors, "geospace:chloroethane", "geontm:hydrogenx10@1 geospace:vinylx50,geontm:chlorinex20");

        RefineryRecipes.VacuumRecipe vacuum = RefineryRecipes.getVacuum(fluid("geospace:tcrude"));
        String vac = vacuum == null ? "none" : fluids(new FluidStack[] {vacuum.frac1(), vacuum.frac2(), vacuum.frac3(), vacuum.frac4()});
        if (!vac.equals("geospace:halolightx40,geospace:chloromethanex25,geospace:hclx20,geospace:hgasx15")) {
            errors.add("vacuum geospace:tcrude: " + vac);
        }

        coker(errors, "geospace:bromine", "1000 geontm:powder_brominex1 geontm:gasx500");
        coker(errors, "geospace:scutterblood", "16000 geontm:coke_petroleumx1 geontm:gas_cokerx1600");

        solid(errors, "geontm:blood", "1280 geospace:flesh_waferx8");
        solid(errors, "geontm:carbondioxide", "1000 geospace:dry_icex1");
        solid(errors, "geospace:aqueous_nickel", "500 geospace:nickel_saltsx1");
        solid(errors, "geospace:vinyl", "1000 geontm:ingot_pvcx1");

        // GasCentrifugeRecipes: MINSOL (500 consumed, 500 produced, -> MINSOLSEP; iron) and MINSOLSEP (500, 0; cleaned crystal)
        GasCentrifugeRecipes.PseudoFluidType minsol = GasCentrifugeRecipes.FLUID_CONVERSIONS.get(fluid("geospace:minsol"));
        if (minsol == null || !minsol.getName().equals("MINSOL") || minsol.getFluidConsumed() != 500 || minsol.getFluidProduced() != 500
                || !items(minsol.getOutput()).equals("geontm:powder_ironx1")) {
            errors.add("pseudo fluid MINSOL wrong: " + (minsol == null ? "none" : minsol.getName()));
        } else {
            GasCentrifugeRecipes.PseudoFluidType sep = minsol.getOutputType();
            if (!sep.getName().equals("MINSOLSEP") || sep.getFluidConsumed() != 500 || sep.getFluidProduced() != 0
                    || !items(sep.getOutput()).equals("geospace:crystal_cleanedx1")
                    || sep.getOutputType() != GasCentrifugeRecipes.PseudoFluidType.NONE) {
                errors.add("pseudo fluid MINSOLSEP wrong: " + sep.getName());
            }
        }
        boolean shown = false;
        for (GasCentrifugeRecipes.GasCentrifugeRecipe row : GasCentrifugeRecipes.RECIPES) {
            if (row.input.type == fluid("geospace:minsol") && row.input.fill == 1000 && !row.highSpeed && row.centrifuges == 2
                    && items(row.output).equals("geontm:powder_ironx1,geospace:crystal_cleanedx1")) shown = true;
        }
        if (!shown) errors.add("gas centrifuge display row for geospace:minsol missing");

        // PyroOvenRecipes registerSFAuto(POLYTHYLENE): 1,440,000 TU * 1000 * 0.5 / 50,000 TU/B = 14,400 -> 14,000 mB
        boolean pyro = false;
        for (PyroOvenRecipes.PyroOvenRecipe row : PyroOvenRecipes.getAll()) {
            if (row.inputFluid != null && row.inputFluid.type == fluid("geospace:polythylene")) {
                pyro = row.inputFluid.fill == 14000 && row.inputItem == null && row.outputFluid == null
                        && item(row.outputItem).equals("geontm:solid_fuelx1") && row.duration == 60;
                if (!pyro) errors.add("pyrolysis polythylene: " + row.inputFluid.fill + " mB -> " + item(row.outputItem));
            }
        }
        if (!pyro) errors.add("pyrolysis polythylene missing or wrong");
    }

    private static void electro(List<String> errors, String input, String want) {
        ElectrolyserFluidRecipes.ElectrolysisRecipe r = ElectrolyserFluidRecipes.getRecipe(fluid(input));
        String got = r == null ? "none" : r.amount + " " + one(r.output1) + " " + one(r.output2) + " " + r.duration + " " + items(r.byproduct);
        if (!got.equals(want)) errors.add("electrolyser " + input + ": " + got + " != " + want);
    }

    private static void frac(List<String> errors, String input, FractionRecipes.FractionPair pair, String want) {
        String got = pair == null ? "none" : one(pair.left()) + " " + one(pair.right());
        if (!got.equals(want)) errors.add("fraction " + input + ": " + got + " != " + want);
    }

    private static void crack(List<String> errors, String input, String want) {
        CrackingRecipes.CrackingRecipe r = CrackingRecipes.getCracking(fluid(input));
        String got = r == null ? "none" : one(r.left()) + " " + one(r.right());
        if (!got.equals(want)) errors.add("cracking " + input + ": " + got + " != " + want);
    }

    private static void reform(List<String> errors, String input, String want) {
        ReformingRecipes.ReformingRecipe r = ReformingRecipes.getOutput(fluid(input));
        String got = r == null ? "none" : fluids(new FluidStack[] {r.out1(), r.out2(), r.out3()});
        if (!got.equals(want)) errors.add("reforming " + input + ": " + got + " != " + want);
    }

    private static void hydro(List<String> errors, String input, String want) {
        HydrotreatingRecipes.HydrotreatingRecipe r = HydrotreatingRecipes.getOutput(fluid(input));
        String got = r == null ? "none" : one(r.hydrogen()) + "@" + r.hydrogen().pressure + " " + fluids(new FluidStack[] {r.out1(), r.out2()});
        if (!got.equals(want)) errors.add("hydrotreating " + input + ": " + got + " != " + want);
    }

    private static void coker(List<String> errors, String input, String want) {
        CokerRecipes.CokerRecipe r = CokerRecipes.getOutput(fluid(input));
        String got = r == null ? "none" : r.amount() + " " + item(r.output()) + " " + one(r.byproduct());
        if (!got.equals(want)) errors.add("coker " + input + ": " + got + " != " + want);
    }

    private static void solid(List<String> errors, String input, String want) {
        SolidificationRecipes.SolidRecipe r = SolidificationRecipes.getOutput(fluid(input));
        String got = r == null ? "none" : r.amount() + " " + item(r.output());
        if (!got.equals(want)) errors.add("solidification " + input + ": " + got + " != " + want);
    }

    // ------------------------------------------------------------------------------------------------ item-keyed tables

    private static void itemFluidTables(List<String> errors) {
        // LiquefactionRecipes (hbm-space): KEY_COBBLESTONE / KEY_STONE 250 lava, packed ice 2000 water, dry ice 1000 CO2,
        // flesh 100 blood, osmiridium ingot 24000 ethanol
        liquefy(errors, "minecraft:cobblestone", "minecraft:lavax250");
        liquefy(errors, "minecraft:stone", "minecraft:lavax250");
        liquefy(errors, "minecraft:packed_ice", "minecraft:waterx2000");
        liquefy(errors, "geospace:dry_ice", "geontm:carbondioxidex1000");
        liquefy(errors, "geospace:flesh", "geontm:bloodx100");
        liquefy(errors, "geontm:ingot_osmiridium", "geontm:ethanolx24000");
        liquefy(errors, "geospace:laythe_root", Fluids.MUG.getRegistryName() + "x100");
        liquefy(errors, "minecraft:oak_log", "none");
        for (String id : new String[] {"minecraft:cobblestone", "minecraft:stone"}) {
            Item item = BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow();
            if (LiquefactionRecipes.getItemRecipes().containsKey(item)) errors.add("liquefaction " + id + " is still an item row (1.7: ore-dict key)");
        }

        // MachineRecipes.getAlloyFuels gains powder_coke (DiFurnace fuel 400, as coke)
        for (String id : new String[] {"geospace:powder_coke_coal", "geospace:powder_coke_lignite", "geospace:powder_coke_petroleum"}) {
            int power = DiFurnaceRecipes.getItemPower(stack(id));
            if (power != 400) errors.add("difurnace fuel " + id + " = " + power);
            boolean listed = false;
            for (ItemStack fuel : DiFurnaceRecipes.getAlloyFuels()) listed |= item(fuel).equals(id + "x1");
            if (!listed) errors.add("alloy fuels lack " + id);
        }
    }

    private static void liquefy(List<String> errors, String input, String want) {
        FluidStack out = LiquefactionRecipes.getOutput(stack(input));
        String got = out == null ? "none" : one(out);
        if (!got.equals(want)) errors.add("liquefaction " + input + ": " + got + " != " + want);
    }

    // ------------------------------------------------------------------------------------------------ helpers

    private static void run(GameTestHelper helper, Consumer<List<String>> check) {
        List<String> errors = new ArrayList<>();
        try {
            check.accept(errors);
        } catch (RuntimeException e) {
            errors.add(e.toString());
        }
        RecipeChangeGameTests.finish(helper, errors);
    }

    private static FluidType fluid(String id) {
        for (FluidType type : Fluids.getAll()) if (type.getRegistryName().equals(id)) return type;
        throw new IllegalStateException("no fluid " + id);
    }

    private static ItemStack stack(String id) {
        return stack(id, 1);
    }

    private static ItemStack stack(String id, int count) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }

    private static String item(ItemStack stack) {
        return stack == null || stack.isEmpty() ? "-" : BuiltInRegistries.ITEM.getKey(stack.getItem()) + "x" + stack.getCount();
    }

    private static String items(ItemStack[] stacks) {
        List<String> out = new ArrayList<>();
        if (stacks != null) for (ItemStack stack : stacks) out.add(item(stack));
        return String.join(",", out);
    }

    private static String stacks(AStack[] stacks) {
        List<String> out = new ArrayList<>();
        if (stacks != null) for (AStack stack : stacks) out.add(GenericRecipeCodec.describe(stack));
        return String.join(",", out);
    }

    private static String one(FluidStack stack) {
        return stack == null || stack.type == Fluids.NONE || stack.fill == 0 ? "-" : stack.type.getRegistryName() + "x" + stack.fill;
    }

    private static String fluids(FluidStack[] stacks) {
        List<String> out = new ArrayList<>();
        if (stacks != null) for (FluidStack stack : stacks) if (stack != null && stack.type != Fluids.NONE) out.add(one(stack));
        return String.join(",", out);
    }
}
