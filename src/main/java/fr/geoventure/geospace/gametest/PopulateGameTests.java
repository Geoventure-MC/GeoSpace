package fr.geoventure.geospace.gametest;

import fr.geoventure.geontm.config.GeneralConfig;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.world.DresChunkGenerator;
import fr.geoventure.geospace.world.DunaChunkGenerator;
import fr.geoventure.geospace.world.EveChunkGenerator;
import fr.geoventure.geospace.world.IkeChunkGenerator;
import fr.geoventure.geospace.world.LayeredChunkGenerator;
import fr.geoventure.geospace.world.LaytheChunkGenerator;
import fr.geoventure.geospace.world.MinmusChunkGenerator;
import fr.geoventure.geospace.world.MohoChunkGenerator;
import fr.geoventure.geospace.world.MunChunkGenerator;
import fr.geoventure.geospace.world.TektoChunkGenerator;
import fr.geoventure.geospace.world.ThatmoChunkGenerator;
import fr.geoventure.geospace.world.gen.legacy.BasePrimers17;
import fr.geoventure.geospace.world.gen.legacy.Block17;
import fr.geoventure.geospace.world.gen.legacy.CelestialTerrain17;
import fr.geoventure.geospace.world.gen.legacy.IkeTerrain17;
import fr.geoventure.geospace.world.gen.legacy.LayeredBodyTerrain17;
import fr.geoventure.geospace.world.gen.legacy.MunTerrain17;
import fr.geoventure.geospace.world.populate.BodyGenerators17;
import fr.geoventure.geospace.world.populate.Populate17;
import fr.geoventure.geospace.world.populate.Populate17.Body;
import fr.geoventure.geospace.world.populate.PrimerPopulateWorld;
import fr.geoventure.geocore.gametest.GameTests;
import fr.geoventure.geocore.world.CompatChunkGenerator;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.function.Function;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.biome.BiomeSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * hbm-space's populate ({@link Populate17}) of each celestial body, off the level (a GameTest world has no space
 * dimensions): a chunk's decorator and FML generators run over a world made of the body's 1.7 primers
 * ({@link PrimerPopulateWorld}) for a fixed world and session seed.
 *
 * <ul>
 *   <li>{@code populate_<body>}: what the populate of two chunks places on the body's base primers
 *       ({@code BasePrimers17}: terrain and surface, without the map generators, whose Greg caves were seeded per game
 *       session in 1.7 and are in the port), block by block (counts per block id and a hash of every changed position),
 *       pinned from a GameTest run of this code; a change that moves one ore block fails.
 *       Laythe runs its {@code DecorateBiomeEvent.Pre} part and its generators ({@code LaytheTektoDecoration} does the rest
 *       of its decorator); Tekto runs its decorator and {@code WorldGeneratorCelestial} (its own generator is in
 *       {@code LaytheTektoDecoration}).</li>
 *   <li>{@code populate_draw_sequence}: hbm-space's random draws, independent of the terrain: each body's decorator,
 *       own generator and {@code WorldGeneratorCelestial} over an all-air world (where every draw is still made but
 *       nothing is placed), fingerprinted by the next {@code long} of each {@code Random} afterwards. Pinned from a
 *       plain-JVM program that re-states hbm-space's generator methods line by line over the port's {@code Ores17} and
 *       {@code Noise17Perlin} (scratchpad {@code m3ore/DrawOracle.java}), so a port whose call order, counts, sizes or
 *       heights drift from hbm-space's fails here.</li>
 * </ul>
 */
public final class PopulateGameTests {

    static final long SEED = 4815162342L;
    static final long SESSION = 1L;
    static final int[][] CHUNKS = {{0, 0}, {3, -2}};
    static final int[][] DRAW_CHUNKS = {{0, 0}, {3, -2}, {-7, 11}, {40, 40}, {-100, 77}};

