package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.creativetabs.ModTabs;
import fr.geoventure.geontm.items.ItemFamily;
import fr.geoventure.geontm.items.ModCustomMissileItems;
import fr.geoventure.geontm.items.weapon.ItemCustomMissilePart;
import fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.FuelType;
import fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.PartSize;
import fr.geoventure.geontm.items.weapon.MissilePartTable;
import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.rocket.DriveBody;
import fr.geoventure.geospace.rocket.DriveData;
import fr.geoventure.geospace.rocket.ItemCustomRocket;
import fr.geoventure.geospace.rocket.ItemVOTVdrive;
import fr.geoventure.geospace.rocket.RocketFuels;
import fr.geoventure.geospace.rocket.RocketDescriptions;
import fr.geoventure.geospace.rocket.RocketPartNormals;
import fr.geoventure.geospace.rocket.RocketPart;
import fr.geoventure.geospace.rocket.RocketParts;
import fr.geoventure.geospace.rocket.RocketStruct;
import fr.geoventure.geocore.data.GeoCoreComponent;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.world.ItemModels;
import java.util.ArrayList;
import java.util.List;
import java.util.function.UnaryOperator;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * The rocket family's items, hbm-space's {@code ModItems} values: the 18 rocket parts hbm-space added (ids are the 1.7
 * unlocalized names, so {@code rp_fuselage_20_12} is {@code rp_f_20_12}), the assembled rocket {@code rocket_custom},
 * the empty drive {@code hard_drive} and the navigation drives {@code hard_drive_full_<body>} (1.7's one metadata item).
 *
 * <p>The parts are GEONTM {@link ItemCustomMissilePart}s built with GEONTM's missile builders, so GEONTM's missile assembly takes
 * them as 1.7 did (GEONTM's builders weigh in tonnes and litres: hbm-space's kilograms are divided by 1000); their rocket
 * stats are {@link RocketParts}. hbm-space let fuselages and thrusters stack (rocket clusters): GEONTM's own are opened
 * with {@link ModCustomMissileItems#PART_PROPERTIES} in {@link #init()}.
 */
public final class RocketItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NtmSpace.MOD_ID);
    private static final Registrar REG = Registrar.of(ITEMS);

    /** {@code rocket_custom}'s design (1.7 NBT: capsule, stages, freq), by part id. */
    public static final GeoCoreComponent<RocketStruct.Design> ROCKET =
            GeoCoreComponent.of(NtmSpace.MOD_ID, "rocket", () -> RocketStruct.Design.CODEC);
    /** 1.7 {@code hasFuel}: the rocket came off a pad or station fully fuelled. */
    public static final GeoCoreComponent<Boolean> ROCKET_FUELLED =
            GeoCoreComponent.of(NtmSpace.MOD_ID, "rocket_fuelled", () -> com.mojang.serialization.Codec.BOOL);
    /** A navigation drive's coordinates and flags. */
    public static final GeoCoreComponent<DriveData> DRIVE = GeoCoreComponent.of(NtmSpace.MOD_ID, "drive", () -> DriveData.CODEC);

    // ---------------------------------------------------------------------------------------- parts

    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_METHALOX = part("mp_thruster_20_methalox", 64,
            p -> p.makeThruster(RocketFuels.METHALOX, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_METHALOX_DUAL = part("mp_thruster_20_methalox_dual", 64,
            p -> p.makeThruster(RocketFuels.METHALOX, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_METHALOX_TRIPLE = part("mp_thruster_20_methalox_triple", 64,
            p -> p.makeThruster(RocketFuels.METHALOX, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_HYDROGEN = part("mp_thruster_20_hydrogen", 64,
            p -> p.makeThruster(FuelType.HYDROGEN, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_HYDROGEN_DUAL = part("mp_thruster_20_hydrogen_dual", 64,
            p -> p.makeThruster(FuelType.HYDROGEN, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_HYDROGEN_TRIPLE = part("mp_thruster_20_hydrogen_triple", 64,
            p -> p.makeThruster(FuelType.HYDROGEN, 1F, 100F, PartSize.SIZE_20).setHealth(30F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_20_HYDRAZINE = part("mp_thruster_20_hydrazine", 64,
            p -> p.makeThruster(RocketFuels.HYDRAZINE, 1F, 100F, PartSize.SIZE_20).setHealth(35F));
    public static final RegistryObject<ItemCustomMissilePart> MP_THRUSTER_10_HYDRAZINE = part("mp_thruster_10_hydrazine", 64,
            p -> p.makeThruster(RocketFuels.HYDRAZINE, 1F, 1.5F, PartSize.SIZE_10).setHealth(15F));
    public static final RegistryObject<ItemCustomMissilePart> MP_FUSELAGE_10_HYDRAZINE = part("mp_fuselage_10_hydrazine", 64,
            p -> p.makeFuselage(RocketFuels.HYDRAZINE, 2000F, PartSize.SIZE_10, PartSize.SIZE_10).setHealth(25F));
    /** 1.7 field {@code rp_fuselage_20_12_hydrazine}. */
    public static final RegistryObject<ItemCustomMissilePart> MP_FUSELAGE_20_HYDRAZINE = part("mp_fuselage_20_hydrazine", 64,
            p -> p.makeFuselage(RocketFuels.HYDRAZINE, 12500F, PartSize.SIZE_20, PartSize.SIZE_20).setHealth(25F));
    public static final RegistryObject<ItemCustomMissilePart> RP_F_20_12 = part("rp_f_20_12", 64,
            p -> p.makeFuselage(RocketFuels.ANY, 64_000F, PartSize.SIZE_20, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_F_20_6 = part("rp_f_20_6", 64,
            p -> p.makeFuselage(RocketFuels.ANY, 32_000F, PartSize.SIZE_20, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_F_20_3 = part("rp_f_20_3", 64,
            p -> p.makeFuselage(RocketFuels.ANY, 16_000F, PartSize.SIZE_20, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_F_20_1 = part("rp_f_20_1", 64,
            p -> p.makeFuselage(RocketFuels.ANY, 6_000F, PartSize.SIZE_20, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_L_20 = part("rp_l_20", 1,
            p -> p.makeStability(0F, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_C_20 = part("rp_c_20", 1,
            p -> p.makeWarhead(RocketFuels.APOLLO, 15F, 8F, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_SC_20 = part("rp_sc_20", 1,
            p -> p.makeWarhead(RocketFuels.SATELLITE, 15F, 64F, PartSize.SIZE_20));
    public static final RegistryObject<ItemCustomMissilePart> RP_POD_20 = part("rp_pod_20", 1,
            p -> p.makeWarhead(RocketFuels.APOLLO, 15F, 4F, PartSize.SIZE_20));

    // ---------------------------------------------------------------------------------------- rocket and drives

    /** 1.7: stack size 1, no creative tab, the {@code missile_custom} sprite. */
    public static final RegistryObject<ItemCustomRocket> ROCKET_CUSTOM = REG.item("rocket_custom", ItemCustomRocket::new, p -> p.stacksTo(1))
            .transform(Presets.sprite("geontm:items/missile_custom"));

    /** 1.7 {@code hard_drive}: an empty drive (sprite {@code votv_e}), parts tab. */
    public static final RegistryObject<Item> HARD_DRIVE = REG.simpleItem("hard_drive", p -> p)
            .transform(Presets.sprite("geospace:items/votv_e")).tab(GeoNtmTab.MATERIALS);

    /** 1.7 {@code hard_drive_full}, one item per destination: the drive and the body's overlay, stack size 1, control tab. */
    public static final ItemFamily<DriveBody, ItemVOTVdrive> DRIVES = ItemFamily.of(DriveBody.class, body ->
            REG.item("hard_drive_full_" + body.key(), p -> new ItemVOTVdrive(p, body), p -> p.stacksTo(1))
                    .transform(Presets.sprite("geospace:items/votv_f", "geospace:items/votv." + body.key())));

    static {
        // 1.7 getSubItems: processed drives with the placeholder coordinates
        ModTabs.addStacksTo(GeoNtmTab.CONTROL, () -> {
            List<ItemStack> stacks = new ArrayList<>();
            for (DriveBody body : DriveBody.values()) stacks.add(ItemVOTVdrive.creativeStack(body));
            return stacks;
        });
    }

    private RocketItems() {}

    public static Item drive(DriveBody body) {
        return DRIVES.get(body);
    }

    /**
     * A part: GEONTM's builder, then its assembly row (height, OBJ, skin) from {@link RocketParts} so GEONTM's missile renderer
     * draws it; missile tab.
     */
    private static Registrar.Handle<ItemCustomMissilePart> part(String id, int stack, UnaryOperator<ItemCustomMissilePart> builder) {
        return REG.item(id, props -> {
            ItemCustomMissilePart part = builder.apply(new ItemCustomMissilePart(props));
            RocketPart row = RocketParts.get(NtmSpace.MOD_ID + ":" + id);
            if (row != null) part.setAssembly((float) row.height(), (float) row.guiHeight(), row.mesh(), row.skin());
            return part;
        }, p -> p.stacksTo(stack)).tab(GeoNtmTab.MISSILES);
    }

    public static void init() {
        RocketFuels.init();
        RocketDescriptions.init();
        MissilePartTable.overrideAssembly("mp_thruster_20_kerosene", 2F, 2F);
        ItemCustomMissilePart.configureVertexNormals(RocketPartNormals.MESHES);
        for (var handle : ModCustomMissileItems.allParts()) {
            var id = handle.getId().toString();
            var path = id.substring(id.indexOf(':') + 1);
            if (path.startsWith("mp_fuselage") || path.equals("mp_thruster_20_kerosene")) {
                ItemModels.alias(handle, NtmSpace.MOD_ID, path);
            }
        }
        // 1.7's copy() used a fresh uncapped constructor; only base warheads, fins and chips kept their explicit cap.
        ModCustomMissileItems.PART_PROPERTIES.register((id, properties) -> switch (id) {
            case "mp_warhead_15_nuclear_shark", "mp_warhead_15_nuclear_mimi" -> properties.stacksTo(64);
            default -> id.startsWith("mp_fuselage") || id.startsWith("mp_thruster") ? properties.stacksTo(64) : properties;
        });
    }
}
