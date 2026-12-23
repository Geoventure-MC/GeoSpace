package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.recipes.PressRecipes;
import fr.geoventure.geontm.inventory.recipes.PressRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.ItemData;
import fr.geoventure.geontm.inventory.recipes.loader.ItemSpec;
import fr.geoventure.geontm.items.machine.ItemStamp.StampType;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * geontm-space {@code PressRecipes.registerDefaults}: the rows geontm-space adds, each with the order of the GEONTM row it follows
 * (the stable sort places it right after). The GaAs circuit is NTM: Space's {@code circuit_gaas}; the plates and zinc's wire come from
 * the {@code Mats.orderedList} loops (geontm-space's {@code MAT_ZINC} has the WIRE autogen). The id is the output's path.
 * Replaces the former {@code gen_recipe_changes_metal.py}'s press rows.
 */
public final class PressTable extends RecipeSource<Row> {

    public PressTable() {
        super(PressRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {
        makeRecipe(StampType.CIRCUIT, tag("c:billets/gaas"), item("geospace:circuit_gaas"), 1, after("geontm:press/circuit_silicon"));
        makeRecipe(StampType.PLATE, tag("c:ingots/nickel_pure"), item("geospace:plate_nickel"), 1, after("geontm:press/plate_lead"));
        makeRecipe(StampType.PLATE, tag("c:ingots/stainless"), item("geospace:plate_stainless"), 1, after("geontm:press/plate_saturnite"));
        makeRecipe(StampType.WIRE, tag("c:ingots/zinc"), item("geospace:wire_fine_zinc"), 8, after("geontm:press/wire_fine_zirconium")); // before carbon
    }

    /** hbm-space {@code makeRecipe(type, in, out)}. */
    private void makeRecipe(StampType type, AStack in, Item out, int count, int order) {
        register(BuiltInRegistries.ITEM.getKey(out).getPath(), new Row(type, in, new ItemSpec(out, count, ItemData.NONE), order));
    }

    /** The order of the GEONTM row this one follows: the stable sort places it right after (ties sort by id). */
    private int after(String recipeId) {
        return loaded(recipeId).order();
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    private static AStack tag(String id) {
        return new TagStack(TagKey.create(Registries.ITEM, Ids.parse(id)));
    }
}