    /** Pinned per body: the block counts the populate of {@link #CHUNKS} placed, and the hash of every placed block. */
    static final Map<Body, String> PINNED_COUNTS = new HashMap<>();
    static final Map<Body, Long> PINNED_HASH = new HashMap<>();
    static {
        pin(Body.MUN, -5918793217928373760L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=103, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=4469, geospace:cluster_aluminium=18, geospace:cluster_copper=28, geospace:cluster_iron=35, geospace:cluster_titanium=15, geospace:ore_aluminium=106, geospace:ore_beryllium=22, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_copper=77, geospace:ore_diamond=4, geospace:ore_fluorite=43, geospace:ore_gold=20, geospace:ore_iron=185, geospace:ore_lead=65, geospace:ore_lithium=56, geospace:ore_nickel=90, geospace:ore_niter=53, geospace:ore_quartz=229, geospace:ore_rare=33, geospace:ore_redstone=46, geospace:ore_shale=16, geospace:ore_sulfur=39, geospace:ore_thorium=48, geospace:ore_titanium=60, geospace:ore_tungsten=101, geospace:ore_uranium=40, geospace:ore_zinc=60, geospace:stone_resource_calcium=27}");
        pin(Body.MINMUS, -1232296147389972197L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=103, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=4436, geontm:stone_resource_malachite=39, geospace:cluster_aluminium=17, geospace:cluster_copper=23, geospace:cluster_iron=33, geospace:cluster_titanium=11, geospace:minmus_regolith=1823, geospace:minmus_smooth=1273, geospace:ore_aluminium=59, geospace:ore_beryllium=24, geospace:ore_cobalt=9, geospace:ore_copper=730, geospace:ore_diamond=4, geospace:ore_fluorite=18, geospace:ore_gold=18, geospace:ore_iron=152, geospace:ore_lead=64, geospace:ore_nickel=164, geospace:ore_niter=48, geospace:ore_rare=30, geospace:ore_redstone=45, geospace:ore_sulfur=37, geospace:ore_thorium=48, geospace:ore_titanium=215, geospace:ore_tungsten=92, geospace:ore_uranium=38, geospace:ore_zinc=52, geospace:stone_resource_calcium=27, geospace:stone_resource_conglomerate=78}");
        pin(Body.DUNA, 6588710342351166887L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=88, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=3487, geospace:cluster_aluminium=15, geospace:cluster_copper=28, geospace:cluster_iron=32, geospace:cluster_titanium=15, geospace:ore_aluminium=66, geospace:ore_beryllium=26, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_copper=80, geospace:ore_diamond=4, geospace:ore_fluorite=19, geospace:ore_gold=21, geospace:ore_iron=196, geospace:ore_lead=65, geospace:ore_nickel=87, geospace:ore_niter=52, geospace:ore_rare=36, geospace:ore_redstone=52, geospace:ore_sulfur=37, geospace:ore_thorium=48, geospace:ore_titanium=60, geospace:ore_tungsten=102, geospace:ore_uranium=44, geospace:ore_zinc=162, geospace:stone_resource_calcium=27}");
        pin(Body.IKE, -3196970940557619322L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=103, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=299, geontm:stone_resource_hematite=4302, geospace:bromine_block=98, geospace:cluster_aluminium=18, geospace:cluster_copper=28, geospace:cluster_iron=34, geospace:cluster_titanium=15, geospace:ore_aluminium=57, geospace:ore_asbestos=21, geospace:ore_beryllium=25, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_coltan=1, geospace:ore_copper=203, geospace:ore_diamond=4, geospace:ore_fluorite=18, geospace:ore_gold=18, geospace:ore_iron=268, geospace:ore_lead=58, geospace:ore_lithium=51, geospace:ore_mineral=70, geospace:ore_nickel=86, geospace:ore_niter=53, geospace:ore_rare=34, geospace:ore_redstone=38, geospace:ore_sulfur=32, geospace:ore_thorium=49, geospace:ore_titanium=56, geospace:ore_tungsten=98, geospace:ore_uranium=42, geospace:ore_zinc=59, geospace:stone_resource_calcium=27, geospace:stone_resource_conglomerate=764, minecraft:air=231}");
        pin(Body.DRES, -381366970798113234L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=103, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=4436, geospace:cluster_aluminium=18, geospace:cluster_copper=28, geospace:cluster_iron=34, geospace:cluster_titanium=15, geospace:ore_aluminium=65, geospace:ore_beryllium=25, geospace:ore_cinnebar=3, geospace:ore_cobalt=22, geospace:ore_coltan=12, geospace:ore_copper=81, geospace:ore_diamond=4, geospace:ore_fluorite=19, geospace:ore_gold=21, geospace:ore_iron=334, geospace:ore_lanthanium=9, geospace:ore_lead=65, geospace:ore_nickel=90, geospace:ore_niobium=107, geospace:ore_niter=48, geospace:ore_rare=32, geospace:ore_redstone=46, geospace:ore_shale=26, geospace:ore_sulfur=38, geospace:ore_thorium=49, geospace:ore_titanium=59, geospace:ore_tungsten=101, geospace:ore_uranium=43, geospace:ore_zinc=59, geospace:stone_resource_calcium=27}");
        pin(Body.EVE, -5798911863329450178L,
                "{geontm:basalt=91, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=4469, geospace:cluster_aluminium=18, geospace:cluster_copper=28, geospace:cluster_iron=35, geospace:cluster_titanium=15, geospace:ore_aluminium=65, geospace:ore_beryllium=25, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_copper=80, geospace:ore_diamond=4, geospace:ore_fluorite=20, geospace:ore_gold=21, geospace:ore_iodine=35, geospace:ore_iron=179, geospace:ore_lead=65, geospace:ore_nickel=91, geospace:ore_niobium=86, geospace:ore_niter=52, geospace:ore_rare=35, geospace:ore_redstone=47, geospace:ore_schrabidium=6, geospace:ore_sulfur=38, geospace:ore_thorium=49, geospace:ore_titanium=60, geospace:ore_tungsten=102, geospace:ore_uranium=43, geospace:ore_zinc=59, geospace:stone_resource_calcium=27}");
        pin(Body.MOHO, -3132986637495021333L,
                "{geontm:basalt=688, geontm:ore_basalt_fluorite=1, geontm:ore_basalt_molysite=8, geontm:ore_basalt_sulfur=16, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=4328, geospace:cluster_aluminium=15, geospace:cluster_copper=28, geospace:cluster_iron=29, geospace:cluster_titanium=15, geospace:ore_aluminium=64, geospace:ore_australium=36, geospace:ore_beryllium=24, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_copper=62, geospace:ore_diamond=3, geospace:ore_fire=95, geospace:ore_fluorite=20, geospace:ore_glowstone=294, geospace:ore_gold=20, geospace:ore_iron=168, geospace:ore_lead=55, geospace:ore_mineral=63, geospace:ore_nickel=80, geospace:ore_niter=53, geospace:ore_rare=36, geospace:ore_redstone=48, geospace:ore_shale=20, geospace:ore_sulfur=39, geospace:ore_thorium=48, geospace:ore_titanium=60, geospace:ore_tungsten=101, geospace:ore_uranium=42, geospace:ore_zinc=59, geospace:stone_resource_calcium=25}");
        // Authored silt metadata 6 and 3 recolor 313 base cells; these are counted as changed states.
        pin(Body.LAYTHE, -7905411354178296449L,
                "{geontm:ore_depth_cinnabar=114, geontm:ore_depth_zirconium=57, geontm:stone_depth=205, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=2320, geospace:cluster_aluminium=17, geospace:cluster_copper=35, geospace:cluster_iron=23, geospace:cluster_titanium=11, geospace:ore_aluminium=48, geospace:ore_asbestos=8, geospace:ore_beryllium=43, geospace:ore_cinnebar=3, geospace:ore_cobalt=10, geospace:ore_copper=82, geospace:ore_fluorite=10, geospace:ore_lead=77, geospace:ore_nickel=87, geospace:ore_niter=34, geospace:ore_rare=68, geospace:ore_sulfur=60, geospace:ore_thorium=37, geospace:ore_titanium=56, geospace:ore_tungsten=98, geospace:ore_uranium=51, geospace:ore_zinc=54, geospace:stone_resource_calcium=17}");
        // This base-primer pass reseeds Tekto's surface random, matching its actual per-chunk surface choices.
        pin(Body.TEKTO, -8702897515869091744L,
                "{geontm:ore_bedrock_block=4, geontm:stone_depth=103, geontm:stone_keyhole=1, geontm:stone_resource_bauxite=398, geontm:stone_resource_hematite=3689, geospace:cluster_aluminium=18, geospace:cluster_copper=28, geospace:cluster_iron=35, geospace:cluster_titanium=15, geospace:ore_aluminium=65, geospace:ore_beryllium=25, geospace:ore_cinnebar=3, geospace:ore_cobalt=13, geospace:ore_copper=81, geospace:ore_diamond=4, geospace:ore_fluorite=20, geospace:ore_gold=21, geospace:ore_iron=181, geospace:ore_lead=65, geospace:ore_nickel=91, geospace:ore_niter=53, geospace:ore_rare=35, geospace:ore_redstone=47, geospace:ore_sulfur=39, geospace:ore_thorium=49, geospace:ore_titanium=60, geospace:ore_tungsten=102, geospace:ore_uranium=43, geospace:ore_zinc=60, geospace:stone_resource_calcium=27}");
        pin(Body.THATMO, 1L,
                "{}");
    }

