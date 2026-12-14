package fr.geoventure.geospace.client.render.rocket;

import com.mojang.blaze3d.vertex.PoseStack;
import fr.geoventure.geospace.entity.rocket.EntityRideableRocketDummy;
import fr.geoventure.geocore.render.CameraInfo;
import fr.geoventure.geocore.render.CompatEntityRenderState;
import fr.geoventure.geocore.render.CompatEntityRenderer;
import fr.geoventure.geocore.render.SubmitSink;
import net.minecraft.client.renderer.entity.EntityRendererProvider;

/** The rocket's capsule hit box: 1.7 registered no renderer for it, so it draws nothing. */
public class RenderNothing extends CompatEntityRenderer<EntityRideableRocketDummy, CompatEntityRenderState> {

    public RenderNothing(EntityRendererProvider.Context context) {
        super(context);
        this.shadowRadius = 0F;
    }

    @Override
    public CompatEntityRenderState createRenderState() {
        return new CompatEntityRenderState();
    }

    @Override
    public void extract(EntityRideableRocketDummy entity, CompatEntityRenderState state, float partialTicks) {}

    @Override
    public void submit(CompatEntityRenderState state, PoseStack pose, SubmitSink sink, CameraInfo camera) {}
}
