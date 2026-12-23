package fr.geoventure.geospace.registry;

import fr.geoventure.geospace.item.ItemMineralClump;
import fr.geoventure.geospace.bedrock.CelestialBedrockOre;
import fr.geoventure.geontm.items.special.ItemBedrockOreGraded.Grade;
import java.util.Locale;
import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.creativetabs.ModTabs;
import fr.geoventure.geontm.items.ModAbilityToolItems;
import fr.geoventure.geontm.items.ModMeleeKitItems;
import fr.geoventure.geospace.rocket.DriveBody;
import fr.geoventure.geospace.block.BlockBodyOre.Body;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.registry.Tabs;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;

/** Space's additions to the 1.7 registration-order creative lists. */
public final class SpaceCreativeOrder {
    private SpaceCreativeOrder() {}
    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        // 1.7 tabCombat order: big sword, butter sword, schrabidium sword, consecutive in vanilla combat.
        // One listener keeps the cross-mod order exact; handles resolve when the tab builds.
        Tabs.modifyEntries(CreativeModeTabs.COMBAT, entries -> {
            entries.accept(new ItemStack(ModMeleeKitItems.big_sword.get()));
            entries.accept(new ItemStack(SpaceSpecialItems.BUTTER_SWORD.get()));
            entries.accept(new ItemStack(ModAbilityToolItems.schrabidium_sword.get()));
        });
        // 1.7 vanilla spawn-egg tab: Space's eggs ride before their GEONTM anchors (upstream VanillaCreativeSpace).
        insertEggs("geontm:entity_mob_nuclear_creeper_spawn_egg", "geospace:entity_meme_ufo_spawn_egg",
                "geospace:entity_war_behemoth_spawn_egg", "geospace:entity_tankbot_spawn_egg",
                "geospace:entity_bfa_spawn_egg");
        // 1.7 decorations tab: the crop blocks ride vanilla's Natural tab in 1.7 order.
        Tabs.modifyEntries(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.of("minecraft", "natural_blocks")),
                entries -> {
                    for (var crop : List.of(FloraBlocks.CROP_STRAWBERRY, FloraBlocks.CROP_MINT, FloraBlocks.CROP_PARAFFIN,
                            FloraBlocks.CROP_COFFEE, FloraBlocks.CROP_TEA)) entries.accept(new ItemStack(crop.get().asItem()));
                });
        insertEggs("geontm:entity_mob_hunter_chopper_spawn_egg", "geospace:entity_mob_flesh_creeper_spawn_egg");
        insertEggs("geontm:entity_fbi_spawn_egg", "geospace:entity_moon_cow_spawn_egg",
                "geospace:entity_scutterfish_spawn_egg", "geospace:entity_scuttlecrab_spawn_egg",
                "geospace:entity_depthsquid_spawn_egg", "geospace:entity_scrapfish_spawn_egg",
                "geospace:entity_siftereel_spawn_egg", "geospace:entity_micro_ufo_spawn_egg");
        // ModBlocks:3750-3756 and ModItems:6138-6139.
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_deuterium_tower", "geospace:machine_atmo_tower", "geospace:machine_atmo_vent");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_intake", "geospace:machine_atmo_emitter");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:plastic_bag", "geospace:atmosphere_scanner");
        // Armor modules and mineral forms retain their declared registration neighbours.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:medal_liquidator", "geospace:v1");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:armor_battery_mk3", "geospace:flippers", "geospace:heavy_boots");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:coke_petroleum", "geospace:powder_coke_coal",
                "geospace:powder_coke_lignite", "geospace:powder_coke_petroleum");
        var clumps = new ArrayList<String>();
        for (var kind : ItemMineralClump.Clump.values())
            clumps.add("geospace:mineral_fragment_" + kind.name().toLowerCase(Locale.ROOT));
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:mineral_dust", clumps.toArray(String[]::new));

        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:chlorine_pinwheel", "geospace:oxy_pinwheel");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_capacitor_copper", "geospace:capacitor_complex");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_soldering_station", "geospace:machine_vacuum_circuit");
        // ModBlocks:3556, 3748, 3789-3793, 4016-4028: machines stay beside their authored predecessors.
        // IndustryBlocksSpace's progression machines retain their relative registration order.
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geospace:machine_drive_processor", "geospace:machine_alkylation");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geospace:machine_milk_reformer", "geospace:machine_cryo_distill");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_combustion_engine", "geospace:dish_control");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geospace:machine_xenon_thruster", "geospace:machine_magma");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geospace:algae_film", "geospace:hydrobay");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_catalytic_reformer", "geospace:machine_milk_reformer");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_hephaestus", "geospace:machine_solar");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_condenser_powered", "geospace:machine_radiator");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:machine_lpw2", "geospace:machine_htr3", "geospace:machine_htrf4neo",
                "geospace:machine_xenon_thruster");
        // The first machine-tab item follows the station, Dyson and orrery block registrations; GEONTM lists the drone.
        ModTabs.insertBefore(GeoNtmTab.MACHINES, "geontm:drone_patrol", "geospace:atmosphere_editor", "geospace:transporter_rocket",
                "geospace:orbital_station_port", "geospace:orbital_station_launcher", "geospace:orbital_station_computer",
                "geospace:propulsion_creative", "geospace:dyson_launcher", "geospace:dyson_receiver",
                "geospace:dyson_converter_tu", "geospace:dyson_converter_he", "geospace:dyson_converter_anatmogenesis",
                "geospace:orrery");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:radar_screen", "geospace:gas_dock");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:inf_water_mk2", "geospace:transporter_linker");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:block_niter", "geospace:block_nickel");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:block_steel", "geospace:block_osmiridium");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:fallout", "geospace:salted_fallout");
        ModTabs.insertAfter(GeoNtmTab.BOMBS, "geontm:det_nuke", "geospace:det_salt");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:door_bunker", "geospace:fence_gate");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:pellet_rtg_americium", "geospace:pellet_rtg_berkelium");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:pellet_rtg_lead", "geospace:pellet_rtg_cf251",
                "geospace:pellet_rtg_cf252");
        ModTabs.insertBefore(GeoNtmTab.CONTROL, "geontm:rbmk_fuel_ueu", "geontm:laser_crystal_co2",
                "geontm:laser_crystal_bismuth", "geontm:laser_crystal_cmb", "geontm:laser_crystal_bale",
                "geontm:laser_crystal_digamma");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:laser_crystal_cmb", "geospace:laser_crystal_iron");

        // ModItems:6202-6343: the rocket parts extend GEONTM's missile families in registration order.
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:mp_thruster_10_solid", "geospace:mp_thruster_10_hydrazine");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:mp_thruster_20_kerosene_triple", "geospace:mp_thruster_20_methalox",
                "geospace:mp_thruster_20_methalox_dual", "geospace:mp_thruster_20_methalox_triple",
                "geospace:mp_thruster_20_hydrogen", "geospace:mp_thruster_20_hydrogen_dual", "geospace:mp_thruster_20_hydrogen_triple");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:mp_thruster_20_solid_multier", "geospace:mp_thruster_20_hydrazine");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:mp_fuselage_10_solid", "geospace:mp_fuselage_10_hydrazine");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:mp_c_5", "geospace:rp_f_20_12", "geospace:rp_f_20_6",
                "geospace:rp_f_20_3", "geospace:rp_f_20_1", "geospace:mp_fuselage_20_hydrazine",
                "geospace:rp_l_20", "geospace:rp_c_20", "geospace:rp_sc_20", "geospace:rp_pod_20");
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:soyuz_capsule", "geospace:combat_drop");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:part_grip_pvc", "geospace:hard_drive");
        var drives = new ArrayList<String>();
        for (var body : DriveBody.values()) drives.add("geospace:hard_drive_full_" + body.key());
        drives.add("geontm:pellet_rtg_radium");
        ModTabs.insertFirst(GeoNtmTab.CONTROL, drives.toArray(String[]::new));

        // EnumPlushie/EnumBobble insertions and the corresponding getSubBlocks order.
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:plushie_hundun", "geospace:plushie_teto", "geospace:plushie_miku", "geospace:plushie_neru");
        ModTabs.insertBefore(GeoNtmTab.BLOCKS, "geontm:bobblehead_microwave", "geontm:bobblehead_peep");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:bobblehead_cirno", "geospace:bobblehead_gwen", "geospace:bobblehead_juice", "geospace:bobblehead_jamesh_2");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:bobblehead_mellow", "geospace:bobblehead_mrkimkimora");

        // ModBlocks:3244-3300: wild flora and planetary terrain extend the existing block runs.
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:plant_flower_cd1", "geospace:plant_flower_strawberry", "geospace:plant_flower_mint");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:plant_tall_cd4", "geospace:plant_tall_laythe", "geospace:laythe_kelp",
                "geospace:laythe_seagrass", "geospace:laythe_glowgrass", "geospace:laythe_coral", "geospace:laythe_coral_brain",
                "geospace:laythe_coral_bubble", "geospace:laythe_coral_fire", "geospace:laythe_coral_horn",
                "geospace:laythe_coral_block", "geospace:laythe_coral_block_brain", "geospace:laythe_coral_block_bubble",
                "geospace:laythe_coral_block_fire", "geospace:laythe_coral_block_horn");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:plant_dead_fern", "geospace:rubber_plant", "geospace:rubber_plant_fern", "geospace:rubber_plant_shrub");
        // 1.7 block tab: reeds follow the rubber run; the first dead plant follows the coral blocks.
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geospace:rubber_plant_shrub", "geontm:plant_reeds");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geospace:laythe_coral_block_horn", "geontm:plant_dead_generic");
        // ModBlocks:2745-2756: body ore displays precede or extend their existing host entries.
        ModTabs.remove(GeoNtmTab.RESOURCES, "geontm:ore_uranium");
        ModTabs.remove(GeoNtmTab.RESOURCES, "geontm:ore_uranium_scorched");
        ModTabs.addStacksTo(GeoNtmTab.BLOCKS, () -> List.of(stack("geontm:ore_uranium"), stack("geontm:ore_uranium_scorched")));
        ModTabs.insertBefore(GeoNtmTab.BLOCKS, "geontm:waste_earth", "geontm:ore_uranium", "geontm:ore_uranium_scorched");
        var earlyOres = new ArrayList<String>();
        for (var path : List.of("ore_iron", "ore_gold", "ore_redstone", "ore_lapis", "ore_emerald", "ore_quartz", "ore_diamond"))
            earlyOres.addAll(bodyFamily(path));
        ModTabs.insertBefore(GeoNtmTab.BLOCKS, "geontm:ore_uranium", earlyOres.toArray(String[]::new));
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:ore_uranium", bodyFamily("ore_uranium").toArray(String[]::new));
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:ore_uranium_scorched", bodyFamily("ore_plutonium").toArray(String[]::new));
        // 1.7 tabBlocks: the sellafite set runs slaked, diamond ore, bedrock, emerald ore, after the astroturf.
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geospace:astroturf", "geontm:sellafield_slaked", "geontm:ore_sellafield_diamond",
                "geontm:sellafield_bedrock", "geontm:ore_sellafield_emerald");
        // Space uses 1.7's block tab for moon turf; the base mod's resource split remains its own declaration.
        ModTabs.remove(GeoNtmTab.RESOURCES, "geontm:moon_turf");
        ModTabs.addStacksTo(GeoNtmTab.BLOCKS, () -> List.of(stack("geontm:moon_turf")));
        ModTabs.insertBefore(GeoNtmTab.BLOCKS, "geontm:waste_earth", "geontm:moon_turf");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:moon_turf", "geospace:moon_rock", "geospace:sapling_vinyl", "geospace:sapling_pvc",
                "geospace:duna_sands", "geospace:duna_cobble", "geospace:duna_rock", "geospace:dry_ice", "geospace:ferric_clay",
                "geospace:eve_silt", "geospace:eve_rock", "geospace:laythe_silt", "geospace:laythe_root", "geospace:ike_regolith",
                "geospace:ike_stone", "geospace:dres_rock", "geospace:moho_regolith", "geospace:moho_stone",
                "geospace:minmus_regolith", "geospace:minmus_stone", "geospace:minmus_smooth");
        ModTabs.insertAfter(GeoNtmTab.BLOCKS, "geontm:impact_dirt", "geospace:tumor", "geospace:primed_log", "geospace:eu_log",
                "geospace:bf_log", "geospace:lattice_log", "geospace:pvc_log", "geospace:rubber_leaves", "geospace:rubber_grass",
                "geospace:rubber_silt", "geospace:rubber_tall", "geospace:rubber_tall_bush", "geospace:rubber_tall_flower",
                "geospace:rubber_farmland", "geospace:vinyl_sand", "geospace:vinyl_vine", "geospace:vinyl_log",
                "geospace:pet_leaves", "geospace:astroturf");

        // ModItems:5752, 6649-6653, 7177: charge variants and the remaining item anchors.
        ModTabs.displayStacks(GeoNtmTab.CONTROL, SpaceMobs.CORE_ANGEL, () -> SpaceMobs.CORE_ANGEL.get().creativeStacks());
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:cube_power", "geospace:core_angel");
        // port: geontm-space hides the anti-satellite pair (it has no icon there); it is listed after the modules as in GEONTM.
        // 1.7 ModItems: the two science modules, the ID chip, then the satellites in registration order.
        ModTabs.insertAfter(GeoNtmTab.MISSILES, "geontm:satellite_science_assembler", "geontm:satellite_science_sensor",
                "geontm:satellite_asat", "geontm:satellite_asat_ammo", "geontm:sat_chip",
                "geontm:satellite_spy", "geontm:satellite_scanner", "geontm:satellite_radar",
                "geontm:satellite_death_ray", "geontm:satellite_relay", "geontm:satellite_xenium_resonator",
                "geontm:satellite_miner_astro", "geontm:satellite_miner_lunar", "geontm:sat_gerald",
                "geontm:satellite_precision_laser", "geontm:satellite_detector", "geontm:satellite_ray_scan",
                "geontm:satellite_science", "geospace:sat_dyson_relay", "geontm:sat_coord", "geontm:sat_designator",
                "geontm:sat_relay");
        // 1.7 ModBlocks:3338/3398: the antimatter bomb precedes fstbmb, the oil barrel follows vitrified.
        ModTabs.insertBefore(GeoNtmTab.BOMBS, "geontm:nuke_fstbmb", "geospace:nuke_antimatter");
        ModTabs.insertAfter(GeoNtmTab.BOMBS, "geontm:vitrified_barrel", "geospace:oil_barrel");
        // 1.7 ModItems:6109: the angel spawner follows the duck in consumables (the duck lists on weapons).
        ModTabs.addStacksTo(GeoNtmTab.CONSUMABLES, () -> List.of(stack("geontm:spawn_duck")));
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:spawn_duck", "geospace:spawn_angel");
        // 1.7 ModBlocks registers gas, vent and scrubber before algae.
        ModTabs.insertBefore(GeoNtmTab.MACHINES, "geospace:algae_film", "geontm:gas_explosive");
        ModTabs.insertAfter(GeoNtmTab.MACHINES, "geontm:gas_explosive", "geospace:air_vent", "geospace:air_scrubber");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:crystal_charred", "geospace:swarm_member");
        // Zinc's wire and iridium's plates take their 1.7 slots among GEONTM's autogen shapes.
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:wire_fine_zirconium", "geospace:wire_fine_zinc");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:plate_cast_osmiridium", "geospace:plate_cast_iridium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:plate_welded_osmiridium", "geospace:plate_welded_iridium");
        // 1.7 Mats file order: Space's bedrock fragments (and the base fragments Space gives the shape late)
        // slot after their 1.7 predecessor; GEONTM's own fragments already stand in 1.7 order.
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_redstone", "geospace:bedrock_ore_fragment_glowstone");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_uranium", "geospace:bedrock_ore_fragment_u233");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_u233", "geospace:bedrock_ore_fragment_u235");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_thorium", "geospace:bedrock_ore_fragment_plutonium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_plutonium", "geospace:bedrock_ore_fragment_pu239");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_pu239", "geospace:bedrock_ore_fragment_neptunium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_ra226", "geospace:bedrock_ore_fragment_co60");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_co60", "geospace:bedrock_ore_fragment_au198");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_au198", "geospace:bedrock_ore_fragment_pb209");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_pb209", "geospace:bedrock_ore_fragment_schrabidium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_schrabidium", "geospace:bedrock_ore_fragment_solinium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_solinium", "geospace:bedrock_ore_fragment_gh336");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_gh336", "geospace:bedrock_ore_fragment_australium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_australium", "geospace:bedrock_ore_fragment_tasmanite");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_tasmanite", "geospace:bedrock_ore_fragment_ayerite");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_bismuth", "geospace:bedrock_ore_fragment_arsenic");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_cobalt", "geospace:bedrock_ore_fragment_lapis");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_red_phosphorus", "geospace:bedrock_ore_fragment_white_phosphorus");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_cinnabar", "geospace:bedrock_ore_fragment_cadmium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_asbestos", "geospace:bedrock_ore_fragment_quartz");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_quartz", "geospace:bedrock_ore_fragment_nickel_pure");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_nickel_pure", "geospace:bedrock_ore_fragment_gallium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_gallium", "geospace:bedrock_ore_fragment_zinc");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_zinc", "geospace:bedrock_ore_fragment_bromine");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_bromine", "geospace:bedrock_ore_fragment_iodine");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_iodine", "geospace:bedrock_ore_fragment_hafnium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_hafnium", "geospace:bedrock_ore_fragment_semtex");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_semtex", "geontm:bedrock_ore_fragment_rare");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_rare", "geospace:bedrock_ore_fragment_polymer");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_polymer", "geospace:bedrock_ore_fragment_rubber");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_rubber", "geospace:bedrock_ore_fragment_pvc");
        // 1.7 ModItems registration order: every named Space part rides its 1.7 predecessor, and the
        // predecessors chain in 1.7 order (upstream PartsItemsSpace static block, hbmspace: -> geospace:).
        // Each rule carries its cluster plus the next link, so the whole run lands as one 1.7-ordered block.
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_am_mix", "geospace:ingot_cm242", "geospace:ingot_cm243",
                "geospace:ingot_cm244", "geospace:ingot_cm245", "geospace:ingot_cm246", "geospace:ingot_cm247",
                "geospace:ingot_cm_fuel", "geospace:ingot_cm_mix", "geospace:ingot_bk247", "geospace:ingot_cf251",
                "geospace:ingot_cf252", "geospace:ingot_es253", "geospace:ingot_es255", "geontm:ingot_titanium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_titanium", "geospace:ingot_nickel", "geontm:ingot_red_copper");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_red_copper", "geospace:billet_red_copper", "geontm:ingot_tungsten");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_tungsten", "geospace:ingot_gallium", "geospace:ingot_gaas",
                "geospace:ingot_tt", "geospace:ingot_ttas", "geospace:ingot_iridium", "geospace:ingot_palladium",
                "geontm:ingot_steel");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_steel", "geospace:ingot_stainless", "geontm:ingot_bscco");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_bscco", "geospace:ingot_menthol", "geontm:ingot_mud");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_mud", "geospace:ingot_magma", "geontm:ingot_gh336");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_gh336", "geospace:ingot_cn989", "geontm:ingot_australium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_australium", "geospace:ingot_australium_lesser",
                "geospace:ingot_australium_greater", "geontm:ingot_electronium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_electronium", "geospace:ingot_gwenium", "geontm:ingot_osmiridium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ingot_osmiridium", "geospace:ingot_hafnium", "geontm:billet_am_mix");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:billet_am_mix", "geospace:billet_bk247", "geospace:billet_cm242",
                "geospace:billet_cm243", "geospace:billet_cm244", "geospace:billet_cm245", "geospace:billet_cm246",
                "geospace:billet_cm247", "geospace:billet_cm_fuel", "geospace:billet_cm_mix", "geospace:billet_cf251",
                "geospace:billet_cf252", "geospace:billet_es253", "geospace:billet_cn989", "geontm:billet_gh336");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:billet_gh336", "geospace:billet_gaas", "geontm:billet_nuclear_waste");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:billet_nuclear_waste", "geospace:billet_menthol",
                "geontm:briquette_wood");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:briquette_wood", "geospace:woodemium_briquette",
                "geontm:powder_cs137_tiny");
        // 1.7 tabParts: sulfur follows the woodemium briquette.
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:woodemium_briquette", "geontm:sulfur");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:powder_cs137_tiny", "geospace:powder_cn989", "geontm:powder_titanium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:powder_titanium", "geospace:powder_nickel", "geontm:powder_copper");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:powder_copper", "geospace:powder_zinc",
                "geospace:powder_gallium_tiny", "geospace:powder_gallium", "geontm:powder_euphemium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:powder_euphemium", "geospace:powder_wd2004_tiny",
                "geospace:powder_wd2004", "geontm:powder_cement");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:powder_cement", "geospace:nickel_salts", "geontm:cordite");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:cordite", "geospace:ammonium_nitrate", "geontm:ball_fireclay");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:ball_fireclay", "geospace:ball_ferric_clay");
        var bedrock = new ArrayList<String>();
        bedrock.add("geontm:bedrock_ore_base");
        for (var type : CelestialBedrockOre.SPECS)
            bedrock.add("geospace:" + BedrockOreItems.id(Grade.BASE, type));
        bedrock.addAll(List.of("geospace:crystal_mineral", "geospace:crystal_cleaned", "geospace:mineral_dust",
                "geontm:gem_alexandrite"));
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:bedrock_ore_fragment_pvc", bedrock.toArray(String[]::new));
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:gem_alexandrite", "geospace:crystal_nickel",
                "geospace:crystal_niobium", "geospace:crystal_zinc", "geontm:bio_wafer");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:bio_wafer", "geospace:flesh", "geospace:flesh_wafer",
                "geospace:grilled_flesh", "geospace:flesh_burger", "geospace:stick_pvc", "geospace:stick_vinyl",
                "geontm:nugget_am_mix");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:nugget_am_mix", "geospace:nugget_bk247", "geospace:nugget_cm_mix",
                "geospace:nugget_cm242", "geospace:nugget_cm243", "geospace:nugget_cm244", "geospace:nugget_cm245",
                "geospace:nugget_cm246", "geospace:nugget_cm247", "geospace:nugget_cm_fuel", "geospace:nugget_cf251",
                "geospace:nugget_cf252", "geospace:nugget_es253", "geospace:nugget_cn989", "geontm:nugget_lead");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:nugget_lead", "geospace:nugget_menthol", "geontm:nugget_zirconium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:nugget_zirconium", "geospace:nugget_nickel", "geospace:nugget_gaas",
                "geospace:nugget_zinc", "geospace:nugget_gallium", "geontm:nugget_osmiridium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:nugget_osmiridium", "geospace:nugget_hafnium",
                "geospace:nugget_lanthanium", "geontm:plate_titanium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:plate_titanium", "geospace:plate_nickel", "geontm:plate_steel");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:plate_steel", "geospace:plate_stainless", "geontm:plate_dineutronium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:plate_dineutronium", "geospace:plate_cn989", "geontm:rag_piss");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:rag_piss", "geospace:rag_blood", "geontm:photo_panel");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:photo_panel", "geospace:beryllium_mirror", "geontm:blade_titanium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:blade_titanium", "geospace:blade_syngas", "geontm:turbine_tungsten");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:turbine_tungsten", "geospace:turbine_syngas");
        // Post-PIN GEONTM material (absent from Space 1.7's Mats order): functional for the ilmenite chain
        // but hidden from the parts tab so the autogen families read in PIN order.
        ModTabs.remove(GeoNtmTab.MATERIALS, "geontm:bedrock_ore_fragment_ilmenite");
        // 1.7 ItemCircuit.getSubItems / EnumChunkType / EnumExpensiveType: Space's entries slot right after
        // the 1.7 entry listed before them (GEONTM's and Space's circuits share the one parts-tab list in 1.7).
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:circuit_bismoid", "geospace:circuit_avionics");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_avionics", "geospace:circuit_aero");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_aero", "geospace:circuit_gaas");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:circuit_controller_quantum",
                "geospace:circuit_capacitor_lanthanium");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_capacitor_lanthanium", "geospace:circuit_processt1");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_processt1", "geospace:circuit_processt2");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_processt2", "geospace:circuit_processt3");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_processt3", "geospace:circuit_gaschip");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_gaschip", "geospace:circuit_hfchip");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:circuit_hfchip", "geospace:circuit_molychip");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:chunk_ore_cryolite", "geospace:chunk_ore_pentlandite");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geontm:item_expensive_degenerate_matter",
                "geospace:item_expensive_stainless_beam");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:item_expensive_stainless_beam",
                "geospace:item_expensive_avionics");
        ModTabs.insertAfter(GeoNtmTab.MATERIALS, "geospace:item_expensive_avionics", "geospace:item_expensive_astro");
        // 1.7 FuelItemsSpace:96-99: Space's pellets extend each of NTM's two watz blocks in enum order.
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:watz_pellet_nqr", "geospace:watz_pellet_pu241",
                "geospace:watz_pellet_amrg", "geospace:watz_pellet_amf", "geospace:watz_pellet_cmrg",
                "geospace:watz_pellet_cmf", "geospace:watz_pellet_bk247", "geospace:watz_pellet_cf251",
                "geospace:watz_pellet_cf252", "geospace:watz_pellet_es253");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:watz_pellet_depleted_nqr", "geospace:watz_pellet_depleted_pu241",
                "geospace:watz_pellet_depleted_amrg", "geospace:watz_pellet_depleted_amf",
                "geospace:watz_pellet_depleted_cmrg", "geospace:watz_pellet_depleted_cmf",
                "geospace:watz_pellet_depleted_bk247", "geospace:watz_pellet_depleted_cf251",
                "geospace:watz_pellet_depleted_cf252", "geospace:watz_pellet_depleted_es253");
        // 1.7 FuelItemsSpace:91-94: the bk247 rod after hea242, the curium rods after the test rod;
        // a pellet lists every stage, so the bk247 stages go before the item 1.7 registered after them.
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:rbmk_fuel_hea242", "geospace:rbmk_fuel_bk247");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:rbmk_fuel_test", "geospace:rbmk_fuel_lecm",
                "geospace:rbmk_fuel_mecm", "geospace:rbmk_fuel_hecm");
        ModTabs.displayStacks(GeoNtmTab.CONTROL, SpaceSpecialItems.RBMK_PELLET_BK247, () -> {
            var stages = new ArrayList<ItemStack>();
            for (int meta = 0; meta < 10; meta++) stages.add(SpaceSpecialItems.RBMK_PELLET_BK247.get().of(meta));
            return stages;
        });
        ModTabs.insertBefore(GeoNtmTab.CONTROL, "geontm:rbmk_pellet_men", "geospace:rbmk_pellet_bk247");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:pancake", "geospace:butter");
        // 1.7 registration order has the gun kits before the pancake row; GEONTM registers those classes flipped.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:mucho_mango", "geontm:gun_kit_1", "geontm:gun_kit_2");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geospace:butter", "geospace:s_cream", "geospace:min_cream");
        // 1.7 registration order has chocolate before the bdcl row; GEONTM registers those classes flipped.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:nugget", "geontm:chocolate");
        // 1.7 ModItems:6649-6653: GEONTM's nugget closes the pancake row.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geospace:min_cream", "geontm:nugget");
        // 1.7 arcwelder.insert_cmb order: Space's module slots between ghiorsium and GEONTM's era.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:insert_ghiorsium", "geospace:insert_cmb");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geospace:insert_cmb", "geontm:insert_era");
        ModTabs.insertBefore(GeoNtmTab.CONSUMABLES, "geontm:bobmazon", "geospace:chocolate_mint_billet");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:gun_kit_2", "geospace:animan");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:chocolate", "geospace:flour");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:coin_ufo", "geospace:coin_airliner");
        // 1.7 registration order has the coins after flour; GEONTM registers those classes flipped.
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geospace:flour", "geontm:coin_ufo");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:flask_infusion_shield", "geospace:flask_infusion_nitan");
        // The smilk glass is Space's own item: join the tab before taking its anchored place.
        ModTabs.addTo(GeoNtmTab.CONSUMABLES, SpaceItems.GLASS_SMILK);
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:bdcl", "geospace:glass_smilk", "geospace:glass_empty",
                "geospace:powder_coffee", "geospace:bean_roast", "geospace:cmug_empty", "geospace:teacup_empty",
                "geospace:teacup", "geospace:bottle_honey");
        ModTabs.insertAfter(GeoNtmTab.CONTROL, "geontm:pellet_rtg_depleted_zirconium", "geospace:pellet_rtg_depleted_americium");
        ModTabs.insertAfter(GeoNtmTab.TEMPLATES, "geontm:siren_track_razortrain",
                "geospace:siren_track_disembodied", "geospace:siren_track_suicide");
        // hbm-space WasteItemsSpace: each item lists every meta in the parts tab, GEONTM's eight classes then
        // Space's four in 1.7 metadata order; GEONTM's waste otherwise lives only in the control tab.
        for (String family : new String[]{"nuclear_waste_short", "nuclear_waste_short_tiny",
                "nuclear_waste_short_depleted", "nuclear_waste_short_depleted_tiny"}) {
            String batch = family;
            ModTabs.addStacksTo(GeoNtmTab.MATERIALS, () -> List.of(stack("geontm:" + batch + "_uranium235"),
                    stack("geontm:" + batch + "_uranium233"), stack("geontm:" + batch + "_neptunium"),
                    stack("geontm:" + batch + "_plutonium239"), stack("geontm:" + batch + "_plutonium240"),
                    stack("geontm:" + batch + "_plutonium241"), stack("geontm:" + batch + "_americium242"),
                    stack("geospace:" + batch + "_americium241"), stack("geontm:" + batch + "_schrabidium"),
                    stack("geospace:" + batch + "_berkelium247"), stack("geospace:" + batch + "_curium244"),
                    stack("geospace:" + batch + "_curium245")));
        }
        ModTabs.insertBefore(GeoNtmTab.CONSUMABLES, "geontm:structure_custommachine", "geospace:wand_time");
        ModTabs.insertAfter(GeoNtmTab.CONSUMABLES, "geontm:bomb_caller_abomb", "geospace:bomb_caller_airliner");
        ModTabs.remove(GeoNtmTab.CONSUMABLES, "geontm:bottled_cloud");
    }

    private static ItemStack stack(String id) {
        return new ItemStack(BuiltInRegistries.ITEM.getOptional(Ids.parse(id)).orElseThrow());
    }

    /** Vanilla-tab eggs before their GEONTM anchor; stacks resolve when the tab builds. */
    private static void insertEggs(String anchor, String... eggs) {
        Tabs.insertBefore(ResourceKey.create(Registries.CREATIVE_MODE_TAB, Ids.of("minecraft", "spawn_eggs")),
                () -> stack(anchor),
                () -> Arrays.stream(eggs).map(SpaceCreativeOrder::stack).toList());
    }

    private static List<String> bodyFamily(String path) {
        var items = new ArrayList<String>();
        for (var body : Body.values())
            items.add("geospace:" + path + (body == Body.KERBIN ? "" : "_" + body.getSerializedName()));
        return items;
    }
}
