package fr.geoventure.geospace.recipes.tables;

import static fr.geoventure.geontm.inventory.OreDictManager.*;

import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.material.MaterialShapes;
import fr.geoventure.geontm.inventory.material.NTMMaterial;
import fr.geoventure.geontm.inventory.recipes.PlasmaForgeRecipe;
import fr.geoventure.geontm.inventory.recipes.PlasmaForgeRecipes;
import fr.geoventure.geontm.inventory.recipes.loader.GenericTableSource;
import fr.geoventure.geontm.items.ItemEnums.EnumCircuitType;
import fr.geoventure.geontm.items.ModAutogenItems;
import fr.geoventure.geontm.items.ModIntermediateItems;
import fr.geoventure.geontm.items.ModSingularityItems;
import fr.geoventure.geontm.items.ModUpgradeItems;
import fr.geoventure.geospace.inventory.material.SpaceAlloyMaterials;
import fr.geoventure.geospace.registry.DysonContent;
import fr.geoventure.geocore.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * hbm-space {@code PlasmaForgeRecipes.registerDefaults}: the rows hbm-space adds to GEONTM's table, each taking the order of
 * the GEONTM row it follows (equal orders sort by id): {@code plsm.weldstainless} after {@code plsm.weldosmiridium}, the
 * Dyson swarm machines after {@code plsm.dfcstabilizer}. Replaces the former {@code gen_recipe_changes_nuclear.py}'s
 * {@code gen_plasma_forge}.
 */
public final class PlasmaForgeTable extends GenericTableSource<PlasmaForgeRecipe> {

    public PlasmaForgeTable() {
        super(PlasmaForgeRecipes.INSTANCE);
    }

    @Override
    protected void registerDefaults() {
        NTMMaterial STAINLESS = SpaceAlloyMaterials.STAINLESS;
        String autoPlate = "autoswitch.weldPlates";
        int dyson = orderOf("geontm:plasma_forge/dfcstabilizer");

        // after plsm.weldosmiridium
        this.register(at(orderOf("geontm:plasma_forge/weldosmiridium"), (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.weldstainless").setInputEnergy(500_000).setup(125, 20_000L)
                .outputItems(new ItemStack(ModAutogenItems.get(MaterialShapes.WELDEDPLATE, STAINLESS), 1))
                .inputItems(new TagStack(TagKey.create(Registries.ITEM, Ids.of("c", "plates_cast/stainless_steel")), 2)).setGroup(autoPlate, this)));

        // after plsm.dfcstabilizer
        this.register(at(dyson, (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.dysonlauncher").setInputEnergy(50_000_000).setup(1_200, 10_000_000).outputItems(new ItemStack(DysonContent.DYSON_LAUNCHER.get()))
                .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 8_000))
                .inputItems(
                        OSMIRIDIUM.plateWelded().count(16),
                        CMB.plateWelded().count(16),
                        STAINLESS.plateWelded().count(16),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CONTROLLER_ADVANCED), 8))));

        this.register(at(dyson, (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.dysonreceiver").setInputEnergy(50_000_000).setup(1_200, 10_000_000).outputItems(new ItemStack(DysonContent.DYSON_RECEIVER.get()))
                .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 8_000))
                .inputItems(
                        OSMIRIDIUM.plateWelded().count(16),
                        CMB.plateWelded().count(16),
                        new ComparableStack(ModUpgradeItems.crystal_xen.get()),
                        BSCCO.wireDense().count(64),
                        BSCCO.wireDense().count(64),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CONTROLLER_QUANTUM), 16))));

        this.register(at(dyson, (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.dysonconverterhe").setInputEnergy(50_000_000).setup(1_200, 10_000_000).outputItems(new ItemStack(DysonContent.DYSON_CONVERTER_HE.get()))
                .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 8_000))
                .inputItems(
                        OSMIRIDIUM.plateWelded().count(16),
                        CMB.plateWelded().count(16),
                        STAR.plateCast().count(16),
                        BSCCO.wireDense().count(64),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CONTROLLER_QUANTUM), 4))));

        this.register(at(dyson, (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.dysonconvertertu").setInputEnergy(50_000_000).setup(1_200, 10_000_000).outputItems(new ItemStack(DysonContent.DYSON_CONVERTER_TU.get()))
                .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 8_000))
                .inputItems(
                        OSMIRIDIUM.plateWelded().count(16),
                        CMB.plateWelded().count(16),
                        STAR.plateCast().count(16),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CONTROLLER_ADVANCED), 4))));

        this.register(at(dyson, (PlasmaForgeRecipe) new PlasmaForgeRecipe("plsm.dysonconverteranatmo").setInputEnergy(50_000_000).setup(1_200, 10_000_000).outputItems(new ItemStack(DysonContent.DYSON_CONVERTER_ANATMOGENESIS.get()))
                .inputFluids(new FluidStack(Fluids.STELLAR_FLUX, 16_000))
                .inputItems(
                        OSMIRIDIUM.plateWelded().count(16),
                        CMB.plateWelded().count(16),
                        DNT.wireDense().count(16),
                        new ComparableStack(ModSingularityItems.singularity_spark.get()),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CONTROLLER_QUANTUM), 16))));
    }

    /** Rows carry the {@code order} {@link #at} gives them: the order of the GEONTM row they follow. */
    @Override
    protected boolean ordered() {
        return false;
    }

    private static PlasmaForgeRecipe at(int order, PlasmaForgeRecipe recipe) {
        recipe.order = order;
        return recipe;
    }
}
