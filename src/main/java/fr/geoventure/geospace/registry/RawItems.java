package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.registration.Presets;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.ItemTag;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.world.item.Item;

/** Raw acquisition forms use their own tags, keeping all existing ore processing tags on the Silk Touch blocks. */
public final class RawItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(NtmSpace.MOD_ID);
    private static final Registrar REG = Registrar.of(ITEMS);

    public static final RegistryObject<Item> NICKEL = raw("nickel", "nickel_pure");
    public static final RegistryObject<Item> ZINC = raw("zinc", "zinc");
    public static final RegistryObject<Item> AUSTRALIUM = raw("australium", "australium");
    public static final RegistryObject<Item> NIOBIUM = raw("niobium", "niobium");
    public static final RegistryObject<Item> LANTHANIUM = raw("lanthanium", "lanthanum");

    private RawItems() {}

    private static RegistryObject<Item> raw(String id, String material) {
        return REG.item("raw_" + id, Item::new)
                .transform(Presets.sprite("geospace:items/raw_" + id))
                .tag(ItemTag.of("c:raw_materials/" + material))
                .tag(ItemTag.of("c:raw_materials"))
                .tab(GeoNtmTab.MATERIALS);
    }

    public static void init() {}
}
