package fr.geoventure.geospace.registry;

import fr.geoventure.geontm.registration.Reg;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.RegistryObject;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;

/** The two note effects named by hbm-space's ParticleUtil. */
public final class SpaceParticles {
    private static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, NtmSpace.MOD_ID);
    private static final Reg REG = Reg.of(PARTICLES);

    public static final RegistryObject<SimpleParticleType> DUOEWE =
            REG.register(Registries.PARTICLE_TYPE, "duoewe", () -> new SimpleParticleType(false) {
            });
    public static final RegistryObject<SimpleParticleType> DUODEC =
            REG.register(Registries.PARTICLE_TYPE, "duodec", () -> new SimpleParticleType(false) {
            });

    private SpaceParticles() {
    }

    public static void init() {
    }
}
