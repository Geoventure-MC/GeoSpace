package fr.geoventure.geospace.recipes.data;

import fr.geoventure.geocore.world.DataSource;
import java.util.List;

/** NTM: Space's removal lists, its patches of GEONTM's data maps and its item pools. */
public final class D4Sources {

    private D4Sources() {
    }

    public static List<DataSource<?>> sources() {
        return List.of(
                new SpaceRemovals(),
                new SpaceDeposits.Blocks(),
                new SpaceDeposits.States(),
                new SpaceFluidContainers.Colors(),
                new SpaceFluidContainers.Items(),
                new SpaceMachineValues.CustomNuke(),
                new SpaceMachineValues.DiFurnaceFuel(),
                new SpaceMachineValues.RadGenFuels(),
                new SpaceMachineValues.RTGPellets(),
                new SpaceMachineValues.Satellites(),
                new SpaceHazards(),
                new SpaceWatzPellets(),
                new SpaceItemPools(),
                new SpaceEntityLoot());
    }
}
