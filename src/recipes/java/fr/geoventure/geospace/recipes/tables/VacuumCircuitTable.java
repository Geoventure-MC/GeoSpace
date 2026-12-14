package fr.geoventure.geospace.recipes.tables;

import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.ComparableStack;
import fr.geoventure.geontm.inventory.recipes.loader.GenericTableSource;
import fr.geoventure.geontm.items.ItemEnums.EnumCircuitType;
import fr.geoventure.geontm.items.ModIntermediateItems;
import fr.geoventure.geospace.recipe.VacuumCircuitRecipes;
import fr.geoventure.geospace.recipe.VacuumCircuitRecipes.VacuumCircuitRecipe;
import fr.geoventure.geospace.registry.SpaceMachineItems;
import java.util.Locale;
import net.minecraft.world.item.ItemStack;

/**
 * hbm-space {@code VacuumCircuitRecipes.registerDefaults}: one row per {@code recipes.add(new VacuumCircuitRecipe(output,
 * duration, consumption, wafer, pcb))}, in registration order, named {@code vacuum.<output circuit type>}:
 * {@code input_items} is the wafers followed by the PCB ingredients and {@code wafers} says how many are wafers, as
 * {@link VacuumCircuitRecipes} reads it. hbm-space's circuit types are NTM: Space's ({@link SpaceMachineItems}). Replaces
 * the authored rows of {@code data/geospace/recipe/vacuum_circuit/}.
 */
public final class VacuumCircuitTable extends GenericTableSource<VacuumCircuitRecipe> {

    public VacuumCircuitTable() {
        super(VacuumCircuitRecipes.INSTANCE);
    }

    @Override
    protected void registerDefaults() {

        //t0 you can go to the mun when you got all the shit. :)
        add("PROCESST1", 200, 250,
                new AStack[] {
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CHIP), 8)},
                new AStack[] {
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.PCB), 2),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CAPACITOR), 4)}
        );

        add("PROCESST2", 400, 1_000,
                new AStack[] {
                        new ComparableStack(SpaceMachineItems.circuit("GASCHIP"), 16)},
                new AStack[] {
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.BASIC), 4),
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.CAPACITOR), 32)}
        );

        add("PROCESST3", 800, 25_000,
                new AStack[] {
                        new ComparableStack(SpaceMachineItems.circuit("GASCHIP"), 48),
                        new ComparableStack(SpaceMachineItems.circuit("HFCHIP"), 16)},
                new AStack[] {
                        new ComparableStack(ModIntermediateItems.circuit(EnumCircuitType.ADVANCED), 8),
                        new ComparableStack(SpaceMachineItems.circuit("CAPACITOR_LANTHANIUM"), 64)}
        );
    }

    /**
     * 1.7 {@code recipes.add(new VacuumCircuitRecipe(new ItemStack(ModItems.circuit, 1, EnumCircuitType.X.ordinal()),
     * duration, consumption, wafer, pcb))}, the output given by its circuit type {@code X}.
     */
    private void add(String output, int duration, long consumption, AStack[] wafer, AStack[] pcb) {
        var recipe = new VacuumCircuitRecipe("vacuum." + output.toLowerCase(Locale.ROOT));
        recipe.inputItems(wafer).setPcb(pcb);
        recipe.setup(duration, consumption)
                .outputItems(new ItemStack(SpaceMachineItems.circuit(output), 1));
        register(recipe);
    }
}