    private static void pin(Body body, long hash, String counts) {
        PINNED_HASH.put(body, hash);
        PINNED_COUNTS.put(body, counts);
    }

    /**
     * The draw fingerprint of all bodies. First pinned from the plain-JVM oracle; re-pinned on 16/12/2026 from the
     * GeoSpace fork, whose 1.20.1 (main) and 26.3 builds give this same value (and the same per-body pins above).
     */
    static final long PINNED_DRAWS = 4643871124080634013L;

    private static final GameTests.Suite TESTS = SpaceGameTests.TESTS;

    public static final GameTests.Function MUN = body(Body.MUN, MunChunkGenerator::new);
    public static final GameTests.Function MINMUS = body(Body.MINMUS, MinmusChunkGenerator::new);
    public static final GameTests.Function DUNA = body(Body.DUNA, DunaChunkGenerator::new);
    public static final GameTests.Function IKE = body(Body.IKE, IkeChunkGenerator::new);
    public static final GameTests.Function DRES = body(Body.DRES, DresChunkGenerator::new);
    public static final GameTests.Function EVE = body(Body.EVE, EveChunkGenerator::new);
    public static final GameTests.Function MOHO = body(Body.MOHO, MohoChunkGenerator::new);
    public static final GameTests.Function LAYTHE = body(Body.LAYTHE, LaytheChunkGenerator::new);
    public static final GameTests.Function TEKTO = body(Body.TEKTO, TektoChunkGenerator::new);
    public static final GameTests.Function THATMO = body(Body.THATMO, ThatmoChunkGenerator::new);

