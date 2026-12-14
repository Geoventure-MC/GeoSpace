package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.HydrotreatingRecipes;
import fr.geoventure.geontm.inventory.recipes.HydrotreatingRecipes.Row;
import fr.geoventure.geospace.fluid.SpaceFluids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.List;

/**
 * hbm-space {@code HydrotreatingRecipes.registerDefaults}: the rows hbm-space adds. Replaces
 * the former {@code gen_recipe_changes_chem.py}'s hydrotreating rows.
 */
public final class HydrotreatingTable extends RecipeSource<Row> {

    public HydrotreatingTable() {
        super(HydrotreatingRecipes.TABLE.table.table);
    }

    @Override
    protected void registerDefaults() {
        put(SpaceFluids.CCL, new FluidStack(Fluids.HYDROGEN, 10, 1),
                new FluidStack(SpaceFluids.CHLOROMETHANE, 80),
                new FluidStack(SpaceFluids.HCL, 20)
        );
        put(SpaceFluids.CBENZ, new FluidStack(Fluids.HYDROGEN, 10, 1),
                new FluidStack(Fluids.XYLENE, 50),
                new FluidStack(Fluids.CHLORINE, 40)
        );
        put(SpaceFluids.CHLOROETHANE, new FluidStack(Fluids.HYDROGEN, 10, 1),
                new FluidStack(SpaceFluids.VINYL, 50),
                new FluidStack(Fluids.CHLORINE, 20)
        );
    }

    /** hbm-space {@code recipes.put(input, new Triplet(hydrogen, out1, out2))}; the id is the input fluid. */
    private void put(FluidType input, FluidStack hydrogen, FluidStack out1, FluidStack out2) {
        register(input.getKey(), new Row(input, hydrogen, List.of(out1, out2)));
    }
}
