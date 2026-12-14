package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.recipes.ShredderRecipes;
import fr.geoventure.geontm.inventory.recipes.ShredderRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipeCodec.ItemOut;
import com.mojang.datafixers.util.Either;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.world.RecipeSource;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

/**
 * hbm-space {@code ShredderRecipes.registerDefaults}: the rows hbm-space adds (GEONTM's rows come first, the first match
 * wins). hbm-space's {@code new ItemStack(block, 1, OreDictionary.WILDCARD_VALUE)} for an ore that exists on several
 * bodies is NTM: Space's {@code geospace:ores/<ore>} tag (every body's form); a plain block key is metadata 0, the Kerbin
 * form. The rows' ids are the input (the item path, {@code minecraft_<path>} for vanilla) or {@code tag_<path>} for the
 * {@code OreDictManager} key loops. The stone keys keep 1.7's descriptive row ids ({@code stone},
 * {@code cobblestone}, {@code sand}). Replaces the former {@code gen_recipe_changes_metal.py}'s shredder rows and the shredder
 * rows of the machines and ore families (ore_fire, ore_glowstone, ore_mineral, ore_nickel, ore_quartz, laythe_coral_block,
 * vinyl/pvc, bobbleheads).
 */
public final class ShredderTable extends RecipeSource<Row> {

    public ShredderTable() {
        super(ShredderRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {

        /* Primary recipes */
        setRecipe(item("minecraft:wheat"), item("geospace:flour"), 1);
        setRecipe(item("geontm:reinforced_light"), item("minecraft:glowstone_dust"), 4);
        setRecipe("ore_glowstone", ores("ore_glowstone"), item("minecraft:glowstone_dust"), 4);
        setRecipe(item("geospace:ore_quartz"), item("geontm:powder_quartz"), 2);
        // new ItemStack(ore_fire, 1, WILDCARD) (its plain ore_fire sibling is the same input: setRecipe keeps the first)
        setRecipe("ore_fire", ores("ore_fire"), item("geontm:powder_fire"), 6);
        // hbm-space has no ore_nether_fire row (1.7's setRecipe(ModBlocks.ore_nether_fire, powder_fire x6))
        remove("geontm:shredder/ore_nether_fire");
        setRecipe(item("geospace:ore_gas_empty"), item("minecraft:gravel"), 1);
        setRecipe("ore_rare", ores("ore_rare"), item("geontm:powder_desh_mix"), 1); // every body's form (GEONTM's geontm:ore_rare row is Kerbin's)
        setRecipe(item("geospace:crystal_cleaned"), item("geospace:mineral_dust"), 4);
        setRecipe(item("geospace:laythe_coral_block"), item("geontm:powder_calcium"), 4);

        setRecipe("ore_mineral", ores("ore_mineral"), item("geospace:mineral_dust"), 1); // it was deserved

        setRecipe(item("geospace:bean_roast"), item("geospace:powder_coffee"), 1);

        // stone_resource LIMESTONE -> powder_calcium x4 is dead in 1.7 (LIMESTONE -> powder_limestone x4 was set earlier)
        setRecipe(item("geospace:stone_resource_calcium"), item("geontm:powder_calcium"), 6);
        setRecipe("ore_aluminium", ores("ore_aluminium"), item("geontm:chunk_ore_cryolite"), 2);
        setRecipe("ore_nickel", ores("ore_nickel"), item("geospace:chunk_ore_pentlandite"), 2);

        setRecipe(item("geospace:vinyl_log"), item("geospace:powder_rubber"), 4);
        setRecipe(item("geospace:pvc_log"), item("geospace:powder_pvc"), 4);
        setRecipe(item("geospace:vinyl_planks"), item("geospace:powder_rubber"), 1);
        setRecipe(item("geospace:pvc_planks"), item("geospace:powder_pvc"), 1);

        // the KEY_STONE / KEY_COBBLESTONE / KEY_SAND loops (after the log/plank/sapling loops), keeping 1.7's descriptive row ids
        setRecipe("stone", tag("c:stones"), item("minecraft:gravel"), 1);
        setRecipe("cobblestone", tag("c:cobblestones"), item("minecraft:gravel"), 1);
        setRecipe("sand", tag("c:sands"), item("geontm:dust"), 2);

        /* Shredding bobbleheads: hbm-space's own BobbleTypes, each type.scrap BOARD_BLANK (the others are GEONTM's rows) */
        for (String type : new String[] {"gwen", "juice", "jamesh_2", "mrkimkimora"}) {
            setRecipe(item("geospace:bobblehead_" + type), item("geontm:scrap_plastic_board_blank"), 1);
        }

        /* crystals */
        setRecipe(item("geospace:crystal_nickel"), item("geospace:powder_nickel"), 3);
        setRecipe(item("geospace:crystal_niobium"), item("geontm:powder_niobium"), 3);
        setRecipe(item("geospace:crystal_zinc"), item("geospace:powder_zinc"), 3);

        // SpaceRawOreRecipes: Fortune multiplies raw drops, so processing keeps 667/1000 of the whole ore result.
        for (var raw : new String[][] {{"nickel_pure", "geospace:chunk_ore_pentlandite"},
                {"zinc", "geospace:powder_zinc"}, {"australium", "geontm:powder_australium"},
                {"niobium", "geontm:powder_niobium"}, {"lanthanum", "geontm:powder_lanthanium"}}) {
            register("raw_materials_" + raw[0], new Row(Either.left(tag("c:raw_materials/" + raw[0])),
                    new ItemOut(item(raw[1]), 2), 0.667F));
        }
        setRecipe("ores_niobium", tag("c:ores/niobium"), item("geontm:powder_niobium"), 2);
        setRecipe("ores_lanthanum", tag("c:ores/lanthanum"), item("geontm:powder_lanthanium"), 2);

        /* 1.7 registerPost ingot/dust sweep for Space metals (GEONTM's rows stay NTM's). */
        for (var sweep : new String[][] {{"zinc", "geospace:powder_zinc"}, {"gallium", "geospace:powder_gallium"}}) {
            register("ingots_" + sweep[0],
                    new Row(Either.right(item("geospace:ingot_" + sweep[0])), new ItemOut(item(sweep[1]), 1)));
            register("dusts_" + sweep[0],
                    new Row(Either.right(item(sweep[1])), new ItemOut(item("geontm:dust"), 1)));
        }
    }

    /** hbm-space {@code ShredderRecipes.setRecipe(item, new ItemStack(out, count))}; the id is the input item. */
    private void setRecipe(Item in, Item out, int count) {
        var id = BuiltInRegistries.ITEM.getKey(in);
        register(id.getNamespace().equals("minecraft") ? "minecraft_" + id.getPath() : id.getPath(),
                new Row(Either.right(in), new ItemOut(out, count)));
    }

    /** {@code setRecipe} for a tag input (a wildcard ore or an ore-dictionary key loop). */
    private void setRecipe(String id, TagKey<Item> in, Item out, int count) {
        register(id, new Row(Either.left(in), new ItemOut(out, count)));
    }

    private static Item item(String id) {
        return BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow(() -> new IllegalStateException("no item " + id));
    }

    private static TagKey<Item> tag(String id) {
        return TagKey.create(Registries.ITEM, Ids.parse(id));
    }

    /** hbm-space {@code new ItemStack(ModBlocks.<ore>, 1, OreDictionary.WILDCARD_VALUE)}: every body's form. */
    private static TagKey<Item> ores(String ore) {
        return tag("geospace:ores/" + ore);
    }
}
