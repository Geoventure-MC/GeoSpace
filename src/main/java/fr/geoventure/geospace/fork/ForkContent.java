package fr.geoventure.geospace.fork;

import fr.geoventure.geontm.blocks.ModDecoCrateBlocks;
import fr.geoventure.geontm.items.ItemFamily;
import fr.geoventure.geontm.items.block.ItemBlockDecoVariant;
import fr.geoventure.geontm.world.gen.nbt.MultiblockAssemblyProcessor;
import fr.geoventure.geospace.fork.antimatter.EntityAntimatterBlast;
import fr.geoventure.geospace.fork.bobble.BlockSpaceBobble;
import fr.geoventure.geospace.fork.machine.ThermalTemplateDamage;
import fr.geoventure.geospace.block.generic.BlockSpacePlushie;
import fr.geoventure.geospace.registry.BodyOreBlocks;
import fr.geoventure.geospace.registry.LeftoverContent;
import fr.geoventure.geocore.registry.Entities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.handler.BobmazonOfferFactory;
import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.dejson.Damage;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.ItemStack;

/** Space-owned effects and items extend GEONTM through runtime hooks and data patches. */
public final class ForkContent {

    private static final String NS = NtmSpace.MOD_ID;

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(NS);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NS);
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(() -> Registries.MOB_EFFECT, NS);
    public static final DeferredRegister.BlockEntityTypes BLOCK_ENTITIES = DeferredRegister.createBlockEntityTypes(NS);
    public static final DeferredRegister.MenuTypes MENUS = DeferredRegister.createMenuTypes(NS);
    public static final DeferredRegister.EntityTypes ENTITY_TYPES = DeferredRegister.createEntityTypes(NS);
    private static final Registrar REG = Registrar.of(BLOCKS, ITEMS, EFFECTS, BLOCK_ENTITIES, MENUS, ENTITY_TYPES);

    // Effects go on EFFECTS directly: REG.register(Registries.MOB_EFFECT, ...) would read Registries in this static
    // initialiser, which 1.20.1 cannot do in Dejson's plain JVM.
    /** hbm-space {@code GeoNtmPotion.nitan} ("Ambrosia"). */
    public static final RegistryObject<MobEffect> NITAN_EFFECT = EFFECTS.register("nitan", () -> new ForkEffects.Nitan());
    /** hbm-space {@code GeoNtmPotion.flashbang}. */
    public static final RegistryObject<MobEffect> FLASHBANG_EFFECT = EFFECTS.register("flashbang", () -> new ForkEffects.Flashbang());
    /** hbm-space {@code GeoNtmPotion.slippery} ("Butterfingers"). */
    public static final RegistryObject<MobEffect> SLIPPERY_EFFECT = EFFECTS.register("slippery", () -> new ForkEffects.Slippery());

    /** hbm-space {@code flask_infusion} metadata NITAN, consumables tab, texture {@code flask_nitan}. */
    public static final RegistryObject<ItemFlaskNitan> FLASK_INFUSION_NITAN = REG.item("flask_infusion_nitan",
            ItemFlaskNitan::new, p -> p).transform(Presets.sprite(NS + ":items/flask_nitan")).tab(GeoNtmTab.CONSUMABLES);

    /**
     * hbm-space {@code det_salt} ("Salted Nuclear Charge", {@code ExplosiveCharge}, iron, hardness 0.1, resistance 0, nuke
     * tab): det_nuke's blast with its fallout rain laying {@link #SALTED_FALLOUT} ({@link BlockDetSalt}). Top and bottom
     * {@code det_cobalt_top}, sides {@code det_nuke}.
     */
    public static final RegistryObject<BlockDetSalt> DET_SALT = REG.block("det_salt",
                    BlockDetSalt::new,
                    p -> p.strength(0.1F, 0.0F).requiresCorrectToolForDrops())
            .transform(Presets.column(NS + ":blocks/det_cobalt_top", "geontm:blocks/det_nuke"))
            .loot(fr.geoventure.geocore.registry.Loot.self()).tag(fr.geoventure.geocore.registry.BlockTag.PICKAXE);
    public static final RegistryObject<net.minecraft.world.item.BlockItem> DET_SALT_ITEM = REG.blockItem(DET_SALT).tab(GeoNtmTab.BOMBS);

    /**
     * hbm-space {@code salted_fallout} (a {@code BlockFallout}, texture {@code ash}, blocks tab): random ticks add 50 RAD
     * to the chunk ({@link SaltedFallout}). Placed by {@link #DET_SALT}'s blast; creative only otherwise.
     */
    public static final RegistryObject<SaltedFallout> SALTED_FALLOUT = REG.block("salted_fallout", SaltedFallout::new,
                    p -> p.strength(0.1F).sound(net.minecraft.world.level.block.SoundType.SAND).noOcclusion().replaceable()
                            .forceSolidOn().randomTicks().isValidSpawn((state, level, pos, type) -> false))
            .transform(Presets.statesOnly("geontm:block/fallout", fr.geoventure.geocore.dejson.Variants.simple()))
            .icon(d -> d.models(fr.geoventure.geocore.dejson.Models.blockItem("geontm:block/fallout")))
            .loot(fr.geoventure.geocore.registry.Loot.only("geontm:falloutitem")).tag(fr.geoventure.geocore.registry.BlockTag.SHOVEL);
    public static final RegistryObject<net.minecraft.world.item.BlockItem> SALTED_FALLOUT_ITEM = REG.blockItem(SALTED_FALLOUT)
            .tab(GeoNtmTab.BLOCKS);

    /**
     * hbm-space {@code nuke_antimatter} ("Antimatter Bomb", {@code NukeAntimatter}, iron, hardness 5, resistance 6000,
     * nuke tab): drawn by its renderer, facing 2..5 like GEONTM's Balefire Bomb.
     */
    public static final RegistryObject<fr.geoventure.geospace.fork.antimatter.NukeAntimatter> NUKE_ANTIMATTER = REG.block("nuke_antimatter",
                    fr.geoventure.geospace.fork.antimatter.NukeAntimatter::new,
                    p -> p.strength(5.0F, 6000.0F).sound(net.minecraft.world.level.block.SoundType.METAL)
                            .requiresCorrectToolForDrops().noOcclusion())
            .transform(Presets.rendered(fr.geoventure.geocore.dejson.Variants.uniformRange("facing", 2, 5)))
            .loot(fr.geoventure.geocore.registry.Loot.self()).tag(fr.geoventure.geocore.registry.BlockTag.PICKAXE);
    public static final RegistryObject<net.minecraft.world.item.BlockItem> NUKE_ANTIMATTER_ITEM = REG.blockItem(NUKE_ANTIMATTER)
            .tab(GeoNtmTab.BOMBS);
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<fr.geoventure.geospace.fork.antimatter.TileEntityAntimatter>>
            NUKE_ANTIMATTER_BE = REG.blockEntity("nuke_antimatter", () -> fr.geoventure.geocore.registry.BlockEntities.serverTicking(
                    fr.geoventure.geospace.fork.antimatter.TileEntityAntimatter::new, fr.geoventure.geospace.fork.antimatter.TileEntityAntimatter::serverTick,
                    NUKE_ANTIMATTER.get()));
    public static final RegistryObject<net.minecraft.world.inventory.MenuType<fr.geoventure.geospace.fork.antimatter.ContainerNukeAntimatter>>
            NUKE_ANTIMATTER_MENU = REG.menu("nuke_antimatter",
                    () -> fr.geoventure.geocore.gui.Menus.typeWithPos(fr.geoventure.geospace.fork.antimatter.ContainerNukeAntimatter::new));

    /** Antimatter uses the shared balefire driver and its own entity identity. */
    public static final Registrar.EntityHandle<EntityAntimatterBlast> ANTIMATTER_BLAST =
            REG.entity("entity_antimatter", key -> Entities.build(
                    Entities.noLoot(EntityType.Builder
                            .<EntityAntimatterBlast>of(
                                    EntityAntimatterBlast::new,
                                    MobCategory.MISC))
                            .sized(0.6F, 1.8F).clientTrackingRange(63).updateInterval(1), key));

    /**
     * hbm-space {@code ore_bedrock_oil} off Kerbin ({@link BlockBedrockOilBody}): Tekto's bedrock oil (Tekto crude +
     * hydrogen-rich gas). Unbreakable like GEONTM's {@code geontm:ore_bedrock_oil}, no item, no drops.
     */
    public static final RegistryObject<BlockBedrockOilBody> ORE_BEDROCK_OIL = REG.block("ore_bedrock_oil", BlockBedrockOilBody::new,
                    p -> p.strength(-1.0F, 3600000.0F).noLootTable())
            .transform(Presets.cubeAll("geontm:blocks/ore_bedrock_oil"));

    static {
        BodyOreBlocks.registerFamily("ore_bedrock_oil", ORE_BEDROCK_OIL, "geontm:ore_bedrock_oil");
    }

    /** hbm-space's new bobbleheads ({@link fr.geoventure.geospace.fork.bobble.BlockSpaceBobble}): iron, hardness 0, drawn by its renderer. */
    public static final RegistryObject<fr.geoventure.geospace.fork.bobble.BlockSpaceBobble> BOBBLEHEAD = REG.block("bobblehead",
                    fr.geoventure.geospace.fork.bobble.BlockSpaceBobble::new,
                    p -> p.strength(0.0F, 0.0F).sound(net.minecraft.world.level.block.SoundType.METAL).noOcclusion())
            .transform(Presets.rendered(fr.geoventure.geocore.dejson.Variants.uniformRange("rotation", 0, 15)))
            .loot(fr.geoventure.geocore.registry.Loot.nothing());
    /** One item per type, index = type ordinal (GEONTM's variant-family order: 1..n-1, then 0 = the block's own item). */
    public static final List<RegistryObject<fr.geoventure.geontm.items.block.ItemBlockDecoVariant>> BOBBLEHEAD_ITEMS = bobbleItems();
    public static final ItemFamily<BlockSpaceBobble.Type,
            ItemBlockDecoVariant> BOBBLEHEAD_FAMILY = ItemFamily.of(
                    BlockSpaceBobble.Type.class, type -> BOBBLEHEAD_ITEMS.get(type.ordinal()))
            .joins(ModDecoCrateBlocks.bobblehead_family);
    public static final RegistryObject<net.minecraft.world.level.block.entity.BlockEntityType<fr.geoventure.geospace.fork.bobble.BlockSpaceBobble.Bobble>>
            BOBBLEHEAD_BE = REG.blockEntity("bobblehead", () -> fr.geoventure.geocore.registry.BlockEntities.type(
                    (pos, state) -> new fr.geoventure.geospace.fork.bobble.BlockSpaceBobble.Bobble(ForkContent.BOBBLEHEAD_BE.get(), pos, state),
                    BOBBLEHEAD.get()));

    private static List<RegistryObject<fr.geoventure.geontm.items.block.ItemBlockDecoVariant>> bobbleItems() {
        var types = fr.geoventure.geospace.fork.bobble.BlockSpaceBobble.Type.VALUES;
        @SuppressWarnings("unchecked")
        RegistryObject<fr.geoventure.geontm.items.block.ItemBlockDecoVariant>[] items = new RegistryObject[types.length];
        for (int k = 1; k <= types.length; k++) {
            int variant = k % types.length;
            items[variant] = REG.item(types[variant].id(), p -> new fr.geoventure.geontm.items.block.ItemBlockDecoVariant(BOBBLEHEAD.get(), p, variant,
                            i -> net.minecraft.network.chat.Component.translatable("block.geontm.bobblehead"), null),
                    fr.geoventure.geocore.world.Compat::blockDescription);
        }
        List<RegistryObject<fr.geoventure.geontm.items.block.ItemBlockDecoVariant>> members = List.of(items);
        fr.geoventure.geontm.items.block.ItemBlockDecoVariant.Families.record(BOBBLEHEAD, members);
        return members;
    }

    /** hbm-space {@code ItemCassette.TrackType.DISEMBODIED} ("Ducc", {@code alarm.ducc}, loop, 0xb3a8c1, range 50). */
    public static final fr.geoventure.geontm.items.machine.ItemCassette.TrackType TRACK_DISEMBODIED = fr.geoventure.geontm.items.machine.ItemCassette.TrackType.register(
            NS + ":DISEMBODIED", "Ducc", NS + ":alarm.ducc", fr.geoventure.geontm.items.machine.ItemCassette.SoundType.LOOP, 0xb3a8c1, 50);
    /** hbm-space {@code TrackType.SUICIDE} ("Xbox Live", {@code alarm.mama}, loop, 0xb3a8c1, range 70). */
    public static final fr.geoventure.geontm.items.machine.ItemCassette.TrackType TRACK_SUICIDE = fr.geoventure.geontm.items.machine.ItemCassette.TrackType.register(
            NS + ":SUICIDE", "Xbox Live", NS + ":alarm.mama", fr.geoventure.geontm.items.machine.ItemCassette.SoundType.LOOP, 0xb3a8c1, 70);
    public static final RegistryObject<fr.geoventure.geontm.items.machine.ItemCassette> SIREN_TRACK_DISEMBODIED = cassette("siren_track_disembodied", TRACK_DISEMBODIED);
    public static final RegistryObject<fr.geoventure.geontm.items.machine.ItemCassette> SIREN_TRACK_SUICIDE = cassette("siren_track_suicide", TRACK_SUICIDE);

    /** GEONTM's cassette registration ({@code ModPowerGenItems}): the plain cassette, its overlay tinted with the track colour. */
    private static RegistryObject<fr.geoventure.geontm.items.machine.ItemCassette> cassette(String id, fr.geoventure.geontm.items.machine.ItemCassette.TrackType track) {
        return REG.item(id, p -> new fr.geoventure.geontm.items.machine.ItemCassette(p, track), p -> p.stacksTo(1))
                .transform(Presets.sprite("geontm:items/cassette", "geontm:items/cassette_overlay")
                        .tints(fr.geoventure.geocore.dejson.Tints.constant(-1), fr.geoventure.geocore.dejson.Tints.customModelData(0, track.getColor())))
                .tab(GeoNtmTab.TEMPLATES);
    }

    public static final DeferredRegister.Sounds SOUNDS = DeferredRegister.createSounds(NS);
    private static final Reg SOUND_REG = Reg.of(SOUNDS);
    public static final RegistryObject<SoundEvent> ALARM_DUCC = SOUND_REG.sound("alarm.ducc");
    public static final RegistryObject<SoundEvent> ALARM_MAMA = SOUND_REG.sound("alarm.mama");
    public static final RegistryObject<SoundEvent> SQUEAKY_PAIN = SOUND_REG.sound("block.squeaky_pain");

    /** hbm-space {@code bomb_caller} metadata 8: "Civilian Airliner." (foil like every designator from the A-bomb on). */
    public static final RegistryObject<fr.geoventure.geontm.items.tool.ItemBombCaller> BOMB_CALLER_AIRLINER = REG.item("bomb_caller_airliner",
                    p -> new fr.geoventure.geontm.items.tool.ItemBombCaller(p, NS + ":airliner", "Civilian Airliner.", true, "Rerouted Civilian Traffic!"),
                    p -> p)
            .transform(Presets.handheld("geontm:items/bomb_caller")).tab(GeoNtmTab.CONSUMABLES);

    private ForkContent() {}

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        MultiblockAssemblyProcessor.TRANSFORMS.register(
                ThermalTemplateDamage::mark);
        Nitan.init();
        BombPlacementLog.init();
        fr.geoventure.geospace.fork.antimatter.AntimatterBalefire.init();
        FluidOres.init();
        fr.geoventure.geospace.fork.bobble.SpaceBobbles.init();
        Slippery.init();
        ForkBombers.init();
        ForkTweaks.init();
        ForkBaseChanges.init(); // part 3: the rest of hbm-space's small base-GEONTM changes
        fr.geoventure.geospace.fork.neutron.NeutronActivation.init(); // hbm-space neutron activation (config/ntmspace.cfg, default off)
        // hbm-space IRepairable.addGenericOverlay: GEONTM's damaged tank and refinery list their repair without a blowtorch too
        fr.geoventure.geontm.blocks.machine.MachineExplosionDamage.alwaysShowRepair = true;
        // hbm-space's fracking tower takes each deposit's own amounts (BlockOreFluid), i.e. the derrick's: 500 oil,
        // 100..500 gas, drain 0.05 (1.7: 1000, 100..500, 0.02); bedrock oil keeps 100 + 10..50 through its
        // fluid_deposit yields 0.2 / 0.1 (data/geospace/value_maps/patches/geontm/block/fluid_deposit.json of this mod)
        fr.geoventure.geontm.tileentity.machine.oil.TileEntityMachineFrackingTower.oilPerDeposit = 500;
        fr.geoventure.geontm.tileentity.machine.oil.TileEntityMachineFrackingTower.drainChance = 0.05D;
        // hbm-space TileEntityDeuteriumExtractor: power use maxPower / 100, and only above 200 HE (1.7: / 20)
        fr.geoventure.geontm.tileentity.machine.TileEntityDeuteriumExtractor.powerDivisor = 100;
        fr.geoventure.geontm.tileentity.machine.TileEntityDeuteriumExtractor.powerFloorExclusive = 200;
        // hbm-space ItemRag: above 500 RAD a used rag becomes rag_blood instead of rag_piss
        fr.geoventure.geontm.items.special.ItemRag.USE.register(player -> fr.geoventure.geontm.capability.GeoNtmLivingProps.getRadiation(player) > 500
                ? BuiltInRegistries.ITEM.getOptional(Ids.of(NS, "rag_blood")).map(ItemStack::new).orElse(ItemStack.EMPTY)
                : ItemStack.EMPTY);
        // hbm-space BobmazonOfferFactory: special.add(pellet_charged, STEEL, 16), right after the empty crucible
        BobmazonOfferFactory.OFFERS.register((standard, special) -> {
            ItemStack pellet = BuiltInRegistries.ITEM.getOptional(Ids.of("geontm", "pellet_charged"))
                    .map(ItemStack::new).orElse(ItemStack.EMPTY);
            if (pellet.isEmpty()) return;
            special.add(indexAfter(special, "crucible"),
                    new BobmazonOfferFactory.Offer(pellet, BobmazonOfferFactory.Requirement.STEEL, 16, 0));
        });
        // hbm-space sells every PlushieType at OIL 16: Teto, Miku and Neru after Hundun, FAT TETO after the dragon
        BobmazonOfferFactory.OFFERS.register((standard, special) -> {
            int at = indexAfter(standard, "plushie_hundun");
            for (BlockSpacePlushie.Type type : List.of(BlockSpacePlushie.Type.TETO, BlockSpacePlushie.Type.MIKU, BlockSpacePlushie.Type.NERU)) {
                standard.add(at++, plushieOffer(type));
            }
            standard.add(indexAfter(standard, "plushie_derg"), plushieOffer(BlockSpacePlushie.Type.FATO));
        });
    }

    private static BobmazonOfferFactory.Offer plushieOffer(BlockSpacePlushie.Type type) {
        return new BobmazonOfferFactory.Offer(new ItemStack(LeftoverContent.PLUSHIE_ITEMS.get(type.ordinal()).get()),
                BobmazonOfferFactory.Requirement.OIL, 16, 0);
    }

    /** The position after the first offer of {@code geontm:<path>}, or the end of the list. */
    static int indexAfter(List<BobmazonOfferFactory.Offer> offers, String path) {
        for (int i = 0; i < offers.size(); i++) {
            ItemStack stack = offers.get(i).offer;
            if (BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(Ids.of("geontm", path))) return i + 1;
        }
        return offers.size();
    }

    private static boolean declared;

    /** Dejson: the {@code nitan} damage type (absolute, bypasses armour, allowed in creative). */
    public static void declare() {
        if (declared) return;
        declared = true;
        Damage.declare(NS, Damage.type("nitan"));
        // hbm-space ItemRenderLibrary bobblehead, per type (client RenderSpaceBobble.Item, "geospace:bobblehead")
        for (var type : fr.geoventure.geospace.fork.bobble.BlockSpaceBobble.Type.VALUES) {
            fr.geoventure.geocore.dejson.Dejson.item(NS, type.id()).shares("geontm:item/machine_obj_context_base").register();
            com.google.gson.JsonObject model = new com.google.gson.JsonObject();
            model.addProperty("type", "geontm:custom_item");
            model.addProperty("renderer", NS + ":bobblehead");
            model.addProperty("frame", "machine");
            fr.geoventure.geocore.dejson.Dejson.itemDefinition(NS + ":item/" + type.id()).add("model", model);
            fr.geoventure.geocore.dejson.Dejson.itemDefinition(NS + ":item/" + type.id()).addProperty("oversized_in_gui", true);
        }
        // hbm-space ItemRenderLibrary nuke_antimatter: inv translate(0, 7, 0) scale(3.25) rotate(180 about X); common
        // blomb_tex on blomb.obj, smooth shading
        fr.geoventure.geocore.dejson.Dejson.item(NS, "nuke_antimatter")
                .definition(fr.geoventure.geontm.items.MachineObjModel.of(NS + ":models/bombs/blomb.obj", NS + ":textures/models/bombs/blomb_tex.png")
                        .scale(1.0).ty(0.0).yaw(0.0).rawLegacyTransform().noCull()
                        .itemTranslate(0.0, 0.0, 0.0).itemPreTranslate(0.0, 0.0, 0.0)
                        .guiTranslate(0.0, 7.0, 0.0).guiScale(3.25).guiRotateStep(180.0, 0.0, 0.0))
                .oversizedInGui().register();
        fr.geoventure.geocore.dejson.Tags.member("damage_type", "minecraft", "bypasses_armor", NS + ":nitan");
        fr.geoventure.geocore.dejson.Tags.member("damage_type", "minecraft", "bypasses_effects", NS + ":nitan");
        fr.geoventure.geocore.dejson.Tags.member("damage_type", "minecraft", "bypasses_invulnerability", NS + ":nitan");
    }
}
