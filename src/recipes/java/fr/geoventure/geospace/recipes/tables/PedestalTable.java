package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.recipes.PedestalRecipes;
import fr.geoventure.geontm.inventory.recipes.PedestalRecipes.Row;
import fr.geoventure.geospace.fork.SpacePedestalConditions;
import fr.geoventure.geocore.world.RecipeSource;

/** Space PedestalRecipes requires NEW_MOON for the Dani ritual. */
public final class PedestalTable extends RecipeSource<Row> {

    public PedestalTable() {
        super(PedestalRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {
        var id = "geontm:pedestal/gun_light_revolver_dani";
        var base = loaded(id);
        remove(id);
        register("gun_light_revolver_dani", new Row(base.output(), base.count(), base.grid(),
                SpacePedestalConditions.NEW_MOON, base.set(), base.order()));
    }
}
