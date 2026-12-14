package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.CokerRecipes;
import fr.geoventure.geontm.inventory.recipes.CokerRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec.ItemOut;
import fr.geoventure.geospace.fluid.SpaceFluids;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * hbm-space {@code CokerRecipes.registerDefaults}: the rows hbm-space adds ({@code coke(PETROLEUM)} is GEONTM's
 * {@code coke_petroleum}). Replaces the former {@code gen_recipe_changes_chem.py}'s coker rows.
 */
public final class CokerTable extends RecipeSource<Row> {

    public CokerTable() {
        super(CokerRecipes.TABLE.table.table);
    }

    @Override
    protected void registerDefaults() {
        registerRecipe(SpaceFluids.BROMINE, 1_000, out("geontm:powder_bromine"), new FluidStack(Fluids.GAS, 500));
        registerRecipe(SpaceFluids.SCUTTERBLOOD, 16_000, out("geontm:coke_petroleum"), new FluidStack(Fluids.GAS_COKER, 1_600));
    }

    private void registerRecipe(FluidType type, int quantity, ItemOut output, FluidStack byproduct) {
        register(type.getKey(), new Row(type, Optional.of(quantity), Optional.empty(), output, Optional.ofNullable(byproduct), Optional.empty()));
    }

    private static ItemOut out(String id) {
        return new ItemOut(BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), 1);
    }
}
