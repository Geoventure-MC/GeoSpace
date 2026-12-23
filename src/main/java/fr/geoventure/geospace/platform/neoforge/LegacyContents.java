package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
import com.mojang.serialization.Dynamic;
import fr.geoventure.geocore.data.RetiredBlockEntities;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;

/**
 * Rend les objets rangés dans les machines d'Ad Astra : leur bloc-entité n'existe plus, son contenu serait perdu au premier
 * chargement du chunk. Les objets sont posés à la place de la machine et ne disparaissent pas avec le temps.
 */
public final class LegacyContents {

    private static final int DATA_VERSION_1_20_1 = 3465;

    private LegacyContents() {}

    static void init() {
        RetiredBlockEntities.register("ad_astra", (level, pos, tag) -> drop(level, pos.getX() + 0.5, pos.getY() + 1.0, pos.getZ() + 0.5,
                read(tag.getListOrEmpty("Items"), level.registryAccess())));
    }

    static void drop(ServerLevel level, double x, double y, double z, List<ItemStack> stacks) {
        for (ItemStack stack : stacks) {
            ItemEntity item = new ItemEntity(level, x, y, z, stack, 0, 0, 0);
            item.setUnlimitedLifetime();
            level.addFreshEntity(item);
        }
    }

    /** Les objets d'une liste écrite en 1.20.1 ({@code id}, {@code Count}, {@code tag}) ou déjà convertie. */
    public static List<ItemStack> read(ListTag list, HolderLookup.Provider lookup) {
        List<ItemStack> out = new ArrayList<>();
        for (Tag entry : list) {
            if (!(entry instanceof CompoundTag tag)) continue;
            Tag fixed = tag;
            if (tag.contains("Count")) fixed = DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<Tag>(NbtOps.INSTANCE, tag.copy()),
                    DATA_VERSION_1_20_1, SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
            ItemStack.OPTIONAL_CODEC.parse(lookup.createSerializationContext(NbtOps.INSTANCE), fixed)
                    .resultOrPartial(err -> fr.geoventure.geospace.NtmSpace.LOG.warn("Objet d'Ad Astra illisible, {} : {}", err, tag))
                    .filter(s -> !s.isEmpty()).ifPresent(out::add);
        }
        return out;
    }
}
//?}
