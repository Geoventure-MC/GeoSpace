package fr.geoventure.geospace.gametest.despaceimport;

import fr.geoventure.geontm.deimport.engine.DeCtx;
import fr.geoventure.geontm.deimport.source.de7.ChunkConverter;
import fr.geoventure.geontm.delegacy.de7.Walker;
import fr.geoventure.geontm.gametest.deimport.DeFixtures;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.gametest.GameTests;
import java.io.IOException;
import java.nio.file.Path;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

/** DE: Space content NTM: Space no longer has: refunded or parked, never loaded as an unknown id. */
@EventBusSubscriber(modid = NtmSpace.MOD_ID)
public final class DeSpaceRemovedGameTests {
    static final GameTests.Suite TESTS = GameTests.suite(NtmSpace.MOD_ID);

    static {
        TESTS.function("despace_removed_htrf4", 20, () -> DeSpaceRemovedGameTests::htrf4);
    }

    private DeSpaceRemovedGameTests() {}

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        GameTests.register(event, TESTS);
    }

    /** hbm-space dropped the HTR-F4: a placed one is refunded with its contents, a stack is parked. */
    private static void htrf4(GameTestHelper helper) {
        Path world = DeSpaceImportGameTests.tempWorld();
        try {
            BlockPos core = new BlockPos(4, 70, 4);
            CompoundTag chunk = DeFixtures.emptyChunk(0, 0);
            DeFixtures.setBlock(chunk, core, DeFixtures.block("hbmspace:machine_htrf4"));
            CompoundTag be = DeFixtures.blockEntity("hbmspace:machine_htrf4", core);
            be.put("inventory", DeFixtures.inventory(DeFixtures.slot(0, DeFixtures.stack("geontm:ingot_steel", 3))));
            DeFixtures.addBlockEntity(chunk, be);
            DeCtx ctx = DeSpaceImportGameTests.ctx(world);
            CompoundTag converted = new ChunkConverter(ctx, "geospace:orbit").convert(chunk);
            String out = converted.toString();
            helper.assertTrue(!out.contains("machine_htrf4"), "no HTR-F4 is left in the chunk: " + out);
            helper.assertTrue(ctx.report.get("blocks refunded") == 1, "the HTR-F4 is refunded: " + ctx.report.get("blocks refunded"));
            int steel = 0;
            for (Tag t : converted.getList("block_entities", Tag.TAG_COMPOUND)) {
                CompoundTag chest = (CompoundTag) t;
                if (!chest.getString("id").equals("minecraft:chest")) continue;
                for (Tag i : chest.getList("Items", Tag.TAG_COMPOUND)) {
                    CompoundTag stack = (CompoundTag) i;
                    if (stack.getString("id").equals("geontm:ingot_steel")) steel += stack.getInt("count");
                }
            }
            helper.assertTrue(steel == 3, "its 3 steel ingots are in the refund chest: " + out);
            helper.assertTrue(!new Walker(ctx).stacks().convert(DeFixtures.stack("hbmspace:machine_htrf4", 1), "test"),
                    "an HTR-F4 stack is parked");
        } catch (IOException e) {
            throw new IllegalStateException(e);
        } finally {
            DeSpaceImportGameTests.delete(world);
        }
        helper.succeed();
    }
}
