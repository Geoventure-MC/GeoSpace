package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
import com.mojang.serialization.Dynamic;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Rend les objets rangés dans les machines d'Ad Astra : leur bloc-entité n'existe plus, son contenu serait perdu au premier
 * chargement du chunk. Les objets sont posés à la place de la machine et ne disparaissent pas avec le temps.
 */
public final class LegacyContents {

    private static final int DATA_VERSION_1_20_1 = 3465;

    private record Drop(ServerLevel level, BlockPos pos, List<ItemStack> stacks) {}

    private static final List<Drop> PENDING = new ArrayList<>();

    private LegacyContents() {}

    static void init() {
        NeoForge.EVENT_BUS.addListener((ChunkDataEvent.Load e) -> {
            if (!(e.getChunk() instanceof LevelChunk chunk) || !(chunk.getLevel() instanceof ServerLevel level)) return;
            for (CompoundTag tag : e.getData().blockEntities()) {
                if (!tag.getStringOr("id", "").startsWith("ad_astra:")) continue;
                chunk.markUnsaved(); // sans quoi l'ancien contenu serait relu, et rendu, à chaque chargement
                List<ItemStack> stacks = read(tag.getListOrEmpty("Items"), level.registryAccess());
                if (!stacks.isEmpty()) PENDING.add(new Drop(level,
                        new BlockPos(tag.getIntOr("x", 0), tag.getIntOr("y", 0), tag.getIntOr("z", 0)), stacks));
            }
        });
        // Pas pendant le chargement du chunk : une entité ajoutée là pourrait en charger un autre.
        NeoForge.EVENT_BUS.addListener((ServerTickEvent.Post e) -> {
            if (PENDING.isEmpty()) return;
            List<Drop> drops = List.copyOf(PENDING);
            PENDING.clear();
            for (Drop d : drops) drop(d.level(), d.pos().getX() + 0.5, d.pos().getY() + 1.0, d.pos().getZ() + 0.5, d.stacks());
        });
        NeoForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> PENDING.clear());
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