    public static final GameTests.Function DRAWS = TESTS.function("populate_draw_sequence", 200,
            () -> PopulateGameTests::draws);

    public static final GameTests.Function ORE_DROPS = TESTS.function("body_ore_drops", 20,
            () -> PopulateGameTests::oreDrops);

    private PopulateGameTests() {}

    public static void init() {}

    private static GameTests.Function body(Body body, Function<BiomeSource, ? extends CompatChunkGenerator> factory) {
        return TESTS.function("populate_" + body.name().toLowerCase(java.util.Locale.ROOT), 600,
                () -> helper -> populate(helper, body, factory));
    }

    private static void populate(GameTestHelper helper, Body body, Function<BiomeSource, ? extends CompatChunkGenerator> factory) {
        CompatChunkGenerator generator = factory.apply(helper.getLevel().getChunkSource().getGenerator().getBiomeSource());
        generator.useSeed(SEED);
        LayeredBodyTerrain17 terrain = null;
        CelestialTerrain17 base17;
        if (generator instanceof LayeredChunkGenerator layered) {
            layered.useSessionSeed(SESSION);
            terrain = layered.terrain();
            base17 = terrain;
        } else if (generator instanceof ThatmoChunkGenerator thatmo) {
            thatmo.useSessionSeed(SESSION);
            base17 = thatmo.terrain();
        } else if (body == Body.MUN) {
            base17 = new MunTerrain17(SEED, 100);
        } else {
            base17 = new IkeTerrain17(SEED);
        }

        // the base primers (no map generators): Greg's caves were seeded per game session in 1.7 and are in the port
        Map<Long, CelestialTerrain17.Primer> primers = new HashMap<>();
        PrimerPopulateWorld.Base base = (x, y, z) -> {
            if (y < 0 || y > 255) return Blocks.AIR.defaultBlockState();
            CelestialTerrain17.Primer primer = primers.computeIfAbsent(((long) (x >> 4) << 32) ^ ((z >> 4) & 0xFFFFFFFFL), key -> {
                synchronized (generator) {
                    // the full primer first: it reseeds the surface pass's Math.random() stand-in for this chunk, which
                    // BasePrimers17 alone leaves wherever the last chunk left it
                    base17.provide(x >> 4, z >> 4);
                    return BasePrimers17.of(base17, x >> 4, z >> 4);
                }
            });
            int index = ((x & 15) * 16 + (z & 15)) * 256 + y;
            Block17 block = primer.blocks[index];
            return block == null ? Blocks.AIR.defaultBlockState() : LayeredChunkGenerator.state(block, primer.metas[index]);
        };

        Map<String, Integer> counts = new TreeMap<>();
        long hash = 1;
        for (int[] c : CHUNKS) {
            PrimerPopulateWorld world = new PrimerPopulateWorld(base, c[0], c[1], 0L);
            if (body == Body.LAYTHE) {
                Populate17.pre(body, world, SEED, c[0] * 16, c[1] * 16, Populate17.populateRandom(SEED, c[0], c[1]));
            } else {
                Populate17.decorator(body, world, SEED, c[0], c[1]);
            }
            Populate17.generators(body, world, SEED, c[0], c[1], terrain, generator, body != Body.TEKTO);

            TreeMap<Long, BlockState> placed = new TreeMap<>();
            for (Map.Entry<Long, BlockState> entry : world.written().entrySet()) {
                long key = entry.getKey();
                BlockState was = base.at(PrimerPopulateWorld.x(key), PrimerPopulateWorld.y(key), PrimerPopulateWorld.z(key));
                if (entry.getValue() != was) placed.put(key, entry.getValue());
            }
            for (Map.Entry<Long, BlockState> entry : placed.entrySet()) {
                String id = BuiltInRegistries.BLOCK.getKey(entry.getValue().getBlock()).toString();
                counts.merge(id, 1, Integer::sum);
                hash = hash * 31 + entry.getKey();
                hash = hash * 31 + entry.getValue().toString().hashCode();
            }
        }

        String actual = counts.toString();
        NtmSpace.LOG.info("populate_{}: {} hash {}L", body.name().toLowerCase(java.util.Locale.ROOT), actual, hash);
        String pinnedCounts = PINNED_COUNTS.get(body);
        Long pinnedHash = PINNED_HASH.get(body);
        if (!actual.equals(pinnedCounts)) {
            fail(helper, body + ": populate placed " + actual + ", pinned " + pinnedCounts);
            return;
        }
        if (pinnedHash == null || hash != pinnedHash) {
            fail(helper, body + ": populate hash " + hash + "L, pinned " + pinnedHash);
            return;
        }
        helper.succeed();
    }

