package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.LiquefactionRecipes;
import fr.geoventure.geontm.inventory.recipes.LiquefactionRecipes.Row;
import com.mojang.datafixers.util.Either;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * hbm-space {@code LiquefactionRecipes.registerDefaults}: the rows hbm-space adds or changes. {@code Blocks.cobblestone}
 * and {@code Blocks.stone} became {@code KEY_COBBLESTONE} and {@code KEY_STONE}, packed ice yields 2,000 mB instead
 * of 1,000, and root beer takes the Laythe root instead of any log (GEONTM's rows removed by
 * {@code recipe_removals/liquefaction.json}). The id is the input as GEONTM spells it.
 */
public final class LiquefactionTable extends RecipeSource<Row> {

    public LiquefactionTable() {
        super(LiquefactionRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {
        // 1.7's descriptive row ids (the tests address rows by them, not by input).
        remove("geontm:liquefaction/tag_minecraft_logs");
        register("log", new Row(Either.right(item("geospace:laythe_root")), new FluidStack(100, Fluids.MUG)));
        remove("geontm:liquefaction/cobblestone");
        register("cobblestone", new Row(Either.left(tag("c:cobblestones")), new FluidStack(250, Fluids.LAVA)));
        remove("geontm:liquefaction/stone");
        register("stone", new Row(Either.left(tag("c:stones")), new FluidStack(250, Fluids.LAVA)));
        remove("geontm:liquefaction/packed_ice");
        put(item("minecraft:packed_ice"), new FluidStack(2000, Fluids.WATER));
        put(item("geospace:dry_ice"), new FluidStack(1000, Fluids.CARBONDIOXIDE));
        put(item("geospace:flesh"), new FluidStack(100, Fluids.BLOOD));
        put(item("geontm:ingot_osmiridium"), new FluidStack(24_000, Fluids.ETHANOL)); // sic: 24,000 mB ethanol, as hbm-space
    }

    /** hbm-space {@code recipes.put(tag, output)}. */
    private void put(TagKey<Item> input, FluidStack output) {
        Identifier location = input.location();
        register("tag_" + location.getNamespace() + "_" + location.getPath().replace('/', '_'), new Row(Either.left(input), output));
    }

    /** hbm-space {@code recipes.put(new ComparableStack(item), output)}. */
    private void put(Item input, FluidStack output) {
        Identifier location = BuiltInRegistries.ITEM.getKey(input);
        register(location.getNamespace().equals("minecraft") ? location.getPath() : location.getNamespace() + "_" + location.getPath(),
                new Row(Either.right(input), output));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, Ids.parse(id));
    }
}
