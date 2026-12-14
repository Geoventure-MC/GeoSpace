package fr.geoventure.geospace.client;

import fr.geoventure.geontm.client.AutogenSprites;
import fr.geoventure.geontm.client.FluidSprites;
import fr.geoventure.geontm.client.model.ObjBlockModels;
import fr.geoventure.geospace.inventory.material.SpaceAlloyMaterials;
import fr.geoventure.geocore.render.Sprites;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.bedrock.BedrockOreClient;
import fr.geoventure.geospace.breathing.OxygenSync;
import fr.geoventure.geospace.client.render.DropPodRenderers;
import fr.geoventure.geospace.client.render.mob.SpaceMobRenderers;
import fr.geoventure.geospace.fork.client.ForkClient;
import fr.geoventure.geospace.tileentity.machine.StardarHeightmap;
import fr.geoventure.geospace.trait.TraitSync;
import fr.geoventure.geocore.client.BlockLayers;
import fr.geoventure.geocore.client.ItemModelProperties;
import fr.geoventure.geocore.client.Tints;
/** NTM: Space's client start-up, the same on every loader (each loader's client init calls it). */
public final class SpaceClient {

    private SpaceClient() {}

    public static void init() {
        ObjBlockModels.install();
        BlockLayers.install(NtmSpace.MOD_ID);
        Tints.install(NtmSpace.MOD_ID);
        MunSky.init();
        SkyWeatherClient.init();
        SkyShaderClient.init();
        SpaceClouds.init();
        OrbitClient.init();
        RocketClient.init();
        TransporterClient.init();
        BedrockOreClient.install();
        // the recoloured sprites of this mod's autogen shapes (geontm:items/plate_cast_stainless, plate_welded_iridium,
        // wire_fine_zinc ...): on NeoForge/Forge GEONTM's own call ran at GEONTM's construction, before these materials existed
        AutogenSprites.install();
        // This recipe-only form is outside iridium's autogen set; 1.7 draws the base art with its molten tint.
        var iridium = SpaceAlloyMaterials.IRIDIUM;
        Sprites.remap(Sprites.Atlas.ITEMS).texture("geontm:items/plate_welded")
               .tint(iridium.name, iridium.moltenColor).declare();
        Sprites.remap(Sprites.Atlas.ITEMS).texture("geontm:items/plate_cast")
               .tint(iridium.name, iridium.moltenColor).declare();
        // celestial body traits and the oxygen HUD (hbm-space perma-sync and ModEventHandlerRenderer)
        TraitSync.initClient();
        OxygenSync.initClient();
        OxygenHud.init();
        SpecialItemsClient.init();
        CelestialOreTooltip.init();
        // the RBMK pellets (and any other ntmspace item) select on GEONTM's geontm:model_state; below 26.1 that predicate is
        // installed per item namespace, so it must be extended to this one or they always draw their fallback
        ItemModelProperties.includeItems("geontm", "model_state", NtmSpace.MOD_ID);
        AirVentClient.init();
        AtmosphereMachinesClient.init();
        FloraClient.init();
        SpaceMobRenderers.init();
        MachinesClient.init();
        MachinesClientD.init();
        StructureClient.init();
        DropPodRenderers.init();
        DysonClient.init();
        WarClient.init();
        ThatmoSky.init();
        StardarLayers.init();
        StardarHeightmap.initClient();
        LeftoverClient.init();
        SpaceNames.init();
        ForkClient.init();
        // the droplet sprites of NTM: Space's fluids (geospace:items/fluid_icon_<key>), before the first resource load
        FluidSprites.install(NtmSpace.MOD_ID);
    }
}
