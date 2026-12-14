package fr.geoventure.geospace.recipes;

import fr.geoventure.geontm.util.CategoryTagSource;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.fork.neutron.NeutronActivation;
import fr.geoventure.geospace.recipes.data.SpaceHazards;
import fr.geoventure.geospace.recipes.tables.*;
import fr.geoventure.geocore.world.DataSource;
import fr.geoventure.geocore.world.RecipeSource;
import fr.geoventure.geocore.world.DataSources;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * NTM: Space's machine recipe rows, generated into {@code data/geospace/recipe/<table>/} at build time
 * ({@code :26.1-neoforge:runGenerateData}): its own tables, and its rows for GEONTM's (hbm-space's changes to them; the GEONTM
 * rows they replace are listed in {@code data/geospace/recipe_removals}). Each source transliterates hbm-space's recipe code.
 */
public final class SpaceDataSources implements DataSources {

    @Override
    public String namespace() {
        return "geospace";
    }

    @Override
    public List<DataSource<?>> sources() {
        List<DataSource<?>> sources = new ArrayList<>(List.of(
                // NTM: Space's own tables
                new AlkylationTable(),
                new AtmosphereTable(),
                new CryoDistillTable(),
                new VacuumCircuitTable(),
                // per-body bedrock ores (hbm-space CelestialBedrockOre) in GEONTM's tables
                new BedrockOreArcFurnaceTable(),
                new BedrockOreCentrifugeTable(),
                new BedrockOreCombinationTable(),
                new BedrockOreCrystallizerTable(),
                new BedrockOreElectrolyserMetalTable(),
                new BedrockOreShredderTable(),
                // hbm-space's changes to GEONTM's tables (the replaced GEONTM rows are in recipe_removals)
                new AssemblyMachineTable(),
                new ChemicalPlantTable(),
                new MixerTable(),
                new PurexTable(),
                new PlasmaForgeTable(),
                new OutgasserTable(),
                new CrucibleTable(),
                new PseudoFluidTable(),
                new BlastFurnaceTable(),
                new DiFurnaceTable(),
                new SILEXTable(),
                new ShredderTable(),
                new CrystallizerTable(),
                new CentrifugeTable(),
                new StorageDrumTable(),
                new ArcWelderTable(),
                new AnvilConstructionTable(),
                new AnvilSmithingTable(),
                new CrackingTable(),
                new LiquefactionTable(),
                new SawmillTable(),
                new PedestalTable(),
                new SolderingTable(),
                new ElectrolyserFluidTable(),
                new MaterialDistributionTable(),
                new PressTable(),
                new SolidificationTable(),
                new AnnihilatorTable(),
                new FractionTable(),
                new HydrotreatingTable(),
                new CokerTable(),
                new ReformingTable(),
                new CyclotronTable(),
                new GasCentrifugeTable(),
                new MagicTable(),
                new PyrolysisTable(),
                new RotaryFurnaceTable(),
                new VacuumDistillTable()));
        // data folders (fluid properties, data maps, item pools, removal lists, ...)
        sources.addAll(fr.geoventure.geospace.recipes.data.D5Sources.sources());
        sources.addAll(fr.geoventure.geospace.recipes.data.D4Sources.sources());
        // NTM: Space's items and blocks in GEONTM's category and convention tags; neutron is hbm-space's own hazard type
        sources.add(new CategoryTagSource(NtmSpace.MOD_ID, Map.of("neutron", NeutronActivation.NEUTRON), new SpaceHazards()));
        return sources;
    }
}
