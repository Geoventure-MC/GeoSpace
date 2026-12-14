package fr.geoventure.geospace.client;

import fr.geoventure.geospace.registry.StructureBlocks;
import fr.geoventure.geocore.render.ConnectedTextures;

/**
 * Client side of the planet structures' blocks: {@code deco_stainless} is a 1.7 {@code BlockDecoCT}, its faces drawn in
 * quarters from {@code deco_stainless_ct} by GeoCore's connected textures, joining only itself (the
 * {@code IBlockCT} default, as GEONTM's deco metals in {@code ConnectedTextureRegistrations}).
 */
public final class StructureClient {

    private StructureClient() {}

    public static void init() {
        String[] sheets = {"geospace:blocks/deco_stainless", "geospace:blocks/deco_stainless_ct"};
        ConnectedTextures.register(StructureBlocks.DECO_STAINLESS::get, state -> sheets,
                (level, pos, self, neighbour) -> neighbour.getBlock() == self.getBlock());
    }
}
