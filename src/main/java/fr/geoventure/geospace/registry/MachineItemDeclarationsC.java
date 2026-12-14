package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.items.MachineObjModel;
import fr.geoventure.geocore.dejson.Dejson;

/**
 * The OBJ items of the progression machines, part C (see {@link MachineItemDeclarations}), as hbm-space's
 * {@code ItemRenderBase}s drew them. Dejson runs {@link #declare()}.
 */
public final class MachineItemDeclarationsC {

    private static final String NS = "geospace";
    private static boolean declared;

    private MachineItemDeclarationsC() {}

    public static void declare() {
        if (declared) return;
        declared = true;

        // RenderMagma: inv translate(0, -2, 0) scale(3); common rotate(90, Y) scale(0.5), renderAll
        item("machine_magma", MachineObjModel.of("geospace:models/machines/magma_drill.obj",
                "geospace:textures/models/machines/magma_drill.png").scale(0.5).yaw(90.0).guiScale(3.0), -2.0);
        // RenderSolarPanel: inv scale(3.75); common scale(1), culling off, renderAll
        item("machine_solar", MachineObjModel.of("geospace:models/machines/solar_panel.obj",
                "geospace:textures/models/machines/solar_panel.png").scale(1.0).yaw(0.0).guiScale(3.75).noCull(), 0.0);
        // RenderRadiator: inv translate(0, -5, 0) scale(1.2); common scale(0.75), renderAll
        item("machine_radiator", MachineObjModel.of("geospace:models/machines/radiator.obj",
                "geospace:textures/models/machines/radiator.png").scale(0.75).yaw(0.0).guiScale(1.2), -5.0);
        // ItemRenderLibrary gas_dock: inv scale(3); common rotate(90 about -Y), satDock (the cargo pad) with satdock_tex
        item("gas_dock", MachineObjModel.of("geontm:models/machines/cargo_pad.obj", "geontm:textures/models/machines/cargo_pad.png")
                .scale(1.0).yaw(-90.0).guiScale(3.0), 0.0);
    }

    private static void item(String id, MachineObjModel model, double guiY) {
        Dejson.item(NS, id)
                .definition(model.ty(0.0).rawLegacyTransform()
                        .itemTranslate(0.0, 0.0, 0.0).itemPreTranslate(0.0, 0.0, 0.0).guiTranslate(0.0, guiY, 0.0))
                .oversizedInGui().register();
    }
}
