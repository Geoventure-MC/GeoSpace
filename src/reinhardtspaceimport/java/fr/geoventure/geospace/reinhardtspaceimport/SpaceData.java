package fr.geoventure.geospace.reinhardtspaceimport;

import fr.geoventure.geontm.portimport.engine.AtomicNbt;
import fr.geoventure.geontm.portimport.steps.SavedDataStep;
import fr.geoventure.geontm.portimport.toolkit.TableCtx;
import com.mojang.serialization.Dynamic;
import fr.geoventure.geospace.trait.CelestialBodyTrait;
import fr.geoventure.geospace.trait.CelestialTraits;
import fr.geoventure.geospace.trait.SolarSystemSavedData;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NumericTag;
import net.minecraft.nbt.Tag;

/**
 * The port's space saved data as NTM: Space's: body environments, Dyson swarms and invasions become the solar-system
 * file's traits (1.7's trait ids and keys), orbital stations its station file, the martian start Duna's base record.
 * NTM: Space reads a saved body as its whole trait set while the port saved overrides of its defaults, so a body this
 * writes starts from NTM: Space's defaults. Each handler merges into NTM: Space's file, so running one again after a
 * crash writes the same file.
 */
final class SpaceData {
    private static final String PREFIX = SpaceReinhardt.PORT + "_";
    private static final String[] STATION_STATES = {"ORBIT", "LEAVING", "TRANSFER", "ARRIVING"};
    private static final String STAR = "kerbol";

    private SpaceData() {}

    static Map<String, SavedDataStep.Handler<TableCtx>> handlers() {
        Map<String, SavedDataStep.Handler<TableCtx>> out = new HashMap<>();
        out.put(PREFIX + "celestial_environment", (ctx, dim, folder, content) -> traits(folder, content, bodies -> {
            for (Tag t : content.getCompound("data").getList("bodies", Tag.TAG_COMPOUND)) environment(ctx, (CompoundTag) t, bodies);
        }));
        out.put(PREFIX + "dyson_swarms", (ctx, dim, folder, content) -> traits(folder, content, bodies -> {
            ListTag pairs = new ListTag();
            for (Tag t : content.getCompound("data").getList("swarms", Tag.TAG_COMPOUND)) {
                CompoundTag swarm = (CompoundTag) t;
                pairs.add(IntTag.valueOf(swarm.getInt("id")));
                pairs.add(IntTag.valueOf(swarm.getInt("members")));
            }
            CompoundTag dyson = new CompoundTag();
            dyson.put("swarm", pairs);
            body(bodies, STAR).put("dyson", dyson);
            ctx.report.count("Dyson swarms converted", pairs.size() / 2);
        }));
        out.put(PREFIX + "celestial_invasions", (ctx, dim, folder, content) -> traits(folder, content, bodies -> {
            for (Tag t : content.getCompound("data").getList("invasions", Tag.TAG_COMPOUND)) {
                CompoundTag from = (CompoundTag) t;
                String body = bodyOf(from.getString("dimension"));
                CompoundTag invasion = new CompoundTag();
                invasion.putInt("wave", from.getInt("wave"));
                invasion.putInt("kills", from.getInt("kills"));
                invasion.putInt("killreq", from.getInt("killRequirement"));
                invasion.putDouble("waveTime", from.getDouble("waveTime"));
                invasion.putBoolean("isInvading", from.getBoolean("invading"));
                invasion.putBoolean("warningPlayed", from.getBoolean("warningSent"));
                invasion.putInt("podBurst", from.getInt("podBurstCounter"));
                invasion.putInt("podCooldown", from.getInt("podCooldown"));
                invasion.putBoolean("bossSpawned", from.getBoolean("bossSpawned"));
                body(bodies, body).put("invasion", invasion);
                ctx.report.count("invasions converted");
            }
        }));
        out.put(PREFIX + "orbital_stations", SpaceData::stations);
        out.put(PREFIX + "martian_start", (ctx, dim, folder, content) -> {
            if (!content.getCompound("data").getBoolean("basePlaced")) return;
            Path file = ctx.world.resolve("dimensions/ntmspace/duna/data/geospace_martian_base.dat");
            CompoundTag base = new CompoundTag();
            base.putBoolean("built", true);
            write(file, base, content);
            ctx.report.line("the martian base on Duna is recorded as built; the port's warped-player list stays in the leftovers");
        });
        return out;
    }

