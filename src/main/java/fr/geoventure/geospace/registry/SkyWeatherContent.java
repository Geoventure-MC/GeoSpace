package fr.geoventure.geospace.registry;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.sounds.SoundEvent;

/**
 * The common half of the bodies' weather and sky objects: each body's rain and thunder applied to its level
 * ({@link fr.geoventure.geospace.weather.BodyWeather}), Duna's dust storms ({@link fr.geoventure.geospace.weather.DustStorm}), and the
 * satellites and stations the client draws in the sky ({@link fr.geoventure.geospace.satellite.SatelliteSky}). The client half is
 * {@link fr.geoventure.geospace.client.SkyWeatherClient}.
 *
 * <p>Sound: hbm-space's {@code misc.rumble}, which {@code WorldProviderEve} played (as {@code geontm:misc.rumble}) when one
 * of Eve's lightning flashes began; GEONTM has no such sound, so it is this mod's.
 */
public final class SkyWeatherContent {

    public static final DeferredRegister.Sounds SOUNDS = DeferredRegister.createSounds(NtmSpace.MOD_ID);
    private static final Registrar REG = Registrar.of(SOUNDS);

    public static final RegistryObject<SoundEvent> MISC_RUMBLE = REG.sound("misc.rumble");
    /** The authored six-track game/creative music pool used outside the overworld. */
    public static final RegistryObject<SoundEvent> MUSIC_GAME_SPACE = REG.sound("music.game.space");

    private SkyWeatherContent() {}

    public static void init() {
        fr.geoventure.geospace.weather.BodyWeather.init();
        fr.geoventure.geospace.weather.DustStorm.init();
        fr.geoventure.geospace.satellite.SatelliteSky.init();
    }
}
