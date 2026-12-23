package fr.geoventure.geospace.block.station;

import fr.geoventure.geospace.registry.StationBlocks;
import fr.geoventure.geontm.capability.ICapabilityBlock;
import fr.geoventure.geontm.capability.MachineCaps;

import fr.geoventure.geontm.api.energymk2.IEnergyConnectorBlock;
import fr.geoventure.geontm.api.fluidmk2.IFluidConnectorBlockMK2;
import fr.geoventure.geontm.blocks.multiblock.BlockMultiblockMachine;
import fr.geoventure.geontm.blocks.multiblock.MultiblockSurface;
import fr.geoventure.geontm.interfaces.ILookOverlay;
import fr.geoventure.geontm.inventory.fluid.tank.FluidTankNTM;
import fr.geoventure.geontm.lib.ForgeDirection;
import fr.geoventure.geontm.util.BobMathUtil;
import fr.geoventure.geospace.block.machine.MachinePorts;
import fr.geoventure.geospace.orbit.Orbit;
import fr.geoventure.geospace.tileentity.station.TileEntityXenonThruster;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * hbm-space's {@code MachineXenonThruster}: 3 x 3 x 2 ({@code {1, 1, 0, 1, 1, 1}}, offset 1, one block above the clicked
 * one), the two side cells of the core row are power and fluid proxies, and the core row takes power and xenon at
 * its back.
 */
public class MachineXenonThruster extends BlockMultiblockMachine implements IEnergyConnectorBlock, IFluidConnectorBlockMK2, ILookOverlay, ICapabilityBlock {

    protected static final int[] DIMS = {1, 1, 0, 1, 1, 1};

    @Override
    public MachineCaps caps() {
        return MachineCaps.of(StationBlocks.XENON_THRUSTER_BE).powerIn().fluidIn()
                .faces(TileEntityXenonThruster.class, (be, side) -> Orbit.inOrbit(be.getLevel()))
                .fluidFaces(TileEntityXenonThruster.class, (be, side) -> Orbit.inOrbit(be.getLevel()));
    }

    public MachineXenonThruster(Properties properties) {
        super(properties);
    }

    @Override
    protected BlockEntity createCoreBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityXenonThruster(pos, state);
    }

    @Override public int[] getDimensions() { return DIMS.clone(); }
    @Override public int getOffset() { return 1; }
    @Override public int getHeightOffset() { return 1; }

    @Override
    protected void visitCells(BlockPos core, Direction facing, CellVisitor visitor) {
        super.visitCells(core, facing, visitor);
        MachinePorts.portFaces(core, facing, TileEntityXenonThruster.ports(core, ForgeDirection.getOrientation(facing)),
                ROLE_POWER_IN | ROLE_FLUID_IN, visitor);
    }

    @Override
    public int coreMask() {
        return MachinePorts.corePortFaces(BlockPos.ZERO, Direction.SOUTH,
                TileEntityXenonThruster.ports(BlockPos.ZERO, ForgeDirection.SOUTH));
    }

    /** 1.7 {@code makeExtra} either side of the core: {@code TileEntityProxyCombo(false, true, true)}. */
    @Override
    protected void visitPassiveCells(BlockPos core, Direction facing, PassiveCellVisitor visitor) {
        ForgeDirection rot = ForgeDirection.getOrientation(facing).getRotation(ForgeDirection.UP);
        int domains = PASSIVE_POWER_IN | PASSIVE_FLUID_IN;
        visitor.passiveCell(core.offset(-rot.offsetX, 0, -rot.offsetZ), MASK_ALL, domains);
        visitor.passiveCell(core.offset(rot.offsetX, 0, rot.offsetZ), MASK_ALL, domains);
    }

    @Override
    public ILookOverlay.Data getLookOverlay(Level level, BlockPos pos, Player player) {
        if (!Orbit.inOrbit(level)) return null;
        BlockPos core = MultiblockSurface.coreOfAny(level, pos);
        if (core == null || !(level.getBlockEntity(core) instanceof TileEntityXenonThruster thruster)) return null;

        List<String> text = new ArrayList<>();
        if (!thruster.isFacingPrograde()) {
            text.add("&[" + (BobMathUtil.getBlink() ? 0xff0000 : 0xffff00) + "&]! ! ! "
                    + Component.translatable("atmosphere.engineFacing").getString() + " ! ! !");
        } else {
            text.add((thruster.power == 0 ? ChatFormatting.RED : ChatFormatting.GREEN) + BobMathUtil.getShortNumber(thruster.power) + "HE");
            for (FluidTankNTM tank : thruster.tanks) {
                text.add(ChatFormatting.GREEN + "-> " + ChatFormatting.RESET + tank.getTankType().getDisplayNameString() + ": "
                        + tank.getFill() + "/" + tank.getMaxFill() + "mB");
            }
        }
        return new ILookOverlay.Data(getName().getString(), 0xffff00, 0x404000, text);
    }
}
