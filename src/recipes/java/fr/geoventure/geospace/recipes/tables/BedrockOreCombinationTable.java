package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.fluid.FluidStack;
import fr.geoventure.geontm.inventory.fluid.Fluids;
import fr.geoventure.geontm.inventory.recipes.CombinationRecipes;
import fr.geoventure.geontm.inventory.recipes.CombinationRecipes.Row;
import fr.geoventure.geontm.inventory.recipes.loader.ItemSpec;
import fr.geoventure.geontm.items.ModBedrockOreItems;
import fr.geoventure.geontm.items.special.BedrockOreType;
import fr.geoventure.geontm.items.special.ItemBedrockOreGraded.Grade;
import fr.geoventure.geospace.bedrock.CelestialBedrockOre;
import fr.geoventure.geocore.world.RecipeSource;
import java.util.Optional;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

/**
 * hbm-space {@code CombinationRecipes.registerDefaults}: the {@code CelestialBedrockOre.getAllTypes()} roasting loop
 * (its {@code ItemBedrockOreNew} grades are NTM: Space's {@code bedrock_ore_<grade>_<body>_<suffix>} items). The rows go
 * after GEONTM's ({@code order} left at its default); GEONTM's own bedrock rows are removed by
 * {@code recipe_removals/bedrock_ore.json}.
 */
public final class BedrockOreCombinationTable extends RecipeSource<Row> {

    public BedrockOreCombinationTable() {
        super(CombinationRecipes.TABLE.table);
    }

    @Override
    protected void registerDefaults() {
        for (BedrockOreType type : CelestialBedrockOre.getAllTypes()) {
            put(in(Grade.BASE, type), new Pair(ModBedrockOreItems.make(Grade.BASE_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50)));
            put(in(Grade.PRIMARY, type), new Pair(ModBedrockOreItems.make(Grade.PRIMARY_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50)));
            put(in(Grade.SULFURIC_BYPRODUCT, type), new Pair(ModBedrockOreItems.make(Grade.SULFURIC_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50)));
            put(in(Grade.SOLVENT_BYPRODUCT, type), new Pair(ModBedrockOreItems.make(Grade.SOLVENT_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50)));
            put(in(Grade.RAD_BYPRODUCT, type), new Pair(ModBedrockOreItems.make(Grade.RAD_ROASTED, type), new FluidStack(Fluids.VITRIOL, 50)));
        }
    }

    private static ComparableStack in(Grade grade, BedrockOreType type) {
        return new ComparableStack(ModBedrockOreItems.get(grade, type));
    }

    private record Pair(ItemStack item, FluidStack fluid) {}

    /** hbm-space {@code recipes.put(input, output)}; the id is the input item's path. */
    private void put(ComparableStack input, Pair output) {
        register(BuiltInRegistries.ITEM.getKey(input.item).getPath(), new Row(input,
                Optional.ofNullable(output.item()).map(stack -> ItemSpec.of(stack).getOrThrow()),
                Optional.ofNullable(output.fluid()), orderAfterBase(Row::order)));
    }
}
