package fr.geoventure.geospace.recipes.tables;

import static fr.geoventure.geontm.inventory.OreDictManager.STEEL;

import fr.geoventure.geontm.inventory.material.NTMMaterial;
import fr.geoventure.geontm.inventory.recipes.BlastFurnaceRecipesNT;
import fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe;
import fr.geoventure.geontm.inventory.recipes.loader.GenericTableSource;
import fr.geoventure.geospace.inventory.material.SpaceOreMaterials;
import fr.geoventure.geospace.registry.SpaceItems;
import net.minecraft.world.item.ItemStack;

/**
 * hbm-space {@code BlastFurnaceRecipesNT.registerDefaults}: {@code blast.stainless}, which hbm-space registers last of 1.7's
 * rows; it takes the order of the row it follows ({@code blast.firebrickLimestone}),
 * looked up from GEONTM's loaded table. Replaces the former {@code gen_recipe_changes_metal.py}'s blast furnace row.
 */
public final class BlastFurnaceTable extends GenericTableSource<GenericRecipe> {

    // hbm-space OreDictManager's NI: Space's pure-nickel material (nickel_pure tags).

    public BlastFurnaceTable() {
        super(BlastFurnaceRecipesNT.INSTANCE);
    }

    @Override
    protected void registerDefaults() {
        // the only place not corrupted by capitalism
        GenericRecipe stainless = new GenericRecipe("blast.stainless").setDuration(400)
                .inputItems(STEEL.ingot(), SpaceOreMaterials.NICKEL.ingot())
                .outputItems(new ItemStack(SpaceItems.INGOT_STAINLESS.get(), 2));
        stainless.order = orderOf("geontm:blast_furnace/firebricklimestone");
        this.register(stainless);
    }

    /** The row carries the order of the GEONTM row it follows. */
    @Override
    protected boolean ordered() {
        return false;
    }
}
