package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegisterEvent;

/**
 * Ce que les joueurs avaient d'Ad Astra (retiré en 26.3) : la table {@code data/geospace/compat/adastra.txt} mène chaque
 * ancien id de bloc, d'objet, de fluide et d'entité à son équivalent. Le contenu des machines et des engins, qu'un alias
 * ne porte pas, est rendu par {@link LegacyContents} et {@link LegacyWreck}.
 */
public final class AdAstraAliases {

    static final String TABLE = "/data/geospace/compat/adastra.txt";

    private static final DeferredRegister.Entities ENTITIES = DeferredRegister.createEntities("geospace");
    public static final DeferredHolder<EntityType<?>, EntityType<LegacyWreck>> WRECK = ENTITIES.registerEntityType(
            "legacy_wreck", LegacyWreck::new, MobCategory.MISC, b -> b.sized(1F, 1F).noSummon().clientTrackingRange(4));

    /** Une ligne de la table ; {@code kind} : b bloc, i objet, f fluide, e entité. */
    public record Line(String kind, Identifier from, Identifier to) {}

    private AdAstraAliases() {}

    static void init(IEventBus bus) {
        ENTITIES.register(bus);
        bus.addListener((RegisterEvent e) -> {
            String kind = kind(e.getRegistry());
            if (kind == null) return;
            for (Line line : table()) if (line.kind().equals(kind)) e.getRegistry().addAlias(line.from(), line.to());
        });
        LegacyContents.init();
    }

    private static String kind(Registry<?> registry) {
        if (registry == BuiltInRegistries.BLOCK) return "b";
        if (registry == BuiltInRegistries.ITEM) return "i";
        if (registry == BuiltInRegistries.FLUID) return "f";
        return registry == BuiltInRegistries.ENTITY_TYPE ? "e" : null;
    }

    public static List<Line> table() {
        try (var in = new BufferedReader(new InputStreamReader(AdAstraAliases.class.getResourceAsStream(TABLE), StandardCharsets.UTF_8))) {
            return in.lines().filter(l -> !l.startsWith("#") && !l.isBlank()).map(l -> l.split(" "))
                    .map(p -> new Line(p[0], Identifier.parse(p[1]), Identifier.parse(p[2]))).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
//?}
