package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.SolidificationRecipes;
import fr.geoventure.geontm.inventory.recipes.SolidificationRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec.ItemOut;
import fr.geoventure.geospace.fluid.SpaceFluids;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * hbm-space {@code SolidificationRecipes.registerDefaults}: the rows hbm-space adds. Replaces
 * the former {@code gen_recipe_changes_chem.py}'s solidification rows.
 */
public final class SolidificationTable extends RecipeSource<Row> {

    public SolidificationTable() {
        super(SolidificationRecipes.TABLE.table.table);
    }

    @Override
    protected void registerDefaults() {
        registerRecipe(Fluids.BLOOD, 1_280, out("geospace:flesh_wafer", 8));
        registerRecipe(Fluids.CARBONDIOXIDE, 1_000, out("geospace:dry_ice", 1));
        registerRecipe(SpaceFluids.AQUEOUS_NICKEL, 500, out("geospace:nickel_salts", 1));
        registerRecipe(SpaceFluids.VINYL, 1_000, out("geontm:ingot_pvc", 1));
    }

    /** hbm-space {@code registerRecipe(type, quantity, output)}; the id is the fluid. */
    private void registerRecipe(FluidType type, int quantity, ItemOut output) {
        register(type.getKey(), new Row(type, Optional.of(quantity), Optional.empty(), output));
    }

    private static ItemOut out(String id, int count) {
        return new ItemOut(BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), count);
    }
}
