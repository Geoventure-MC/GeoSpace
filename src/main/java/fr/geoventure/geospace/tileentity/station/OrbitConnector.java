package fr.geoventure.geospace.tileentity.station;

import fr.geoventure.geontm.api.energymk2.IEnergyConnectorMK2;
import fr.geoventure.geontm.api.fluidmk2.IFluidConnectorMK2;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geontm.lib.ForgeDirection;
import fr.geoventure.geospace.orbit.Orbit;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Orbital engine inputs refuse contact wherever their server tick cannot subscribe to a network. */
public interface OrbitConnector extends IEnergyConnectorMK2, IFluidConnectorMK2 {
    @Override
    default boolean canConnect(ForgeDirection dir) {
        return dir != ForgeDirection.UNKNOWN && Orbit.inOrbit(((BlockEntity) this).getLevel());
    }

    @Override
    default boolean canConnect(FluidType type, ForgeDirection dir) {
        return canConnect(dir);
    }
}
