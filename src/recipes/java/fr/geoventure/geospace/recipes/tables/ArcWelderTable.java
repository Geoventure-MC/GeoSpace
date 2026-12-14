package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.RecipesCommon.MaterialStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.material.MaterialShapes;
import fr.geoventure.geontm.inventory.material.Mats;
import fr.geoventure.geontm.inventory.recipes.ArcWelderRecipes;
import fr.geoventure.geontm.inventory.recipes.ArcWelderRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.ItemData;
import fr.geoventure.geontm.inventory.recipes.loader.ItemSpec;
import fr.geoventure.geospace.fluid.SpaceFluids;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * hbm-space {@code ArcWelderRecipes.registerDefaults}: the rows hbm-space adds. Each takes the order of the GEONTM row it
 * follows (the welded stainless plate after the welded aluminium plate; the space rows after GEONTM's last, the Volcano
 * missile); the rocket fuselage rows have none (after GEONTM's). {@code OreDictStack(MAT.plateWelded())} and the like are
 * material stacks. Replaces the former {@code gen_recipe_changes_nuclear.py}'s {@code gen_arc_welder} and the rocket
 * follow-up's {@code rp_fuselage_20_*} rows.
 */
public final class ArcWelderTable extends RecipeSource<Row> {

    public ArcWelderTable() {
        super(ArcWelderRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {

        add("plate_welded_stainless", 12, new ArcWelderRecipe(item("geospace:plate_welded_stainless"), 250, 20_000L,
                mat("stainless", MaterialShapes.CASTPLATE, 2)));

        // the rocket fuselages (no order: after GEONTM's rows)
        add("rp_fuselage_20_1", Integer.MAX_VALUE, new ArcWelderRecipe(item("geospace:rp_f_20_1"), 100, 20_000L,
                mat("stainless", MaterialShapes.WELDEDPLATE, 1), comp("geontm:seg_20", 2), mat("titanium", MaterialShapes.SHELL, 1))); // 1 welded stainless, 1 titanium shell
        add("rp_fuselage_20_3", Integer.MAX_VALUE, new ArcWelderRecipe(item("geospace:rp_f_20_3"), 150, 30_000L,
                mat("stainless", MaterialShapes.WELDEDPLATE, 1), comp("geospace:rp_f_20_1", 1), mat("titanium", MaterialShapes.SHELL, 2))); // 2 weld stain, 3 tit shells
        add("rp_fuselage_20_6", Integer.MAX_VALUE, new ArcWelderRecipe(item("geospace:rp_f_20_6"), 200, 50_000L,
                mat("stainless", MaterialShapes.WELDEDPLATE, 2), comp("geospace:rp_f_20_3", 1), mat("titanium", MaterialShapes.SHELL, 3)));
        add("rp_fuselage_20_12", Integer.MAX_VALUE, new ArcWelderRecipe(item("geospace:rp_f_20_12"), 250, 60_000L, new FluidStack(Fluids.OXYGEN, 500),
                mat("stainless", MaterialShapes.WELDEDPLATE, 4), comp("geospace:rp_f_20_6", 1), mat("titanium", MaterialShapes.SHELL, 6)));

        // space misc, after GEONTM's last row (missile_volcano)
        int late = 41;
        add("insert_cmb", late, new ArcWelderRecipe(item("geospace:insert_cmb"), 600, 50_000L, new FluidStack(SpaceFluids.NEON, 2_000),
                tag("c:plates/combine_steel", 2), tag("c:ingots/u238", 1)));
        add("machine_xenon_thruster", late, new ArcWelderRecipe(item("geospace:machine_xenon_thruster"), 200, 50_000L, new FluidStack(SpaceFluids.ARGON, 1_000),
                mat("tungsten", MaterialShapes.WELDEDPLATE, 2), tag("c:plates/stainless", 6), comp("geontm:arc_electrode", 1)));
        add("circuit_avionics", late, new ArcWelderRecipe(item("geospace:circuit_avionics"), 250, 25_000L,
                mat("aluminium", MaterialShapes.CASTPLATE, 2), comp("geospace:circuit_aero", 2)));
    }

    /** hbm-space {@code ArcWelderRecipe}. */
    private record ArcWelderRecipe(Item output, int duration, long consumption, FluidStack fluid, AStack... ingredients) {

        ArcWelderRecipe(Item output, int duration, long consumption, AStack... ingredients) {
            this(output, duration, consumption, null, ingredients);
        }
    }

    /** hbm-space {@code recipes.add(recipe)}. */
    private void add(String id, int order, ArcWelderRecipe recipe) {
        register(id, new Row(List.of(recipe.ingredients()), Optional.ofNullable(recipe.fluid()),
                new ItemSpec(recipe.output(), 1, ItemData.NONE), recipe.duration(), recipe.consumption(), order));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    private static AStack comp(String id, int count) {
        return new ComparableStack(item(id), count);
    }

    private static AStack tag(String id, int count) {
        return new TagStack(TagKey.create(Registries.ITEM, Ids.parse(id)), count);
    }

    /** hbm-space {@code new OreDictStack(MAT.shape(), count)}: the material's item of that shape. */
    private static AStack mat(String material, MaterialShapes shape, int count) {
        return new MaterialStack(Mats.matByName.get(material), shape, count);
    }
}
