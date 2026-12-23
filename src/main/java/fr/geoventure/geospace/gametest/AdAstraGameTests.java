package fr.geoventure.geospace.gametest;

//? if neoforge {
import com.mojang.serialization.Dynamic;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geospace.platform.neoforge.AdAstraAliases;
import fr.geoventure.geospace.platform.neoforge.LegacyContents;
import fr.geoventure.geospace.platform.neoforge.LegacyWreck;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.Identifier;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.fml.ModList;

/** Les biens d'Ad Astra écrits en 1.20.1 se relisent sous leur équivalent (table {@code compat/adastra.txt}). */
public final class AdAstraGameTests {

    private static final GameTests.Suite TESTS = SpaceGameTests.TESTS;

    public static final GameTests.Function TABLE = TESTS.function("ad_astra_aliases_resolve", 20, () -> AdAstraGameTests::table);
    public static final GameTests.Function ITEMS = TESTS.function("ad_astra_items_load", 20, () -> AdAstraGameTests::items);
    public static final GameTests.Function BLOCKS = TESTS.function("ad_astra_blocks_load", 20, () -> AdAstraGameTests::blocks);
    public static final GameTests.Function WRECK = TESTS.function("ad_astra_rocket_returns_its_hold", 60, 4, () -> AdAstraGameTests::wreck);
    public static final GameTests.Function MACHINE = TESTS.function("ad_astra_machine_returns_its_contents", 60, 4, () -> AdAstraGameTests::machine);

    private AdAstraGameTests() {}

    static void init() {}

    private static void table(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (AdAstraAliases.Line l : AdAstraAliases.table()) {
            if (!seen.add(l.kind() + l.from())) errors.add("en double : " + l.from());
            String mod = l.to().getNamespace();
            if (!mod.equals("minecraft") && !ModList.get().isLoaded(mod)) continue; // GeoWarfare, facultatif
            Registry<?> registry = switch (l.kind()) {
                case "b" -> BuiltInRegistries.BLOCK;
                case "i" -> BuiltInRegistries.ITEM;
                case "f" -> BuiltInRegistries.FLUID;
                case "e" -> BuiltInRegistries.ENTITY_TYPE;
                default -> throw new IllegalStateException(l.toString());
            };
            if (!registry.keySet().contains(l.to())) errors.add("cible absente : " + l);
            else if (registry.getOptional(l.from()).filter(v -> v == registry.getValue(l.to())).isEmpty()) errors.add("alias sans effet : " + l);
        }
        if (seen.size() < 770) errors.add("table tronquée : " + seen.size());
        done(helper, errors);
    }

    private static void items(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        CompoundTag box = tag("{Items:[{Slot:0b,id:'ad_astra:desh_ingot',Count:12b},"
                + "{Slot:1b,id:'ad_astra:netherite_space_helmet',Count:1b,tag:{Damage:5,Enchantments:[{id:'minecraft:protection',lvl:3s}]}}]}");
        List<ItemStack> read = LegacyContents.read(box.getListOrEmpty("Items"), helper.getLevel().registryAccess());
        if (read.size() != 2) errors.add("objets lus : " + read);
        else {
            if (!is(read.get(0), "geontm:ingot_desh") || read.get(0).getCount() != 12) errors.add("desh : " + read.get(0));
            ItemStack helmet = read.get(1);
            if (!is(helmet, "minecraft:netherite_helmet") || helmet.getDamageValue() != 5 || !helmet.isEnchanted()) errors.add("casque : " + helmet);
        }
        done(helper, errors);
    }

    private static void blocks(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        block(errors, "{id:'ad_astra:steel_block'}", "geontm:block_steel");
        block(errors, "{id:'ad_astra:glacian_door',properties:{facing:'east',half:'upper',hinge:'left',open:'false',powered:'false'}}", "minecraft:birch_door");
        block(errors, "{id:'ad_astra:compressor',properties:{facing:'north',lit:'true',powered:'false'}}", "minecraft:piston");
        block(errors, "{id:'ad_astra:launch_pad',properties:{part:'center'}}", "geontm:steel_grate");
        // Un bloc posé tient seul : jamais un multibloc, dont il manquerait le reste.
        for (AdAstraAliases.Line l : AdAstraAliases.table()) {
            if (!l.kind().equals("b") || !BuiltInRegistries.BLOCK.containsKey(l.to())) continue;
            String type = BuiltInRegistries.BLOCK.getValue(l.to()).getClass().getName();
            for (Class<?> c = BuiltInRegistries.BLOCK.getValue(l.to()).getClass(); c != null; c = c.getSuperclass())
                if (c.getSimpleName().equals("BlockDummyable")) errors.add("multibloc : " + l + " " + type);
        }
        done(helper, errors);
    }

