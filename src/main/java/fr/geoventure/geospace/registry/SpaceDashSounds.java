package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.handler.ArmorDashHandler;
import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.sounds.SoundEvent;

/** Space's authored dash and stamina-refill recordings. */
public final class SpaceDashSounds {
    public static final DeferredRegister.Sounds SOUNDS = DeferredRegister.createSounds(NtmSpace.MOD_ID);
    private static final Reg REG = Reg.of(SOUNDS);
    public static final RegistryObject<SoundEvent> DASH = REG.sound("player.dash");
    public static final RegistryObject<SoundEvent> RECHARGE = REG.sound("player.dash_recharge");

    private SpaceDashSounds() {
    }

    public static void init() {
        ArmorDashHandler.sounds(DASH::get, RECHARGE::get);
    }
}
