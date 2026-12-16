package fr.geoventure.geospace.probe;

import fr.geoventure.geocore.gametest.GameTests;
import java.util.ServiceLoader;
import net.minecraft.gametest.framework.GameTestHelper;

/** The probe's GameTests (the geoprobe:* namespace). */
public final class ProbeGameTests {

    public static final GameTests.Suite TESTS = GameTests.suite(ProbeEntry.MOD_ID);

    /** Both addons started: the probe sees NTM: Space's classes and GeoCore ran its entry. */
    public static final GameTests.Function BOTH = TESTS.function("two_addons_loaded", 20, () -> ProbeGameTests::both);

    /**
     * GEONTM's open fluid model: the probe's own vanilla fluid, which GEONTM never registered, is an GEONTM fluid named by its
     * vanilla id; a barrel sending it through an GEONTM duct fills an GEONTM fluid tank.
     */
    public static final GameTests.Function FOREIGN_FLUID = TESTS.function("foreign_fluid_in_ducts", 100,
            () -> ProbeGameTests::foreignFluid);

    /**
     * The probe's datapack: its chemical plant recipe makes the foreign fluid, GEONTM's chem.cobble is removed by its
     * recipe_removals list, and two recipes with neutral conditions load or not on every loader.
     */
    public static final GameTests.Function RECIPES = TESTS.function("probe_recipes", 20, () -> ProbeGameTests::recipes);

    /** Two addons on one hook: the probe's sealed phase runs before NTM: Space's default-phase listener. */
    public static final GameTests.Function ORDER = TESTS.function("hook_phase_order", 20, () -> ProbeGameTests::order);

    private ProbeGameTests() {}

    private static fr.geoventure.geontm.inventory.fluid.FluidType probeGas() {
        net.minecraft.world.level.material.Fluid vanilla = net.minecraft.core.registries.BuiltInRegistries.FLUID
                .getOptional(fr.geoventure.geocore.Ids.of(ProbeEntry.MOD_ID, "probe_gas")).orElseThrow();
        return fr.geoventure.geontm.inventory.fluid.Fluids.fromVanilla(vanilla);
    }

    private static void foreignFluid(GameTestHelper helper) {
        fr.geoventure.geontm.inventory.fluid.FluidType gas = probeGas();
        if (gas == fr.geoventure.geontm.inventory.fluid.Fluids.NONE || !gas.isForeign() || !gas.getRegistryName().equals("geoprobe:probe_gas")
                || fr.geoventure.geontm.inventory.fluid.Fluids.byRegistryName("geoprobe:probe_gas") != gas
                || fr.geoventure.geontm.inventory.fluid.Fluids.byNetworkId(fr.geoventure.geontm.inventory.fluid.Fluids.networkId(gas)) != gas) {
            fail(helper, "the probe's fluid is not an GEONTM fluid by its vanilla id: " + gas);
            return;
        }
        net.minecraft.core.BlockPos tankPos = new net.minecraft.core.BlockPos(4, 2, 4);
        fr.geoventure.geontm.blocks.machine.MachineFluidTank block = fr.geoventure.geontm.blocks.machine.ModMachineBlocks.machine_fluidtank.get();
        helper.setBlock(tankPos, block.defaultBlockState());
        fr.geoventure.geontm.tileentity.machine.TileEntityMachineFluidTank tank = fr.geoventure.geocore.gametest.GameTestHelpers.blockEntity(
                helper, tankPos, fr.geoventure.geontm.tileentity.machine.TileEntityMachineFluidTank.class);
        block.fillSpace(helper.getLevel(), helper.absolutePos(tankPos), net.minecraft.core.Direction.NORTH);
        tank.tank.setTankType(gas);
        tank.mode = 0;
        fr.geoventure.geontm.lib.DirPos port = null;
        for (fr.geoventure.geontm.lib.DirPos candidate : tank.getConPos()) {
            if (helper.getLevel().getBlockState(candidate.getPos()).isAir()) {
                port = candidate;
                break;
            }
        }
        if (port == null) {
            fail(helper, "fluid tank exposes no free port");
            return;
        }
        net.minecraft.core.BlockPos ductPos = port.getPos();
        helper.getLevel().setBlock(ductPos, fr.geoventure.geontm.blocks.ModFluidNetBlocks.fluid_duct_neo.get().defaultBlockState(), 3);
        ((fr.geoventure.geontm.tileentity.network.TileEntityFluidDuctNT) helper.getLevel().getBlockEntity(ductPos)).setFluidType(gas);
        net.minecraft.core.BlockPos barrelPos = ductPos.offset(port.getDir().offsetX, port.getDir().offsetY, port.getDir().offsetZ);
        helper.getLevel().setBlock(barrelPos, fr.geoventure.geontm.blocks.ModFluidNetBlocks.barrel_steel.get().defaultBlockState(), 3);
        fr.geoventure.geontm.tileentity.machine.storage.TileEntityBarrel barrel =
                (fr.geoventure.geontm.tileentity.machine.storage.TileEntityBarrel) helper.getLevel().getBlockEntity(barrelPos);
        barrel.tank.setTankType(gas);
        barrel.tank.setFill(8000);
        barrel.mode = 2;
        helper.succeedWhen(() -> helper.assertTrue(tank.tank.getFill() > 0, "the foreign fluid has not crossed the duct"));
    }

