package fr.geoventure.geospace.reinhardtspaceimport;

import fr.geoventure.geontm.portimport.engine.Step;
import fr.geoventure.geontm.portimport.source.reinhardt.ReinhardtAddon;
import fr.geoventure.geontm.portimport.steps.RegionsStep;
import fr.geoventure.geontm.portimport.steps.SavedDataStep;
import fr.geoventure.geontm.portimport.toolkit.TableCtx;
import fr.geoventure.geospace.NtmSpace;
import java.util.List;
import java.util.Map;

/**
 * Reinhardt's GEONTM NeoforgePort space content as NTM: Space's: its bodies' dimension folders, the generated tables for
 * the space blocks, items, block entities, entities and fluids, and the overworld's space saved data.
 */
public final class SpaceReinhardt implements ReinhardtAddon {
    static final String PORT = "reinhardtshbm";

    @Override
    public String modId() {
        return NtmSpace.MOD_ID;
    }

    @Override
    public String tablesFolder() {
        return "/geospace_reinhardtimport";
    }

    /** The bodies move before any step records a dimension name. */
    @Override
    @SuppressWarnings("unchecked")
    public void steps(List<Step<? super TableCtx>> steps) {
        SavedDataStep<TableCtx> savedData = null;
        for (Step<? super TableCtx> step : steps) if (step instanceof SavedDataStep<?> data) savedData = (SavedDataStep<TableCtx>) data;
        for (int i = 0; i < steps.size(); i++) {
            if (steps.get(i) instanceof RegionsStep<?> regions && savedData != null) {
                steps.add(i, new BodiesStep((RegionsStep<TableCtx>) regions, savedData));
                return;
            }
        }
        throw new IllegalStateException("the Reinhardt import has no regions or saved-data step");
    }

    @Override
    public Map<String, SavedDataStep.Handler<TableCtx>> savedData() {
        return SpaceData.handlers();
    }

    @Override
    public boolean ownsDimension(String dim) {
        return dim.startsWith(PORT + ":");
    }
}