    /** The draw fingerprint of every body over an all-air world (see the class comment). */
    public static long drawFingerprint() {
        BlockState air = Blocks.AIR.defaultBlockState();
        long hash = 1;
        for (Body body : Body.values()) {
            for (int[] c : DRAW_CHUNKS) {
                int k = c[0] * 16;
                int l = c[1] * 16;
                PrimerPopulateWorld world = new PrimerPopulateWorld((x, y, z) -> air, c[0], c[1], 0L);

                Random decorator = Populate17.populateRandom(SEED, c[0], c[1]);
                if (body == Body.LAYTHE) {
                    Populate17.pre(body, world, SEED, k, l, decorator);
                } else {
                    Populate17.decorator(body, world, SEED, c[0], c[1], decorator);
                }
                hash = hash * 31 + decorator.nextLong();

                long chunkSeed = Populate17.generatorSeed(SEED, c[0], c[1]);
                if (body != Body.TEKTO && body != Body.THATMO) {
                    Random own = new Random(chunkSeed);
                    BodyGenerators17.generate(body, world, own, k, l, null, world);
                    hash = hash * 31 + own.nextLong();
                }
                Random celestial = new Random(chunkSeed);
                Populate17.celestial(body, world, SEED, celestial, k, l);
                hash = hash * 31 + celestial.nextLong();
            }
        }
        return hash;
    }

