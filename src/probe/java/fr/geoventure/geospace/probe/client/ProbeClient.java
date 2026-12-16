package fr.geoventure.geospace.probe.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import fr.geoventure.geospace.fork.ForkCapes;
import fr.geoventure.geospace.probe.ProbeEntry;
import fr.geoventure.geospace.probe.ProbeExtension;
import fr.geoventure.geospace.probe.ProbeMarks;
import fr.geoventure.geospace.probe.ProbeNet;
import fr.geoventure.geospace.probe.ProbeRecords;
import fr.geoventure.geospace.probe.ProbeWorld;
import fr.geoventure.geocore.hook.Hook;
import fr.geoventure.geocore.world.Skies;
import java.util.List;
import java.util.ServiceLoader;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * The probe on every client extension point NTM: Space uses (scratchpad m2/probe-hook-families.md). Each listener is
 * inert until the harness query {@code geoprobe_coexist} switches it on, and runs in the probe's phase
 * {@link #AFTER}, ordered after the default phase NTM: Space registers in: Fabric runs the two mods' {@code client}
 * entrypoints in no defined order, so only a phase orders two mods' client listeners.
 *
 * <p>The query ({@link #query}) answers, per family, the listener order and the combined value with the probe off and
 * on; the scenario {@code harness/scenarios/ProbeCoexistence.java} asserts them.
 */
public final class ProbeClient {

    /** The probe's client phase, after the default phase. */
    public static final String AFTER = "geoprobe:after";

    private static final ResourceKey<Level> LEVEL = fr.geoventure.geocore.world.Dimensions.level(ProbeEntry.MOD_ID, ProbeWorld.DIMENSION);

    private static long skyboxAfter;
    private static long poses;
    private static long models;
    private static long lightmapAdds;
    private static long lookOverlays;
    private static long precipitationFrames;
    private static JsonObject refusals;

    private ProbeClient() {}

    private static <T> void after(Hook<T> hook, T listener) {
        hook.addPhaseOrdering(Hook.DEFAULT_PHASE, AFTER);
        hook.register(AFTER, listener);
    }

    public static void init() {
        ProbeNet.initClient();
        // NTM: Space's skyboxes are in its own phase before the default one
        fr.geoventure.geocore.render.Skyboxes.SKYBOXES.register(new fr.geoventure.geocore.render.Skyboxes.Skybox() {
            @Override
            public void afterSky(fr.geoventure.geocore.render.Sky sky) {
                skyboxAfter++;
            }
        });
        after(fr.geoventure.geocore.client.Lightmaps.MODIFIERS, new fr.geoventure.geocore.client.Lightmaps.Modifier() {
            @Override
            public boolean active(net.minecraft.client.multiplayer.ClientLevel level) {
                return ProbeMarks.flag("lightmap") != null;
            }

            @Override
            public void add(net.minecraft.client.multiplayer.ClientLevel level, int block, int sky, int[] rgb) {
                lightmapAdds++;
            }
        });
        fr.geoventure.geocore.client.Lightmaps.useClassicFormula(level -> level.dimension().equals(LEVEL));
        after(fr.geoventure.geocore.client.Fogs.MODIFIERS, new fr.geoventure.geocore.client.Fogs.Modifier() {
            @Override
            public boolean active(net.minecraft.world.entity.Entity camera) {
                return ProbeMarks.flag("fog") != null;
            }

            @Override
            public float far(net.minecraft.world.entity.Entity camera, float renderDistanceBlocks) {
                return ProbeMarks.flag("fog") instanceof Number n ? n.floatValue() : Float.NaN;
            }
        });
        after(fr.geoventure.geocore.client.CameraHooks.DISTANCE, (player, distance) ->
                ProbeMarks.flag("camera") instanceof Number n ? distance + n.floatValue() : distance);
        after(fr.geoventure.geocore.client.PlayerRenderHooks.POSE, (player, pose, partialTick) -> poses++);
        // GEONTM's model and lower-camera listeners (glider, gun arm pose) are in these lists too: a second mod's joins them
        after(fr.geoventure.geocore.client.PlayerRenderHooks.MODEL, parts -> models++);
        after(fr.geoventure.geocore.client.CameraHooks.LOWER_THIRD_PERSON, player -> ProbeMarks.flag("lower_camera") != null);
        var cape = fr.geoventure.geocore.Ids.of("minecraft", "textures/entity/creeper/creeper.png");
        after(fr.geoventure.geocore.client.Capes.PROVIDERS, (id, name) -> ProbeMarks.flag("cape") != null ? cape : null);
        after(fr.geoventure.geontm.interfaces.ILookOverlay.PROVIDERS, (level, pos, player) -> {
            lookOverlays++;
            return null;
        });
        // the probe's own dimension: its weather and clouds (NTM: Space's bodies keep theirs; see the refusals)
        fr.geoventure.geocore.client.Precipitation.register(LEVEL, frame -> precipitationFrames++);
        fr.geoventure.geocore.client.Clouds.register(LEVEL, (level, partialTick) ->
                List.of(new fr.geoventure.geocore.client.Clouds.Layer(160F, 0.25F, 1.0F, 0.25F, 0.8F, 0, 0)));
        // GEONTM's item renderers (by name) and OBJ machine item namespaces
        fr.geoventure.geontm.client.render.item.CustomItemRenderers.register(ProbeEntry.MOD_ID + ":plushie",
                fr.geoventure.geospace.client.render.RenderSpacePlushie.Item::new);
        fr.geoventure.geontm.client.render.MachineItemNamespaces.add(ProbeEntry.MOD_ID);
        // an entity renderer for the probe's entity type (NTM: Space's renderer class)
        fr.geoventure.geocore.client.ClientRegistrations.renderers(r ->
                r.entity(ProbeRecords.PROBE_COW.get(), fr.geoventure.geospace.client.render.mob.RenderMoonCow::new));
        ServiceLoader.load(ProbeExtension.class, ProbeExtension.class.getClassLoader())
                .forEach(ProbeExtension::client);
        fr.geoventure.geocore.harness.HarnessQueryRegistry.register("geoprobe_coexist", ProbeClient::query);
    }

    /**
     * Second registrations of what NTM: Space already owns, tried once at the first query (Fabric may run the probe's
     * client entrypoint before NTM: Space's, so not at start-up): each must be refused, and NTM: Space's must stay.
     */
    private static synchronized JsonObject refusals() {
        if (refusals != null) return refusals;
        refusals = new JsonObject();
        refusals.addProperty("precipitation_mun", refused(() -> fr.geoventure.geocore.client.Precipitation.register(
                fr.geoventure.geospace.world.SpaceDimensions.MUN, frame -> {})));
        refusals.addProperty("clouds_mun", refused(() -> fr.geoventure.geocore.client.Clouds.register(
                fr.geoventure.geospace.world.SpaceDimensions.MUN, (level, partialTick) -> List.of())));
        refusals.addProperty("item_renderer_plushie", refused(() -> fr.geoventure.geontm.client.render.item.CustomItemRenderers.register(
                "geospace:plushie", fr.geoventure.geospace.client.render.RenderSpacePlushie.Item::new)));
        return refusals;
    }

    private static boolean refused(Runnable registration) {
        try {
            registration.run();
            return false;
        } catch (IllegalStateException expected) {
            ProbeEntry.LOG.info("probe_refused {}", expected.getMessage());
            return true;
        }
    }

    // ---------------------------------------------------------------------------------------------- the query

    /**
     * Harness query {@code geoprobe_coexist}. Params (all optional): {@code third_person} (switches the camera),
     * {@code lightmap} (switches the probe's light-map modifier on or off). Answers each family's listener order
     * ({@code order.<hook>}: probe after NTM: Space) and its combined value with the probe off and on.
     */
    private static JsonObject query(Minecraft mc, JsonObject params) {
        JsonObject out = new JsonObject();
        out.add("refused", refusals());
        if (params.has("third_person")) {
            mc.options.setCameraType(params.get("third_person").getAsBoolean()
                    ? net.minecraft.client.CameraType.THIRD_PERSON_BACK : net.minecraft.client.CameraType.FIRST_PERSON);
        }
        if (params.has("lightmap")) {
            if (params.get("lightmap").getAsBoolean()) ProbeMarks.flag("lightmap", true);
            else ProbeMarks.clear("lightmap");
        }

        JsonObject order = new JsonObject();
        order.addProperty("skies", after(Skies.MODIFIERS));
        order.addProperty("skyboxes", after(fr.geoventure.geocore.render.Skyboxes.SKYBOXES));
        order.addProperty("lightmaps", after(fr.geoventure.geocore.client.Lightmaps.MODIFIERS));
        order.addProperty("fogs", after(fr.geoventure.geocore.client.Fogs.MODIFIERS));
        order.addProperty("camera", after(fr.geoventure.geocore.client.CameraHooks.DISTANCE));
        order.addProperty("pose", after(fr.geoventure.geocore.client.PlayerRenderHooks.POSE));
        order.addProperty("pose_hbm", afterHbm(fr.geoventure.geocore.client.PlayerRenderHooks.POSE));
        order.addProperty("model_hbm", afterHbm(fr.geoventure.geocore.client.PlayerRenderHooks.MODEL));
        order.addProperty("lower_camera_hbm", afterHbm(fr.geoventure.geocore.client.CameraHooks.LOWER_THIRD_PERSON));
        order.addProperty("capes", after(fr.geoventure.geocore.client.Capes.PROVIDERS));
        order.addProperty("look_overlay", after(fr.geoventure.geontm.interfaces.ILookOverlay.PROVIDERS));
        out.add("order", order);

        out.addProperty("skybox_after_calls", skyboxAfter);
        out.addProperty("pose_calls", poses);
        out.addProperty("model_calls", models);
        out.addProperty("lightmap_adds", lightmapAdds);
        out.addProperty("look_overlay_calls", lookOverlays);
        out.addProperty("precipitation_frames", precipitationFrames);
        out.addProperty("item_renderers", fr.geoventure.geontm.client.render.item.CustomItemRenderers.exists("geospace:plushie")
                && fr.geoventure.geontm.client.render.item.CustomItemRenderers.exists(ProbeEntry.MOD_ID + ":plushie"));
        out.addProperty("machine_namespaces", fr.geoventure.geontm.client.render.MachineItemNamespaces.contains("geospace")
                && fr.geoventure.geontm.client.render.MachineItemNamespaces.contains(ProbeEntry.MOD_ID));
        out.addProperty("ping", ProbeNet.lastPing);
        if (mc.level == null || mc.player == null) return out;

        var level = mc.level;
        out.addProperty("dimension", fr.geoventure.geocore.Ids.keyId(level.dimension()).toString());
        out.addProperty("precipitation_custom", fr.geoventure.geocore.client.Precipitation.has(level));
        out.addProperty("clouds_custom", fr.geoventure.geocore.client.Clouds.has(level));
        JsonArray layers = new JsonArray();
        for (var layer : fr.geoventure.geocore.client.Clouds.layers(level, 1.0F)) layers.add(layer.height() + "/" + layer.green());
        out.add("cloud_layers", layers);
        out.addProperty("lightmap_classic", fr.geoventure.geocore.client.Lightmaps.classic(level));
        out.addProperty("cloud_layers_drawn", fr.geoventure.geocore.render.CloudRendering.layersDrawn());

        // sky colour: NTM: Space's celestial phase first, then the probe halves what it received
        Vec3 white = new Vec3(1, 1, 1);
        // NTM: Space colours through the positional variant, which falls back to the probe's two-argument one
        Vec3 eye = mc.player.getEyePosition(1.0F);
        Vec3 skyOff = Skies.skyColor(level, white, eye, 1.0F);
        ProbeMarks.level("skies", level.dimension(), 0.5D);
        Vec3 skyOn;
        try {
            skyOn = Skies.skyColor(level, white, eye, 1.0F);
        } finally {
            ProbeMarks.clear("skies");
        }
        Object input = ProbeMarks.flag("skies_input_color");
        out.addProperty("sky_off", skyOff.x + "," + skyOff.y + "," + skyOff.z);
        out.addProperty("sky_on", skyOn.x + "," + skyOn.y + "," + skyOn.z);
        out.addProperty("sky_chained", input instanceof Vec3 v && v.distanceTo(skyOff) < 1e-6 && skyOn.distanceTo(skyOff.scale(0.5)) < 1e-6);
        ProbeMarks.clear("skies_input_color");

        // fog: the nearest far distance of the active modifiers
        var camera = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
        float rd = fr.geoventure.geocore.client.Fogs.renderDistanceBlocks();
        float fogOff = fr.geoventure.geocore.client.Fogs.far(camera, rd);
        ProbeMarks.flag("fog", 24.0F);
        float fogOn;
        try {
            fogOn = fr.geoventure.geocore.client.Fogs.far(camera, rd);
        } finally {
            ProbeMarks.clear("fog");
        }
        out.addProperty("fog_off", fogOff);
        out.addProperty("fog_on", fogOn);
        out.addProperty("fog_nearest", fogOn == (Float.isNaN(fogOff) ? 24.0F : Math.min(fogOff, 24.0F)));

        // camera distance: each listener receives the previous one's answer
        float camOff = fr.geoventure.geocore.client.CameraHooks.thirdPersonDistance(mc.player, 4.0F);
        ProbeMarks.flag("camera", 1.5F);
        float camOn;
        try {
            camOn = fr.geoventure.geocore.client.CameraHooks.thirdPersonDistance(mc.player, 4.0F);
        } finally {
            ProbeMarks.clear("camera");
        }
        out.addProperty("camera_off", camOff);
        out.addProperty("camera_on", camOn);
        out.addProperty("camera_chained", Math.abs(camOn - (camOff + 1.5F)) < 1e-4);

        // lowered third-person camera: any listener asks (GEONTM's glider rule, then the probe's mark)
        boolean lowerOff = fr.geoventure.geocore.client.CameraHooks.lowerThirdPersonCamera(mc.player);
        ProbeMarks.flag("lower_camera", true);
        boolean lowerOn;
        try {
            lowerOn = fr.geoventure.geocore.client.CameraHooks.lowerThirdPersonCamera(mc.player);
        } finally {
            ProbeMarks.clear("lower_camera");
        }
        out.addProperty("lower_camera_off", lowerOff);
        out.addProperty("lower_camera_on", lowerOn);

        // capes: the first provider that names one; NTM: Space's named players keep NTM: Space's cape
        UUID gwen = UUID.fromString(ForkCapes.DUODEC_);
        var spaceCape = fr.geoventure.geocore.client.Capes.capeFor(gwen, "probe");
        var ownOff = fr.geoventure.geocore.client.Capes.capeFor(mc.player.getUUID(), mc.player.getName().getString());
        ProbeMarks.flag("cape", true);
        Object ownOn;
        Object spaceOn;
        try {
            ownOn = fr.geoventure.geocore.client.Capes.capeFor(mc.player.getUUID(), mc.player.getName().getString());
            spaceOn = fr.geoventure.geocore.client.Capes.capeFor(gwen, "probe");
        } finally {
            ProbeMarks.clear("cape");
        }
        out.addProperty("cape_space", String.valueOf(spaceCape));
        out.addProperty("cape_space_with_probe", String.valueOf(spaceOn));
        out.addProperty("cape_own_off", String.valueOf(ownOff));
        out.addProperty("cape_own_on", String.valueOf(ownOn));
        return out;
    }

    /**
     * True when every probe listener of {@code hook} runs after every GEONTM listener (and both exist): GEONTM's single-slot
     * player hooks became lists, so a second mod no longer replaces GEONTM's.
     */
    private static boolean afterHbm(Hook<?> hook) {
        int lastHbm = -1;
        int firstProbe = Integer.MAX_VALUE;
        List<?> listeners = hook.listeners();
        for (int i = 0; i < listeners.size(); i++) {
            String owner = listeners.get(i).getClass().getName();
            if (owner.startsWith("fr.geoventure.geospace.probe.")) firstProbe = Math.min(firstProbe, i);
            else if (owner.startsWith("fr.geoventure.geontm.")) lastHbm = i;
        }
        return lastHbm >= 0 && firstProbe != Integer.MAX_VALUE && lastHbm < firstProbe;
    }

    /** True when every probe listener of {@code hook} runs after every NTM: Space listener (and both exist). */
    private static boolean after(Hook<?> hook) {
        int lastSpace = -1;
        int firstProbe = Integer.MAX_VALUE;
        List<?> listeners = hook.listeners();
        for (int i = 0; i < listeners.size(); i++) {
            String owner = listeners.get(i).getClass().getName();
            if (owner.startsWith("fr.geoventure.geospace.probe.")) firstProbe = Math.min(firstProbe, i);
            else if (owner.startsWith("fr.geoventure.geospace.")) lastSpace = i;
        }
        return lastSpace >= 0 && firstProbe != Integer.MAX_VALUE && lastSpace < firstProbe;
    }
}
