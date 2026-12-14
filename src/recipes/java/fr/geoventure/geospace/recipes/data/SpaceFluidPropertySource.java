package fr.geoventure.geospace.recipes.data;

import com.google.gson.JsonElement;
import fr.geoventure.geontm.inventory.fluid.FluidProperties;
import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geocore.world.DataSource;
import java.util.Map;
import net.minecraft.core.HolderLookup;

/**
 * hbm-space {@code Fluids.init}'s properties of NTM: Space's own fluids ({@link SpaceFluidPropertyTable}) as
 * {@code data/geospace/fluid_property/<fluid>.json}. Rows are {@link FluidProperties.Properties}, written and read by
 * {@link FluidProperties#write(FluidProperties.Properties)} and {@link FluidProperties#read}.
 */
public final class SpaceFluidPropertySource extends DataSource<FluidProperties.Properties> {

    public SpaceFluidPropertySource() {
        super(FluidProperties.FOLDER);
    }

    @Override
    protected void registerDefaults() {
        for (Map.Entry<FluidType, FluidProperties.Properties> row : SpaceFluidPropertyTable.rows().entrySet()) {
            String[] id = row.getKey().getRegistryName().split(":", 2);
            if (!id[0].equals("geospace")) throw new IllegalStateException("not an NTM: Space fluid: " + row.getKey());
            register(id[1], row.getValue());
        }
    }

    @Override
    public JsonElement encode(FluidProperties.Properties row, HolderLookup.Provider registries) {
        return FluidProperties.write(row);
    }

    @Override
    public FluidProperties.Properties decode(JsonElement json, HolderLookup.Provider registries) {
        return FluidProperties.read(json.getAsJsonObject());
    }
}