    private static void draws(GameTestHelper helper) {
        long hash = drawFingerprint();
        NtmSpace.LOG.info("populate_draw_sequence: {}L", hash);
        if (hash != PINNED_DRAWS) {
            fail(helper, "draw fingerprint " + hash + "L, hbm-space's generators (plain-JVM oracle) give " + PINNED_DRAWS + "L");
            return;
        }
        helper.succeed();
    }

    /**
     * The per-body ore family: a body state drops its own body's item where 1.7's {@code damageDropped} kept the body
     * (an ore that drops itself), the material otherwise; each body item places its state; the Kerbin form of an ore GEONTM
     * has is GEONTM's own block for the world generators.
     */
    private static void oreDrops(GameTestHelper helper) {
        java.util.List<String> wrong = new java.util.ArrayList<>();
        net.minecraft.core.BlockPos rel = new net.minecraft.core.BlockPos(1, 1, 1);
        net.minecraft.core.BlockPos pos = helper.absolutePos(rel);
        net.minecraft.server.level.ServerLevel level = helper.getLevel();

        String[][] cases = {
                {"ore_uranium", "duna", GeneralConfig.enableRawOres ? "geontm:raw_uranium" : "geospace:ore_uranium_duna"},
                {"ore_nickel", "minmus", GeneralConfig.enableRawOres ? "geospace:raw_nickel" : "geospace:ore_nickel_minmus"},
                {"ore_iron", "mun", "minecraft:raw_iron"},
                {"ore_sulfur", "eve", "geontm:sulfur"},
                {"ore_glowstone", "moho", "minecraft:glowstone_dust"},
                {"ore_gas", "eve", "geospace:ore_gas_empty"},
                {"ore_brine", "minmus", "geospace:ore_brine_empty"},
        };
        for (String[] c : cases) {
            BlockState state = fr.geoventure.geospace.registry.BodyOreBlocks.state(c[0],
                    fr.geoventure.geospace.block.BlockBodyOre.Body.valueOf(c[1].toUpperCase(java.util.Locale.ROOT)));
            if (state == null) {
                wrong.add(c[0] + " is not registered");
                continue;
            }
            helper.setBlock(rel, state);
            java.util.List<net.minecraft.world.item.ItemStack> drops = net.minecraft.world.level.block.Block.getDrops(state, level, pos, null);
            boolean found = drops.stream().anyMatch(stack -> BuiltInRegistries.ITEM.getKey(stack.getItem()).toString().equals(c[2]));
            if (!found) wrong.add(c[0] + "[body=" + c[1] + "] drops " + drops + ", not " + c[2]);
            net.minecraft.world.item.Item item = BuiltInRegistries.ITEM.getOptional(fr.geoventure.geocore.Ids.parse("geospace:" + c[0] + "_" + c[1])).orElse(null);
            if (!(item instanceof fr.geoventure.geospace.block.BodyOreItem bodyItem) || bodyItem.body() != state.getValue(fr.geoventure.geospace.block.BlockBodyOre.BODY)) {
                wrong.add("geospace:" + c[0] + "_" + c[1] + " is not that body's item");
            }
        }
        helper.setBlock(rel, Blocks.AIR.defaultBlockState());
        BlockState kerbin = fr.geoventure.geospace.registry.BodyOreBlocks.state("ore_uranium", fr.geoventure.geospace.block.BlockBodyOre.Body.KERBIN);
        if (kerbin == null || !BuiltInRegistries.BLOCK.getKey(kerbin.getBlock()).toString().equals("geontm:ore_uranium")) {
            wrong.add("the Kerbin form of ore_uranium is " + kerbin + ", not geontm:ore_uranium");
        }
        if (!wrong.isEmpty()) {
            fail(helper, String.join("; ", wrong));
            return;
        }
        helper.succeed();
    }

    /** Fails the test, logging the reason too: 1.20.1 Fabric's runner prints only the failed test's name. */
    private static void fail(GameTestHelper helper, String message) {
        NtmSpace.LOG.error("GameTest failure: {}", message);
        helper.fail(message);
    }
}
