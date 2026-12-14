package fr.geoventure.geospace.registry;

import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.registry.Tabs;
import fr.geoventure.geocore.world.ItemStacks;
import fr.geoventure.geontm.creativetabs.GeoNtmTab;
import fr.geoventure.geontm.creativetabs.ModTabs;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.satellite.SpaceSatellites;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Onglet créatif dédié regroupant tout le contenu GeoSpace (fusées, machines spatiales, planètes, équipements). */
public final class SpaceCreativeTab {

    private static final GeoNtmTab[] GROUP_ORDER = {
            GeoNtmTab.MISSILES,
            GeoNtmTab.MACHINES,
            GeoNtmTab.CONTROL,
            GeoNtmTab.CONSUMABLES,
            GeoNtmTab.MATERIALS,
            GeoNtmTab.RESOURCES,
            GeoNtmTab.BLOCKS,
            GeoNtmTab.BOMBS,
            GeoNtmTab.WEAPONS,
            GeoNtmTab.TEMPLATES
    };

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(() -> Registries.CREATIVE_MODE_TAB, NtmSpace.MOD_ID);

    public static final RegistryObject<CreativeModeTab> GEOSPACE = TABS.register("geospace", () ->
            CreativeModeTab.builder(CreativeModeTab.Row.TOP, 0)
                    .title(Component.translatable("itemGroup.geospace.main"))
                    .icon(() -> new ItemStack(SpaceSatellites.SAT_DYSON_RELAY.get()))
                    .build());

    private static boolean started;

    private SpaceCreativeTab() {}

    public static synchronized void init() {
        if (started) return;
        started = true;
        Tabs.modifyEntries(GEOSPACE.getKey(), entries -> {
            Map<Item, List<ItemStack>> seen = new IdentityHashMap<>();
            // 1. Contenu GeoSpace déjà ordonné par famille dans les onglets GeoNTM
            for (GeoNtmTab tab : GROUP_ORDER) {
                for (ItemStack stack : ModTabs.displayStacks(ModTabs.get(tab).getKey())) {
                    if (stack.isEmpty()) continue;
                    ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
                    if (id == null || !NtmSpace.MOD_ID.equals(id.getNamespace())) continue;
                    acceptUnique(seen, entries, stack.copy());
                }
            }
            // 2. Reste des items GeoSpace (œufs d'apparition, cultures, objets spéciaux)
            for (Item item : BuiltInRegistries.ITEM) {
                if (item == Items.AIR || seen.containsKey(item)) continue;
                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id == null || !NtmSpace.MOD_ID.equals(id.getNamespace())) continue;
                ItemStack stack = new ItemStack(item);
                if (!stack.isEmpty()) acceptUnique(seen, entries, stack);
            }
        });
    }

    private static void acceptUnique(Map<Item, List<ItemStack>> seen, Tabs.Entries entries, ItemStack stack) {
        List<ItemStack> existing = seen.computeIfAbsent(stack.getItem(), ignored -> new ArrayList<>(1));
        for (ItemStack prev : existing) {
            if (ItemStacks.sameItemAndData(prev, stack)) return;
        }
        existing.add(stack);
        entries.accept(stack);
    }
}