    /** One body's environment: the port's {@code *Set} flags say which of its traits replace the body's defaults. */
    private static void environment(TableCtx ctx, CompoundTag from, CompoundTag bodies) {
        CompoundTag body = new CompoundTag();
        if (from.getBoolean("atmosphereSet")) {
            ListTag fluids = new ListTag();
            for (Tag t : from.getList("fluids", Tag.TAG_COMPOUND)) {
                CompoundTag fluid = (CompoundTag) t;
                String type = ctx.tables.fluids.byName(fluid.getString("fluid"));
                if (type == null) {
                    ctx.park("atmosphere_fluid", from.getString("body"), fluid.getString("fluid"), fluid);
                    continue;
                }
                CompoundTag entry = new CompoundTag();
                entry.putString("type", type);
                // 1.7 names the partial pressure in atmospheres "percentage"
                entry.putDouble("percentage", fluid.getDouble("pressure"));
                fluids.add(entry);
            }
            CompoundTag atmosphere = new CompoundTag();
            atmosphere.put("fluids", fluids);
            body.put("atmosphere", atmosphere);
        }
        if (from.getBoolean("waterSet")) {
            String type = ctx.tables.fluids.byName(from.getString("water"));
            CompoundTag water = new CompoundTag();
            if (type != null) water.putString("fluid", type);
            body.put("water", water);
        }
        if (from.getBoolean("temperatureSet")) {
            CompoundTag temperature = new CompoundTag();
            temperature.putFloat("c", from.getFloat("temperature"));
            body.put("temperature", temperature);
        }
        // Kerbin is the overworld, whose weather is vanilla's in level.dat
        if (from.getBoolean("weatherSet") && !from.getString("body").equals("kerbin")) {
            CompoundTag weather = new CompoundTag();
            for (String key : List.of("raining", "thundering", "canSpawnLightning"))
                if (from.get(key) instanceof NumericTag n) weather.putBoolean(key, n.getAsInt() != 0);
            for (String key : List.of("rainTime", "thunderTime")) weather.putInt(key, from.getInt(key));
            for (String key : List.of("prevRainStrength", "rainStrength", "prevThunderStrength", "thunderStrength"))
                weather.putFloat(key, from.getFloat(key));
            body.put("weather", weather);
        }
        if (!body.isEmpty()) {
            CompoundTag saved = body(bodies, from.getString("body"));
            for (String trait : body.getAllKeys()) saved.put(trait, body.get(trait));
        }
        ctx.report.count("body environments converted");
    }

    /** {@code reinhardtshbm:duna} is the body {@code duna}. */
    private static String bodyOf(String dimension) {
        int colon = dimension.indexOf(':');
        return colon < 0 ? dimension : dimension.substring(colon + 1);
    }

    /** A body's saved traits; a body not saved yet starts with NTM: Space's defaults for it. */
    private static CompoundTag body(CompoundTag bodies, String name) {
        if (!bodies.contains(name, Tag.TAG_COMPOUND)) {
            CompoundTag traits = new CompoundTag();
            for (CelestialBodyTrait trait : CelestialTraits.defaultTraits(name)) {
                Dynamic<?> written = SolarSystemSavedData.write(trait);
                if (written != null) traits.put(trait.id(), (Tag) written.getValue());
            }
            bodies.put(name, traits);
        }
        return bodies.getCompound(name);
    }

    /** Edits the {@code bodies} compound of NTM: Space's solar-system file in the overworld's folder. */
    private static void traits(Path folder, CompoundTag port, Consumer<CompoundTag> edit) throws IOException {
        Path file = folder.resolve("data/geospace_solar_system.dat");
        CompoundTag data = read(file);
        if (!data.contains("bodies", Tag.TAG_COMPOUND)) data.put("bodies", new CompoundTag());
        edit.accept(data.getCompound("bodies"));
        write(file, data, port);
    }

    /** The port's stations (1.7's tag, the state as an ordinal) added to NTM: Space's by grid square. */
    private static void stations(TableCtx ctx, String dim, Path folder, CompoundTag content) throws IOException {
        Path file = folder.resolve("data/geospace_stations.dat");
        CompoundTag data = read(file);
        ListTag stations = data.getList("stations", Tag.TAG_COMPOUND);
        Set<String> squares = new HashSet<>();
        for (Tag t : stations) squares.add(((CompoundTag) t).getInt("x") + "," + ((CompoundTag) t).getInt("z"));
        for (Tag t : content.getCompound("data").getList("stations", Tag.TAG_COMPOUND)) {
            CompoundTag station = ((CompoundTag) t).copy();
            int state = station.getInt("state");
            station.putString("state", STATION_STATES[state >= 0 && state < STATION_STATES.length ? state : 0]);
            if (!squares.add(station.getInt("x") + "," + station.getInt("z"))) {
                if (!stations.contains(station)) ctx.park("station", dim + " " + station.getInt("x") + "," + station.getInt("z"), "square taken", station);
                continue;
            }
            stations.add(station);
            ctx.report.count("orbital stations converted");
        }
        data.put("stations", stations);
        write(file, data, content);
    }

    private static CompoundTag read(Path file) throws IOException {
        return Files.isRegularFile(file) ? AtomicNbt.readCompressed(file).getCompound("data") : new CompoundTag();
    }

    /** NTM: Space's file with the port file's data version, so vanilla runs no data fixers over it. */
    private static void write(Path file, CompoundTag data, CompoundTag port) throws IOException {
        Files.createDirectories(file.getParent());
        CompoundTag root = new CompoundTag();
        if (port.contains("DataVersion")) root.put("DataVersion", port.get("DataVersion").copy());
        root.put("data", data);
        AtomicNbt.write(root, file);
    }
}