    /** Une fusée telle que l'écrit la 1.20.1, passée par la mise à niveau d'un chunk d'entités, puis par une sauvegarde. */
    private static void wreck(GameTestHelper helper) {
        List<String> errors = new ArrayList<>();
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        CompoundTag chunk = tag("{DataVersion:3465,Position:[I;0,0],Entities:[{id:'ad_astra:tier_1_rocket',Pos:[" + (at.getX() + 0.5) + "d," + at.getY() + "d,"
                + (at.getZ() + 0.5) + "d],Motion:[0d,0d,0d],Rotation:[0f,0f],Inventory:[{id:'ad_astra:steel_plate',Count:7b},{id:'minecraft:bread',Count:3b}]}]}");
        Tag fixed = DataFixers.getDataFixer().update(References.ENTITY_CHUNK, new Dynamic<Tag>(NbtOps.INSTANCE, chunk), 3465,
                SharedConstants.getCurrentVersion().dataVersion().version()).getValue();
        CompoundTag saved = ((CompoundTag) fixed).getListOrEmpty("Entities").getCompoundOrEmpty(0);
        Entity first = EntityType.loadEntityRecursive(saved, level, new net.minecraft.world.entity.EntitySpawnRequest(EntitySpawnReason.LOAD, false), e -> e);
        if (!(first instanceof LegacyWreck wreck)) {
            done(helper, List.of("entité lue : " + first + " depuis " + saved));
            return;
        }
        if (wreck.contents().size() != 3) errors.add("soute : " + wreck.contents());
        level.addFreshEntity(wreck);
        helper.runAfterDelay(5, () -> {
            var found = level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(3));
            for (String id : List.of("geospace:rp_c_20", "geontm:plate_steel", "minecraft:bread"))
                if (found.stream().noneMatch(i -> is(i.getItem(), id))) errors.add("non rendu : " + id);
            if (!wreck.isRemoved()) errors.add("l'épave reste");
            found.forEach(Entity::discard);
            done(helper, errors);
        });
    }

    /** Le bloc-entité d'une machine, tel que le chunk de la 1.20.1 le contient. */
    private static void machine(GameTestHelper helper) {
        var level = helper.getLevel();
        BlockPos at = helper.absolutePos(new BlockPos(1, 2, 1));
        fr.geoventure.geocore.data.RetiredBlockEntities.collect(level, List.of(tag("{id:'ad_astra:coal_generator',x:" + at.getX() + ",y:" + at.getY() + ",z:" + at.getZ()
                + ",Energy:500L,Items:[{Slot:0b,id:'minecraft:coal',Count:40b},{Slot:1b,id:'ad_astra:steel_plate',Count:7b}]}")));
        helper.runAfterDelay(5, () -> {
            List<String> errors = new ArrayList<>();
            var found = level.getEntitiesOfClass(ItemEntity.class, new net.minecraft.world.phys.AABB(at).inflate(3));
            if (found.stream().noneMatch(i -> is(i.getItem(), "minecraft:coal") && i.getItem().getCount() == 40)) errors.add("charbon : " + found);
            if (found.stream().noneMatch(i -> is(i.getItem(), "geontm:plate_steel") && i.getItem().getCount() == 7)) errors.add("plaques : " + found);
            if (found.size() != 2) errors.add("objets en trop : " + found);
            found.forEach(Entity::discard);
            done(helper, errors);
        });
    }

    private static void block(List<String> errors, String snbt, String expected) {
        BlockState state = BlockState.CODEC.parse(NbtOps.INSTANCE, tag(snbt)).resultOrPartial().orElse(null);
        if (state == null || !BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals(expected)) errors.add(snbt + " → " + state);
    }

    private static boolean is(ItemStack stack, String id) {
        return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(Identifier.parse(id));
    }

    private static CompoundTag tag(String snbt) {
        try {
            return TagParser.parseCompoundFully(snbt);
        } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
            throw new IllegalArgumentException(snbt, e);
        }
    }

    private static void done(GameTestHelper helper, List<String> errors) {
        if (errors.isEmpty()) helper.succeed();
        else helper.fail(errors.size() + " : " + String.join(" | ", errors.subList(0, Math.min(40, errors.size()))));
    }
}
//?}
