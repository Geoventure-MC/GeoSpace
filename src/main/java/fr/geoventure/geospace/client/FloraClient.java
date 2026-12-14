package fr.geoventure.geospace.client;

import fr.geoventure.geospace.block.terrain.BlockLaytheSilt;
import fr.geoventure.geospace.registry.LaytheTektoBlocks;
import fr.geoventure.geocore.client.BlockTint;
import fr.geoventure.geocore.client.Tints;
import fr.geoventure.geocore.render.ConnectedTextures;
import java.util.Set;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import fr.geoventure.geontm.client.render.GeoNtmBlockEntityRenderers;
import fr.geoventure.geospace.client.render.RenderGeysirElectric;
import fr.geoventure.geospace.client.render.RenderRubberCactus;
import fr.geoventure.geospace.registry.FloraBlocks;
import fr.geoventure.geocore.client.ClientRegistrations;

/**
 * The flora family's client half: the tall rubber plant's OBJ ({@link RenderRubberCactus}) and the discharge geyser's
 * flash ({@link RenderGeysirElectric}), bound through GEONTM's gem registration (the vanilla renderer and GeoCore's
 * instancing engine get the same renderer) at the loader's renderer moment.
 */
public final class FloraClient {

    private FloraClient() {}

    public static void init() {
        Tints.registerBlockTint(new BlockTint() {
            @Override
            public int color(BlockState state) {
                return BlockLaytheSilt.color(state);
            }

            @Override
            public Set<Property<?>> relevantProperties() {
                return Set.of(BlockLaytheSilt.SHADE);
            }
        }, LaytheTektoBlocks.LAYTHE_SILT);
        String[] rootSheets = {"geospace:blocks/laythe_root", "geospace:blocks/laythe_root_ct"};
        ConnectedTextures.register(LaytheTektoBlocks.LAYTHE_ROOT::get,
                state -> rootSheets, (level, pos, self, neighbour) -> neighbour.getBlock() == self.getBlock());
        ClientRegistrations.renderers(renderers -> {
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, FloraBlocks.RUBBER_TALL_BE.get(), RenderRubberCactus::new);
            GeoNtmBlockEntityRenderers.regGem(renderers::blockEntity, FloraBlocks.GEYSIR_ELECTRIC_BE.get(), RenderGeysirElectric::new);
        });
    }
}
