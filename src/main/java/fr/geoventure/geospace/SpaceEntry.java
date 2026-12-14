package fr.geoventure.geospace;

import fr.geoventure.geospace.block.SpaceMachineFan;
import fr.geoventure.geospace.block.fluid.SpaceSchrabidicBlock;
import fr.geoventure.geospace.block.generic.BlockSpacePlushie;
import fr.geoventure.geospace.config.SpaceConfig;
import fr.geoventure.geospace.tileentity.machine.TileEntityRadiator;
import fr.geoventure.geontm.config.MachineDynConfig;
import fr.geoventure.geospace.fluid.SpaceFluidPropertyData;
import fr.geoventure.geospace.fork.ForkBaseChanges;
import fr.geoventure.geospace.fork.SpaceImpactDirt;
import fr.geoventure.geospace.fork.SpaceImpactEffects;
import fr.geoventure.geospace.fork.SpacePedestalConditions;
import fr.geoventure.geospace.fork.SpaceOilDetector;
import fr.geoventure.geospace.fork.V1ArmorEffects;
import fr.geoventure.geospace.recipe.SteelScrapsRecipe;
import fr.geoventure.geospace.registry.SpaceCreativeOrder;
import fr.geoventure.geospace.registry.SpaceDashSounds;
import fr.geoventure.geospace.registry.SpaceParticles;
import fr.geoventure.geospace.satellite.SpaceSatellites;
import fr.geoventure.geospace.tileentity.machine.StardarHeightmap;
import fr.geoventure.geospace.world.OverworldFlora;
import fr.geoventure.geospace.world.OverworldFloraData;
import fr.geoventure.geospace.world.SpaceFishing;
import fr.geoventure.geospace.world.SpaceNetherPortals;
import fr.geoventure.geospace.world.TektoTreeData;
import fr.geoventure.geospace.world.TektoTrees;
import fr.geoventure.geospace.fluid.SpaceWorldFluids;
import fr.geoventure.geospace.fork.ForkTweaks;
import fr.geoventure.geontm.capability.ForeignFluids;
import fr.geoventure.geontm.capability.ForeignItems;
import fr.geoventure.geocore.platform.ModEntry;
import fr.geoventure.geocore.registry.Substitutions;
import fr.geoventure.geocore.world.BiomeFeatures;
import fr.geoventure.geocore.world.Weathers;
import fr.geoventure.geospace.weather.DustStorm;

/**
 * NTM: Space's common start-up in GeoCore's three phases: the Fabric {@code geocore:entry}, and what the NeoForge
 * and Forge {@code @Mod} classes start. It is the same path GEONTM's own {@code GeoNtmEntry} takes.
 */
public final class SpaceEntry implements ModEntry {

    @Override
    public void substitute() {
        ForkTweaks.substituteFoods();
        Substitutions.block(NtmSpace.MOD_ID, "geontm:plushie", BlockSpacePlushie.Base::new);
        Substitutions.block(NtmSpace.MOD_ID, "geontm:impact_dirt", SpaceImpactDirt::new);
        SpaceSchrabidicBlock.substitute();
        SpaceSatellites.substitute();
        // hbm-space's fan is sealable-aware (IBlockSealable); same id, GEONTM's own registration properties
        Substitutions.block(NtmSpace.MOD_ID, "geontm:fan", SpaceMachineFan::new);
        // hbm-space's LPW-2 is an orbital-station engine: its block and block entity type, GEONTM's renderer (animationTime)
        fr.geoventure.geospace.block.station.SpaceMachineLPW2.substitute();
        // hbm-space's damageable Leviathan turbine and powered condenser (fork content: blown open / structure wrecks, blowtorch repair)
        fr.geoventure.geospace.fork.machine.SpaceMachineChungus.substitute();
        fr.geoventure.geospace.fork.machine.SpaceMachineCondenserPowered.substitute();
        // hbm-space's oil detector finds every body's oil, gas, brine and bedrock oil and names the reserve (fork content)
        Substitutions.item(NtmSpace.MOD_ID, "geontm:oil_detector", SpaceOilDetector::new);
    }

