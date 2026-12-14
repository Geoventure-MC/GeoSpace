package fr.geoventure.geospace.recipes.data;

import fr.geoventure.geontm.api.data.FluidDataMaps;
import fr.geoventure.geontm.api.data.FluidDataMaps.Container;
import fr.geoventure.geontm.api.data.FluidDataMaps.Containers;
import fr.geoventure.geospace.block.BlockBodyOre.Body;
import fr.geoventure.geocore.data.DataMapSource;
import java.util.Optional;

/** NTM: Space's fluid containers, as patches of GEONTM's maps. */
public final class SpaceFluidContainers {

    private SpaceFluidContainers() {}

    /** hbm-space {@code Fluids.init()}: {@code addContainers(new CD_Canister(c))} and {@code new CD_Gastank(bottle, label)}. */
    public static final class Colors extends DataMapSource<Containers> {

        public Colors() {
            super(FluidDataMaps.FLUID_CONTAINERS, true);
        }

        @Override
        protected void values() {
            canister("geospace:hydrazine", 0x31517D);
            canister("geospace:bloodgas", 0x591000);
            gastank("geospace:earthair", 0xC3BEE8, 0xFFFFFF);
            gastank("geospace:neon", 0xF1F600, 0x303030);
            gastank("geospace:argon", 0xFD70D0, 0x303030);
            gastank("geospace:krypton", 0x9AC6E6, 0x303030);
            gastank("geospace:eveair", 0x8C21FF, 0xFFFFFF);
            gastank("geospace:tektoair", 0x388C69, 0x303030);
            canister("geospace:elbowgrease", 0xCBC433);
            canister("geospace:nmasstetranol", 0xF1DB0F);
            gastank("geospace:joolgas", 0x78B878, 0xFF8400);
            gastank("geospace:sarnusgas", 0xB56847, 0xFF8400);
            gastank("geospace:ugas", 0x5099BF, 0xFF8400);
            gastank("geospace:ngas", 0xBE92E0, 0xFF8400);
            gastank("geospace:dunaair", 0xCF5B34, 0xFFFFFF);
        }

        private void canister(String fluid, int color) {
            put(fluid, new Containers(Optional.of(color), Optional.empty(), Optional.empty()));
        }

        private void gastank(String fluid, int bottle, int label) {
            put(fluid, new Containers(Optional.empty(), Optional.of(bottle), Optional.of(label)));
        }
    }

    /** hbm-space {@code FluidContainerRegistry.register()}: the fixed containers NTM: Space adds. */
    public static final class Items extends DataMapSource<Container> {

        public Items() {
            super(FluidDataMaps.FLUID_CONTAINER, true);
        }

        @Override
        protected void values() {
            // 1.7 FluidContainerRegistry registers the same consumed item contents for every body.
            ore("ore_oil", "geontm:oil", 250);
            ore("ore_gas", "geontm:gas", 100);
            for (var body : Body.values())
                put("geospace:" + body.itemPath("ore_shale"),
                        new Container("geontm:gas", 250, Optional.empty(), Optional.of(50)));
            container("geospace:bucket_mercury", "geontm:mercury", 1000, "minecraft:bucket");
            container("geospace:bucket_bromine", "geospace:bromine", 1000, "minecraft:bucket");
            container("geospace:bucket_ccl", "geospace:ccl", 1000, "minecraft:bucket");
            container("minecraft:milk_bucket", "geospace:milk", 1000, "minecraft:bucket");
            container("geospace:glass_smilk", "geospace:smilk", 100, "geospace:glass_empty");
            container("geontm:coffee", "geospace:coffee", 100, "geospace:cmug_empty");
            container("geospace:teacup", "geospace:tea", 100, "geospace:teacup_empty");
            container("geospace:bottle_honey", "geospace:honey", 100, "minecraft:glass_bottle");
            // dry ice is used up (no empty container)
            container("geospace:dry_ice", "geontm:carbondioxide", 1000, null);
        }

        private void ore(String family, String fluid, int amount) {
            for (var body : Body.values()) {
                container("geospace:" + body.itemPath(family), fluid, amount, null);
            }
        }

        private void container(String item, String fluid, int amount, String empty) {
            put(item, new Container(fluid, amount, Optional.ofNullable(empty)));
        }
    }
}
