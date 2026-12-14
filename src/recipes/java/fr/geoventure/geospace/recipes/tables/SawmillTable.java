package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.recipes.SawmillRecipes;
import fr.geoventure.geontm.inventory.recipes.SawmillRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.ItemData;
import fr.geoventure.geontm.inventory.recipes.loader.ItemSpec;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;

/**
 * Space's six polymer sawing overrides, ordered before GEONTM's generic wood tags. PVC planks produce PVC sticks,
 * and these inputs never produce sawdust, including polymer sticks sawn into dust.
 */
public final class SawmillTable extends RecipeSource<Row> {

    public SawmillTable() {
        super(SawmillRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {
        // getOutput's branches in hbm-space's order, -6 (checked first) to -1
        put(-6, "geospace:stick_vinyl", "geontm:dust", 1);
        put(-5, "geospace:stick_pvc", "geontm:dust", 1);
        put(-4, "geospace:vinyl_planks", "geospace:stick_vinyl", 6);
        put(-3, "geospace:pvc_planks", "geospace:stick_pvc", 6);
        put(-2, "geospace:vinyl_log", "geospace:vinyl_planks", 4 * 6 / 4);
        put(-1, "geospace:pvc_log", "geospace:pvc_planks", 4 * 6 / 4);
    }

    /** One {@code getOutput} branch. */
    private void put(int order, String input, String output, int count) {
        Item in = item(input);
        register(BuiltInRegistries.ITEM.getKey(in).getPath(), new Row(new ComparableStack(in),
                new ItemSpec(item(output), count, ItemData.NONE), Optional.empty(), 0F, false, order));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }
}
