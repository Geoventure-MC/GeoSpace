package fr.geoventure.geospace.fork.machine;

import net.minecraft.nbt.CompoundTag;
import fr.geoventure.geontm.inventory.RecipesCommon.AStack;
import fr.geoventure.geontm.inventory.RecipesCommon.TagStack;
import fr.geoventure.geontm.tileentity.machine.TileEntityCondenserPowered;
import fr.geoventure.geontm.world.gen.nbt.INBTTileEntityTransformable;
import fr.geoventure.geocore.data.DataIn;
import fr.geoventure.geocore.data.DataOut;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * hbm-space's {@code TileEntityCondenserPowered} damaged state over GEONTM's powered condenser: a damaged condenser (blown
 * open, or placed by an NBT structure) does nothing but sync; it is repaired with a blowtorch and four welded steel
 * plates, twelve steel pipes and two welded resistant-alloy plates. Saved as {@code damaged}. (Its
 * {@code vacuumOptimised = true} is GEONTM's already.)
 */
public class TileEntityCondenserPoweredSpace extends TileEntityCondenserPowered
        implements DamagedMachines.Damageable, INBTTileEntityTransformable {

    protected @Nullable Object lastExplosion;
    protected final List<AStack> repair = new ArrayList<>();

    public TileEntityCondenserPoweredSpace(BlockPos pos, BlockState state) {
        super(pos, state);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, TileEntityCondenserPoweredSpace condenser) {
        if (condenser.isDamaged()) {
            condenser.waterTimer = 0;
            condenser.networkPackNT();
            return;
        }
        TileEntityCondenserPowered.serverTick(level, pos, state, condenser);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, TileEntityCondenserPoweredSpace condenser) {
        TileEntityCondenserPowered.clientTick(level, pos, state, condenser);
    }

    @Override
    public boolean isDamaged() {
        return DamagedMachines.damaged(this);
    }

    @Override
    public void setDamaged(boolean damaged) {
        DamagedMachines.set(this, damaged);
    }

    @Override public void damage() {
        waterTimer = 0;
        setDamaged(true);
    }

    @Override
    public @Nullable Object lastExplosion() {
        return lastExplosion;
    }

    @Override
    public void lastExplosion(@Nullable Object explosion) {
        this.lastExplosion = explosion;
    }

    @Override
    public List<AStack> getRepairMaterials() {
        if (!repair.isEmpty()) return repair;
        repair.add(new TagStack(TileEntityChungusSpace.tag("plates_welded/steel"), 4));
        repair.add(new TagStack(TileEntityChungusSpace.tag("pipes/steel"), 12));
        repair.add(new TagStack(TileEntityChungusSpace.tag("plates_welded/any_resistant_alloy"), 2));
        return repair;
    }

    /** 1.7: a condenser an NBT structure places is a wreck. */
    @Override
    public void transformTE(LevelAccessor level, int coordBaseMode) {
        damage();
    }

    @Override
    public void serialize(RegistryFriendlyByteBuf buf) {
        super.serialize(buf);
        buf.writeBoolean(isDamaged());
    }

    @Override
    public void deserialize(RegistryFriendlyByteBuf buf) {
        super.deserialize(buf);
        setDamaged(buf.readBoolean());
    }

    @Override
    protected void saveData(DataOut output) {
        super.saveData(output);
        output.putBoolean("damaged", isDamaged());
    }

    @Override
    protected void loadData(DataIn input) {
        super.loadData(input);
        setDamaged(input.getBooleanOr("damaged", isDamaged()));
    }

    @Override
    protected void applyCarriedData(CompoundTag data) {
        super.applyCarriedData(data);
        DamagedMachines.applyCarried(this, data);
    }
}
