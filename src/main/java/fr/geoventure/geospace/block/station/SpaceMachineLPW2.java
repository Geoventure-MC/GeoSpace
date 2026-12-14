package fr.geoventure.geospace.block.station;

import fr.geoventure.geontm.tileentity.ModPowerGenBlockEntities;
import fr.geoventure.geontm.capability.ICapabilityBlock;
import fr.geoventure.geontm.capability.MachineCaps;

import fr.geoventure.geontm.api.fluidmk2.IFluidConnectorBlockMK2;
import fr.geoventure.geontm.blocks.ModPowerGenBlocks;
import fr.geoventure.geontm.blocks.machine.MachineLPW2;
import fr.geoventure.geontm.blocks.multiblock.MultiblockSurface;
import fr.geoventure.geontm.interfaces.ILookOverlay;
import fr.geoventure.geontm.inventory.fluid.tank.FluidTankNTM;
import fr.geoventure.geontm.lib.ForgeDirection;
import fr.geoventure.geontm.util.BobMathUtil;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geospace.block.machine.MachinePorts;
import fr.geoventure.geospace.orbit.Orbit;
import fr.geoventure.geospace.tileentity.station.TileEntityMachineLPW2Space;
import fr.geoventure.geocore.registry.BlockEntities;
import fr.geoventure.geocore.registry.Substitutions;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * hbm-space's {@code MachineLPW2}, the "LPW-2 Station Thruster": GEONTM's 20 x 7 x 7 LPW-2 with the core nine blocks from
 * the clicked one (1.7 offset 9, GEONTM's is 3), turned a quarter from the player's facing ({@code dir.getRotation(DOWN)}),
 * two propellant proxies either side of the engine three blocks up ({@code TileEntityProxyCombo(false, false, true)}),
 * and a look overlay with the tanks, or a warning when it does not face prograde. Substituted for {@code geontm:machine_lpw2}
 * in {@code SpaceEntry.substitute} with GEONTM's own registration properties.
 */
public class SpaceMachineLPW2 extends MachineLPW2 implements IFluidConnectorBlockMK2, ILookOverlay, ICapabilityBlock {

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(ModPowerGenBlockEntities.LPW2).fluidIn()
                .fluidFaces(TileEntityMachineLPW2Space.class, (be, side) -> Orbit.inOrbit(be.getLevel()));
    }

    public SpaceMachineLPW2(Properties properties) {
        super(properties);
    }

    /**
     * Replaces {@code geontm:machine_lpw2}'s block (GEONTM's registration properties) and its block entity type, so chunks
     * load the station engine too; the type keeps GEONTM's id, renderer and {@code ModPowerGenBlockEntities.LPW2} handle.
     */
    public static void substitute() {
        Substitutions.block(NtmSpace.MOD_ID, "geontm:machine_lpw2", SpaceMachineLPW2::new);
        Substitutions.<BlockEntityType<?>>entry(NtmSpace.MOD_ID, "block_entity_type", "geontm:machine_lpw2",
                key -> BlockEntities.ticking(TileEntityMachineLPW2Space::new, TileEntityMachineLPW2Space::clientTick,
                        TileEntityMachineLPW2Space::serverTick, ModPowerGenBlocks.MACHINE_LPW2.get()));
    }

    @Override
    protected BlockEntity createCoreBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityMachineLPW2Space(pos, state);
    }

    @Override
    public int getOffset() {
        return 9;
    }

    /** 1.7 {@code dir.getRotation(DOWN)}. */
    @Override
    public Direction getDirModified(Direction direction) {
        return ForgeDirection.getOrientation(direction).getRotation(ForgeDirection.DOWN).toDirection();
    }

    @Override
    protected void visitCells(BlockPos core, Direction facing, CellVisitor visitor) {
        super.visitCells(core, facing, visitor);
        MachinePorts.portFaces(core, facing, TileEntityMachineLPW2Space.ports(core, ForgeDirection.getOrientation(facing)),
                ROLE_FLUID_IN, visitor);
    }

    /** 1.7 {@code makeExtra} at {@code core +- dir * 3 - rot}, three up: the two port cells. */
    @Override
    protected void visitPassiveCells(BlockPos core, Direction facing, PassiveCellVisitor visitor) {
        ForgeDirection dir = ForgeDirection.getOrientation(facing);
        ForgeDirection rot = dir.getRotation(ForgeDirection.UP);
        visitor.passiveCell(core.offset(dir.offsetX * 3 - rot.offsetX, 3, dir.offsetZ * 3 - rot.offsetZ), MASK_ALL, PASSIVE_FLUID_IN);
        visitor.passiveCell(core.offset(-dir.offsetX * 3 - rot.offsetX, 3, -dir.offsetZ * 3 - rot.offsetZ), MASK_ALL, PASSIVE_FLUID_IN);
    }

    @Override
    public ILookOverlay.Data getLookOverlay(Level level, BlockPos pos, Player player) {
        if (!Orbit.inOrbit(level)) return null;
        BlockPos core = MultiblockSurface.coreOfAny(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityMachineLPW2Space thruster)) return null;

        List<String> text = new ArrayList<>();
        if (!thruster.isFacingPrograde()) {
            text.add("&[" + (BobMathUtil.getBlink() ? 0xff0000 : 0xffff00) + "&]! ! ! "
                    + Component.translatable("atmosphere.engineFacing").getString() + " ! ! !");
        } else {
            for (FluidTankNTM tank : thruster.tanks) {
                text.add(ChatFormatting.GREEN + "-> " + ChatFormatting.RESET + tank.getTankType().getDisplayNameString() + ": "
                        + tank.getFill() + "/" + tank.getMaxFill() + "mB");
            }
        }
        return new ILookOverlay.Data(getName().getString(), 0xffff00, 0x404000, text);
    }
}