    private static void recipes(GameTestHelper helper) {
        fr.geoventure.geontm.inventory.recipes.ChemicalPlantRecipes plant = fr.geoventure.geontm.inventory.recipes.ChemicalPlantRecipes.INSTANCE;
        plant.registerRecipes();
        fr.geoventure.geontm.inventory.recipes.loader.GenericRecipe made = plant.getRecipe("chem.probe_gas");
        if (made == null || made.outputFluid == null || made.outputFluid[0].type != probeGas()) {
            fail(helper, "the probe's chemical plant recipe is missing or does not make its fluid");
            return;
        }
        // the neutral geocore:conditions, rewritten per loader at build time: mod_loaded ntmspace holds, its negation not
        if (plant.getRecipe("chem.probe_conditional_on") == null || plant.getRecipe("chem.probe_conditional_off") != null) {
            fail(helper, "geocore:conditions did not hold on this loader: on=" + plant.getRecipe("chem.probe_conditional_on")
                    + " off=" + plant.getRecipe("chem.probe_conditional_off"));
            return;
        }
        if (plant.getRecipe("chem.cobble") != null) {
            fail(helper, "chem.cobble should be switched off by the probe's datapack");
            return;
        }
        helper.succeed();
    }

    private static void order(GameTestHelper helper) {
        java.util.List<fr.geoventure.geontm.api.environment.Environment.Breathing> listeners =
                fr.geoventure.geontm.api.environment.Environment.BREATHING.listeners();
        net.minecraft.core.BlockPos pos = helper.absolutePos(new net.minecraft.core.BlockPos(1, 1, 1));
        // the sealed answer must come first: seal a spot, and the first listener alone answers ALLOW there
        ProbeContent.seal(helper.getLevel(), pos);
        if (listeners.isEmpty() || listeners.get(0).breathe(helper.getLevel(), pos, 0) != fr.geoventure.geocore.hook.Verdict.ALLOW
                || fr.geoventure.geontm.api.environment.Environment.pressure(helper.getLevel(), pos) != 1.0D) {
            fail(helper, "the probe's sealed phase does not run first");
            return;
        }
        helper.succeed();
    }

    private static boolean extended;

    public static synchronized void init() {
        ProbeHookGameTests.init();
        ProbeRegistryGameTests.init();
        if (extended) return;
        extended = true;
        ServiceLoader.load(ProbeExtension.class, ProbeExtension.class.getClassLoader())
                .forEach(ProbeExtension::tests);
    }

    private static void both(GameTestHelper helper) {
        if (fr.geoventure.geospace.NtmSpace.MOD_ID == null) fail(helper, "ntmspace classes missing");
        helper.succeed();
    }

    /** Fails the test, logging the reason too: 1.20.1 Fabric's runner prints only the failed test's name. */
    private static void fail(GameTestHelper helper, String message) {
        ProbeEntry.LOG.error("GameTest failure: {}", message);
        helper.fail(message);
    }
}
