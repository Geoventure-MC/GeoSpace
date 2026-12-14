package fr.geoventure.geospace.block.station;

import fr.geoventure.geospace.tileentity.station.TileEntityStationPropulsionCreative;
import fr.geoventure.geocore.registry.TickingBlock;
import fr.geoventure.geocore.world.CompatBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/** hbm-space's {@code BlockStationPropulsionCreative}: a plain block whose block entity is an infinite engine. */
public class BlockStationPropulsionCreative extends CompatBlock implements TickingBlock {

    public BlockStationPropulsionCreative(Properties properties) {
        super(properties);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TileEntityStationPropulsionCreative(pos, state);
    }
}
