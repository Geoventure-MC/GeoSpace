package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.recipes.GasCentrifugeRecipes;
import fr.geoventure.geontm.inventory.recipes.GasCentrifugeRecipes.DisplayRow;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec.ItemOut;
import fr.geoventure.geospace.fluid.SpaceFluids;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;

/**
 * hbm-space {@code GasCentrifugeRecipes.register}: the {@code gasCent} display row hbm-space adds, mineral solution
 * (its pseudo-fluid chain MINSOL to MINSOLSEP is the {@code pseudo_fluid} table). Replaces
 * the former {@code gen_recipe_changes_chem.py}'s gas_centrifuge row.
 */
public final class GasCentrifugeTable extends RecipeSource<DisplayRow> {

    public GasCentrifugeTable() {
        super(GasCentrifugeRecipes.DISPLAY.table);
    }

    @Override
    protected void registerDefaults() {
        put("minsol", new FluidStack(1000, SpaceFluids.MINSOL), new ItemOut[] {out("geontm:powder_iron"), out("geospace:crystal_cleaned")}, false, 2);
    }

    /** hbm-space {@code gasCent.put(input, new Object[] {outputs, isHighSpeed, centrifuges})}, under an id per row. */
    private void put(String id, FluidStack input, ItemOut[] outputs, boolean highSpeed, int centrifuges) {
        register(id, new DisplayRow(input, List.of(outputs), highSpeed, centrifuges));
    }

    private static ItemOut out(String id) {
        return new ItemOut(BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id)), 1);
    }
}
