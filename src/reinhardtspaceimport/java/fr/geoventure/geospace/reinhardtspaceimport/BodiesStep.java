package fr.geoventure.geospace.reinhardtspaceimport;

import fr.geoventure.geontm.portimport.engine.AtomicNbt;
import fr.geoventure.geontm.portimport.engine.Dimensions;
import fr.geoventure.geontm.portimport.engine.Step;
import fr.geoventure.geontm.portimport.engine.Unit;
import fr.geoventure.geontm.portimport.source.reinhardt.DeferredPlayers;
import fr.geoventure.geontm.portimport.source.reinhardt.ReinhardtCtx;
import fr.geoventure.geontm.portimport.steps.RegionsStep;
import fr.geoventure.geontm.portimport.steps.SavedDataStep;
import fr.geoventure.geontm.portimport.toolkit.TableCtx;
import fr.geoventure.geospace.NtmSpace;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import org.jetbrains.annotations.Nullable;

/**
 * The port's bodies ({@code dimensions/reinhardtshbm/<body>}) are NTM: Space's under the same names: each folder moves to
 * {@code dimensions/ntmspace/<body>}. A body NTM: Space already saved there is set aside under {@code geontm_reinhardt_kept}.
 * An import that began without NTM: Space left the bodies and the space saved data in the port's shape and its regions
 * and saved-data steps are done, so here the moved bodies, their saved data and the players on them are converted.
 */
final class BodiesStep implements Step<TableCtx> {
    static final String KEPT = "geontm_reinhardt_kept";
    private final RegionsStep<TableCtx> regions;
    private final SavedDataStep<TableCtx> savedData;

    BodiesStep(RegionsStep<TableCtx> regions, SavedDataStep<TableCtx> savedData) {
        this.regions = regions;
        this.savedData = savedData;
    }

    @Override
    public String id() {
        return "reinhardtbodies@1";
    }

    @Override
    public boolean applies(TableCtx ctx) {
        return Files.isDirectory(source(ctx.world)) || deferred(ctx);
    }

    @Override
    public boolean run(TableCtx ctx, @Nullable MinecraftServer server) throws IOException {
        Path target = ctx.world.resolve("dimensions").resolve(NtmSpace.MOD_ID);
        List<Path> bodies = List.of();
        if (Files.isDirectory(source(ctx.world))) {
            try (Stream<Path> list = Files.list(source(ctx.world))) {
                bodies = list.filter(Files::isDirectory).sorted().toList();
            }
        }
        for (Path body : bodies) {
            String name = body.getFileName().toString();
            Path to = target.resolve(name);
            if (Files.exists(to)) {
                Path aside = ctx.world.resolve(KEPT).resolve(NtmSpace.MOD_ID).resolve(name);
                Files.createDirectories(aside.getParent());
                Files.move(to, aside);
                ctx.report.line("NTM: Space's own " + NtmSpace.MOD_ID + ":" + name + " moved to " + ctx.world.relativize(aside));
            }
            Files.createDirectories(target);
            Files.move(body, to);
            ctx.report.count("bodies moved to NTM: Space");
        }
        if (Files.isDirectory(source(ctx.world))) {
            try (Stream<Path> left = Files.list(source(ctx.world))) {
                if (left.findAny().isEmpty()) Files.delete(source(ctx.world));
            }
        }
        if (deferred(ctx)) convertDeferred(ctx);
        // players a run without NTM: Space found on a body go back where they stood
        if (ctx instanceof ReinhardtCtx reinhardt) DeferredPlayers.restore(reinhardt);
        return true;
    }

    /**
     * Every body under NTM: Space's folder came from the port (NTM: Space's own were set aside): its terrain and all its
     * saved data convert now, the overworld's space saved data with them, and players standing or spawning on a body
     * follow it to NTM: Space's name. Each part is idempotent or journaled.
     */
    private void convertDeferred(TableCtx ctx) throws IOException {
        Map<String, Path> bodies = Dimensions.all(ctx.world);
        bodies.keySet().removeIf(dim -> !dim.startsWith(NtmSpace.MOD_ID + ":"));
        regions.convert(ctx, bodies);
        Map<String, Path> withData = Dimensions.withData(ctx.world);
        Map<String, Path> bodyData = new HashMap<>(withData);
        bodyData.keySet().removeIf(dim -> !dim.startsWith(NtmSpace.MOD_ID + ":"));
        savedData.convert(ctx, bodyData, id());
        Map<String, SavedDataStep.Handler<TableCtx>> handlers = SpaceData.handlers();
        for (Map.Entry<String, Path> dim : withData.entrySet()) {
            if (bodyData.containsKey(dim.getKey())) continue;
            for (Map.Entry<String, SavedDataStep.Handler<TableCtx>> handler : handlers.entrySet()) {
                Path file = dim.getValue().resolve("data").resolve(handler.getKey() + ".dat");
                if (!Files.isRegularFile(file) || ctx.journal.done(id(), ctx.world, file)) continue;
                Unit unit = ctx.begin("saved data " + dim.getKey() + " " + handler.getKey());
                handler.getValue().convert(ctx, dim.getKey(), dim.getValue(), AtomicNbt.readCompressed(file));
                ctx.commit(unit);
                ctx.journal.mark(id(), ctx.world, file);
                ctx.report.count("space saved data converted after NTM: Space was added");
            }
        }
        Path satellites = ((ReinhardtCtx) ctx).deferredSatellitesFile();
        if (Files.isRegularFile(satellites) && !ctx.journal.done(id(), ctx.world, satellites)) {
            Unit unit = ctx.begin("deferred satellites");
            ((ReinhardtCtx) ctx).queueDeferredSatellites();
            ctx.commit(unit);
            ctx.journal.mark(id(), ctx.world, satellites);
        }
        players((ReinhardtCtx) ctx);
        ctx.report.line("the bodies and space saved data this import had left for NTM: Space are converted");
    }

    /** Players the first run converted still name the bodies by the port's ids. */
    private static void players(ReinhardtCtx ctx) throws IOException {
        List<Path> files = new ArrayList<>();
        Path playerdata = ctx.world.resolve("playerdata");
        if (Files.isDirectory(playerdata)) {
            try (Stream<Path> list = Files.list(playerdata)) {
                files.addAll(list.filter(p -> p.getFileName().toString().endsWith(".dat")).sorted().toList());
            }
        }
        for (Path file : files) {
            CompoundTag player = AtomicNbt.readCompressed(file);
            if (!ctx.dimensions(player)) continue;
            AtomicNbt.write(player, file);
            ctx.report.count("players moved to NTM: Space's bodies");
        }
        Path level = ctx.world.resolve("level.dat");
        if (!Files.isRegularFile(level)) return;
        CompoundTag root = AtomicNbt.readCompressed(level);
        if (ctx.dimensions(root.getCompound("Data").getCompound("Player"))) {
            AtomicNbt.write(root, level);
            ctx.report.count("players moved to NTM: Space's bodies");
        }
    }

    private static boolean deferred(TableCtx ctx) {
        return ctx instanceof ReinhardtCtx reinhardt && reinhardt.deferred(NtmSpace.MOD_ID);
    }

    private static Path source(Path world) {
        return world.resolve("dimensions").resolve(SpaceReinhardt.PORT);
    }
}