    @Override
    public void declare() {
        NtmSpace.LOG.info("NTM: Space declaring its content");
        ForeignFluids.registerMachines(NtmSpace.MOD_ID);
        ForeignItems.registerContents(NtmSpace.MOD_ID);
        SpaceConfig.load();
        SpacePedestalConditions.init();
        MachineDynConfig.register(TileEntityRadiator.CONFIG);
        SpaceFluidPropertyData.init();
        fr.geoventure.geospace.fluid.SpaceFluids.init();
        SpaceWorldFluids.init();
        fr.geoventure.geospace.registry.SpaceBlocks.init();
        fr.geoventure.geospace.registry.DunaBlocks.init();
        fr.geoventure.geospace.registry.PlanetTerrainBlocks.init();
        fr.geoventure.geospace.registry.LaytheTektoBlocks.init();
        fr.geoventure.geospace.registry.FloraBlocks.init();
        TektoTrees.init();
        TektoTreeData.init();
        fr.geoventure.geospace.registry.BodyOreBlocks.init();
        fr.geoventure.geospace.registry.PopulateBlocks.init();
        fr.geoventure.geospace.registry.SpaceFluidBlocks.init();
        // planet structures: their blocks/items, NBT spawns and structure types (meteor dungeons, bases, tomb, spaceship)
        fr.geoventure.geospace.registry.StructureBlocks.init();
        fr.geoventure.geospace.world.structure.SpaceStructureTypes.init();
        fr.geoventure.geospace.command.StructureCommands.init();
        fr.geoventure.geospace.world.SpaceDimensions.init();
        // hbm-space's "The Martian" world type: players start on Duna (GeoCore WorldTypes + first join)
        fr.geoventure.geospace.world.MartianWorld.init();
        fr.geoventure.geospace.command.SpaceTimeCommand.init();
        fr.geoventure.geospace.registry.StationBlocks.init();
        fr.geoventure.geospace.registry.TransporterBlocks.init();
        fr.geoventure.geospace.registry.StationSounds.init();
        SpaceParticles.init();
        SpaceDashSounds.init();
        fr.geoventure.geospace.rocket.RocketContent.init();
        fr.geoventure.geospace.orbit.Orbit.init();
        fr.geoventure.geospace.command.StationCommands.init();
        fr.geoventure.geospace.command.SpaceCommands.init();
        fr.geoventure.geospace.command.DunaIkeDresCommands.init();
        fr.geoventure.geospace.command.PlanetCommands.init();
        fr.geoventure.geospace.command.LaytheTektoThatmoCommands.init();
        fr.geoventure.geospace.command.AtmosphereCommands.init();
        fr.geoventure.geospace.command.CloudCommands.init();
        // celestial body traits, sealed rooms and breathing (before SpaceEnvironment, which registers their hooks)
        fr.geoventure.geospace.registry.AtmosphereContent.init();
        // atmosphere machines: tower, compressor, emitter, CO2 scrubber, editor; the atmospheric chemistry table
        fr.geoventure.geospace.registry.AtmosphereMachines.init();
        fr.geoventure.geospace.registry.SpaceMobs.init();
        // progression machines (cryo distill ... troll disturber), their items and recipe tables
        fr.geoventure.geospace.registry.SpaceItems.init();
        fr.geoventure.geospace.registry.SpaceMachineItems.init();
        // hbm-space special items: armour modules, tools, records, RTG/RBMK/Watz fuels (recipe-change family)
        fr.geoventure.geospace.registry.SpaceSpecialItems.init();
        // hbm-space's extra short-lived waste classes (americium-241, berkelium-247, curium-244/245)
        fr.geoventure.geospace.registry.SpaceWasteItems.init();
        // hbm-space non-space fork content: nitan/flashbang/slippery, NITAN flask, Bobmazon offer, [BOMBPL] log
        fr.geoventure.geospace.fork.ForkContent.init();
        fr.geoventure.geospace.registry.SpaceMachines.init();
        fr.geoventure.geospace.registry.SpaceMachinesB.init();
        fr.geoventure.geospace.registry.SpaceMachinesC.init();
        fr.geoventure.geospace.registry.SpaceMachinesD.init();
        StardarHeightmap.init();
        fr.geoventure.geospace.registry.DropPodContent.init();
        // war between bodies and invasions (war controller, siege craft, invasion spawns/kills, railgun firing/sky sync)
        fr.geoventure.geospace.registry.WarContent.init();
        // per-body bedrock ores (hbm-space CelestialBedrockOre) and satellites across the bodies
        fr.geoventure.geospace.registry.BedrockOreItems.init();
        fr.geoventure.geospace.satellite.SpaceSatellites.init();
        // the Dyson swarm: spinlauncher, receiver, converters, swarm members
        fr.geoventure.geospace.registry.DysonContent.init();
        // leftovers: orrery, fence gate, oil barrel, algae film, vocaloid plushies, wild flowers; StarDar computer; JEI tables
        fr.geoventure.geospace.registry.LeftoverContent.init();
        OverworldFlora.init();
        OverworldFloraData.init();
        SteelScrapsRecipe.init();
        SpaceCreativeOrder.init();
        fr.geoventure.geospace.registry.SpaceCreativeTab.init();
        fr.geoventure.geospace.trait.TraitSync.init();
        V1ArmorEffects.init();
        fr.geoventure.geospace.breathing.OxygenSync.init();
        fr.geoventure.geospace.atmosphere.AtmosphereHandler.init();
        // after the atmosphere: 1.7 lit no portal from fire it had already snuffed for want of oxygen
        SpaceNetherPortals.init();
        fr.geoventure.geospace.world.SpaceEnvironment.init();
        fr.geoventure.geospace.world.SpaceSkies.init();
        // the bodies' weather on their levels, Duna's dust storms, satellites and stations in the sky
        fr.geoventure.geospace.registry.SkyWeatherContent.init();
        // the shader sky layers' nuke shocks (CelestialNukeShockHandler) and their test commands
        fr.geoventure.geospace.world.NukeShocks.init();
        fr.geoventure.geospace.command.SkyTraitCommands.init();
        BiomeFeatures.install();
    }

    @Override
    public void registered() {
        NtmSpace.LOG.info("NTM: Space registered");
        SpaceFishing.init();
        Weathers.SLEPT_THROUGH.register(DustStorm::sleptThrough);
        ForkBaseChanges.registered();
        SpaceImpactEffects.init();
        // furnace fuels on Fabric and Forge (NeoForge: the authored neoforge:furnace_fuels data map)
        fr.geoventure.geocore.registry.Fuels.register(fr.geoventure.geospace.registry.FloraBlocks.burnTimes());
    }
}
