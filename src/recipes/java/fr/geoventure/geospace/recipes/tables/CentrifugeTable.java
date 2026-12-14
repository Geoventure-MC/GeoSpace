package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.inventory.recipes.CentrifugeRecipes;
import fr.geoventure.geontm.inventory.recipes.CentrifugeRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.CrystallizerRecipes.ItemOutput;
import fr.geoventure.geontm.inventory.recipes.CrystallizerRecipes.ChanceOutput;
import fr.geoventure.geontm.inventory.recipes.CrystallizerRecipes.Output;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec.ItemOut;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * hbm-space {@code CentrifugeRecipes.register}: the rows hbm-space adds (the bedrock-ore loops are
 * {@code BedrockOre*} tables). Each row takes the order of the GEONTM row it follows in hbm-space's list, looked up from
 * GEONTM's loaded table. {@code oreAll(ore_fire)} is NTM:
 * Space's {@code geospace:ores/ore_fire} tag; {@code Mats.MAT_GALLIUM/MAT_ARSENIC.make(bedrock_ore_fragment, n)} are NTM: Space's fragment items. The id is the
 * input item's path, or {@code ore_<name>} for an ore tag. Replaces the former {@code gen_recipe_changes_chem.py}'s centrifuge
 * rows and the ore family's {@code ore_nickel}.
 */
public final class CentrifugeTable extends RecipeSource<Row> {

    public CentrifugeTable() {
        super(CentrifugeRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {

        // hbm-space puts NI.ore() right after IRON.ore()
        put("ore_nickel", tag("c:ores/nickel"), after("geontm:centrifuge/tag_ores_iron"),
                out("geospace:chunk_ore_pentlandite", 2), out("geontm:sulfur", 1), out("geontm:powder_iron", 1), out("minecraft:gravel", 1));
        register("ore_nickel_raw", new Row(tag("c:raw_materials/nickel_pure"), List.of(
                new ChanceOutput(out("geospace:chunk_ore_pentlandite", 2), 0.667F),
                new ChanceOutput(out("geontm:sulfur", 1), 0.667F),
                new ChanceOutput(out("geontm:powder_iron", 1), 0.667F),
                new ChanceOutput(out("minecraft:gravel", 1), 0.667F)), List.of(), after("geontm:centrifuge/tag_ores_iron")));

        put("ore_fire", tag("geospace:ores/ore_fire"), after("geontm:centrifuge/ore_nether_fire"),
                out("minecraft:blaze_powder", 2), out("geontm:powder_fire", 2), out("geontm:ingot_phosphorus", 1), out("minecraft:gravel", 1));

        put(comp("geospace:mineral_fragment_peroxide"), after("geontm:centrifuge/powder_tektite"),
                out("geontm:powder_niobium", 4), out("geontm:powder_cobalt", 2), out("geontm:powder_zirconium", 1), out("geontm:powder_beryllium", 1));
        put(comp("geospace:mineral_fragment_nitric"), after("geontm:centrifuge/powder_tektite"),
                out("geospace:powder_gallium", 4), out("geontm:powder_beryllium", 2), out("geontm:powder_niobium", 1), out("geontm:fragment_lanthanium", 1));
        put(comp("geospace:mineral_fragment_sulfuric"), after("geontm:centrifuge/powder_tektite"),
                out("geontm:powder_beryllium", 4), out("geontm:powder_niobium", 2), out("geospace:powder_gallium", 1), out("geontm:fragment_lanthanium", 1));
        put(comp("geospace:mineral_fragment_solvent"), after("geontm:centrifuge/powder_tektite"),
                out("geontm:powder_cobalt", 4), out("geospace:powder_gallium", 2), out("geontm:powder_niobium", 1), out("geontm:powder_coltan", 1));
        put(comp("geospace:mineral_fragment_hydrochloric"), after("geontm:centrifuge/powder_tektite"),
                out("geontm:powder_zirconium", 4), out("geontm:powder_neodymium", 2), out("geontm:powder_niobium", 1), out("geontm:powder_cobalt", 1));
        put(comp("geospace:mineral_fragment_schrabidic"), after("geontm:centrifuge/powder_tektite"),
                out("geontm:powder_co60", 1), out("geontm:nugget_bismuth", 1), out("geontm:powder_asbestos", 6), out("geontm:nugget_technetium", 1));

        put(comp("geospace:ferric_clay"), after("geontm:centrifuge/powder_ash_coal"),
                out("minecraft:clay_ball", 1), out("minecraft:clay_ball", 1), out("geontm:powder_iron", 1), out("geontm:powder_iron", 1));
        put(comp("geospace:ingot_magma"), after("geontm:centrifuge/powder_ash_coal"),
                out("geospace:bedrock_ore_fragment_gallium", 4), out("geospace:bedrock_ore_fragment_arsenic", 2),
                out("geontm:powder_meteorite_tiny", 2), out("geontm:dust_tiny", 3));

        put(comp("geospace:crystal_mineral"), after("geontm:centrifuge/crystal_cobalt"),
                out("geospace:mineral_dust", 2), out("geontm:powder_iron", 2), out("geontm:powder_aluminium", 2), out("geontm:powder_lithium_tiny", 1));
        put(comp("geospace:crystal_nickel"), after("geontm:centrifuge/crystal_cobalt"),
                out("geospace:powder_nickel", 2), out("geospace:powder_nickel", 2), out("geontm:powder_iron", 2), out("geontm:powder_titanium", 1));
        put(comp("geospace:crystal_niobium"), after("geontm:centrifuge/crystal_cobalt"),
                out("geontm:powder_niobium", 2), out("geontm:powder_niobium", 2), out("geontm:powder_iron", 2), out("geospace:nugget_hafnium", 1));
        put(comp("geospace:crystal_zinc"), after("geontm:centrifuge/crystal_cobalt"),
                out("geospace:powder_zinc", 2), out("geospace:powder_zinc", 2), out("geontm:sulfur", 2), out("geontm:powder_aluminium", 1));
        put(comp("geospace:nickel_salts"), after("geontm:centrifuge/crystal_cobalt"),
                out("geontm:powder_iron", 2), out("geospace:powder_nickel", 2), out("geontm:powder_sodium", 1), out("geontm:sulfur", 1));
    }

    /** hbm-space {@code recipes.put(new ComparableStack(item), outputs)}; the id is the item's path. */
    private void put(ComparableStack input, int order, ItemOut... outputs) {
        put(BuiltInRegistries.ITEM.getKey(input.item).getPath(), input, order, outputs);
    }

    private void put(String id, AStack input, int order, ItemOut... outputs) {
        List<Output> out = new java.util.ArrayList<>();
        for (ItemOut item : outputs) out.add(new ItemOutput(item));
        register(id, new Row(input, out, List.of(), order));
    }

    /** The order of the GEONTM row this one follows: the stable sort places it right after (ties sort by id). */
    private int after(String recipeId) {
        return loaded(recipeId).order();
    }

    private static ItemOut out(String id, int count) {
        return new ItemOut(item(id), count);
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    private static ComparableStack comp(String id) {
        return new ComparableStack(item(id));
    }

    private static TagStack tag(String id) {
        return new TagStack(TagKey.create(Registries.ITEM, Ids.parse(id)));
    }
}
