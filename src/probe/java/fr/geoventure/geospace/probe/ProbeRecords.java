package fr.geoventure.geospace.probe;

import fr.geoventure.geontm.inventory.fluid.FluidType;
import fr.geoventure.geospace.entity.mob.EntityMoonCow;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Entities;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.animal.cow.Cow;

/**
 * The probe's entries in every registry of records NTM: Space adds to (GEONTM's {@code NamedRegistry}s and the other
 * name-keyed tables, fluids, fluid traits, materials, hazard types, effects, computer components) and in the vanilla
 * registries through GeoCore (an entity type with attributes, a spawn placement and a renderer; a mob effect). Each
 * name is in the probe's namespace, so the two addons' entries sit side by side; {@link ProbeRegistryGameTests} checks
 * both are there, in registration order, and that taking a name twice is refused.
 */
public final class ProbeRecords {

    private static final String NS = ProbeEntry.MOD_ID;

    // ---------------------------------------------------------------------------------------- vanilla registries

    public static final DeferredRegister.EntityTypes ENTITY_TYPES = DeferredRegister.createEntityTypes(NS);
    public static final DeferredRegister<MobEffect> EFFECTS = DeferredRegister.create(() -> Registries.MOB_EFFECT, NS);
    private static final Registrar REG = Registrar.of(ENTITY_TYPES);

    /** A second moon cow type: NTM: Space's entity class and renderer under the probe's id. */
    public static final Registrar.EntityHandle<EntityMoonCow> PROBE_COW = REG.entity("probe_cow", key -> Entities.build(
            Entities.noLoot(EntityType.Builder.<EntityMoonCow>of(EntityMoonCow::new, MobCategory.CREATURE))
                    .sized(0.9F, 1.3F).clientTrackingRange(5).updateInterval(3), key));

    public static final RegistryObject<MobEffect> PROBE_EFFECT = EFFECTS.register("probe", ProbeEffect::new);

    public static final class ProbeEffect extends MobEffect {
        public ProbeEffect() {
            super(MobEffectCategory.NEUTRAL, 0x40FF40);
        }
    }

    // ---------------------------------------------------------------------------------------- GEONTM's registries

    public static final String NAME = NS + ":probe";

    public static fr.geoventure.geontm.saveddata.satellites.SatelliteType SATELLITE;
    public static fr.geoventure.geontm.entity.logic.BomberPayload BOMBER;
    public static fr.geoventure.geontm.entity.projectile.EntityBombletZeta.Kind BOMBLET;
    public static fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.WarheadType WARHEAD;
    public static fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.FuelType MISSILE_FUEL;
    /** Between UV (3) and NTM: Space's X-ray (4): the two spectra interleave by strength. */
    public static fr.geoventure.geontm.items.machine.ItemFELCrystal.EnumWavelengths WAVELENGTH;
    public static fr.geoventure.geontm.items.machine.ItemCassette.TrackType TRACK;
    public static fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumBurnFunc BURN;
    public static fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumDepleteFunc DEPLETE;
    public static fr.geoventure.geontm.inventory.material.NTMMaterial MATERIAL;
    public static fr.geoventure.geontm.hazard.type.IHazardType HAZARD;
    public static fr.geoventure.geontm.particle.helper.GeoNtmEffectNT PARTICLE;
    public static fr.geoventure.geontm.api.computer.ComputerComponents.Component<fr.geoventure.geontm.tileentity.machine.TileEntityMachineFluidTank> COMPONENT;
    /** An GEONTM fluid of the probe's ({@code Fluids.register}), its properties in {@code data/geoprobe/fluid_property}. */
    public static FluidType PROBE_FUEL;

    /** Material ids are runtime numbers (never saved); NTM: Space uses 24,000 and up. */
    public static final int MATERIAL_ID = 31_000;

    private ProbeRecords() {}

    public static void init() {
        SATELLITE = fr.geoventure.geontm.saveddata.satellites.SatelliteType.register(NAME, ProbeSatellite::new,
                com.mojang.serialization.MapCodec.unit(ProbeSatellite::new), null);
        BOMBER = fr.geoventure.geontm.entity.logic.BomberPayload.register(NAME,
                (level, x, y, z) -> fr.geoventure.geontm.entity.logic.EntityBomber.create(level, x, y, z, 75, 125, 1000, NAME), bomber -> {});
        BOMBLET = fr.geoventure.geontm.entity.projectile.EntityBombletZeta.KINDS.register(
                new fr.geoventure.geontm.entity.projectile.EntityBombletZeta.Kind(NAME, zeta -> {}));
        WARHEAD = fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.WarheadType.register(NAME, () -> Component.literal("Probe"),
                missile -> {}, null);
        MISSILE_FUEL = fr.geoventure.geontm.items.weapon.ItemCustomMissilePart.FuelType.register(NAME, "probe", ChatFormatting.GREEN,
                null, null, null);
        WAVELENGTH = fr.geoventure.geontm.items.machine.ItemFELCrystal.EnumWavelengths.register(NS + ":far_uv", 3.5D,
                "wavelengths.name.uv", "wavelengths.waveRange.uv", 0x40FF40, 0x40FF40, ChatFormatting.GREEN, entity -> {});
        TRACK = fr.geoventure.geontm.items.machine.ItemCassette.TrackType.register(NS + ":PROBE", "Probe", null,
                fr.geoventure.geontm.items.machine.ItemCassette.SoundType.LOOP, 0x40FF40, 10);
        BURN = fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumBurnFunc.register(NS + ":FLAT", "trait.rbmx.flux.linear", null,
                (flux, enrichment, reactivity, selfRate) -> flux);
        DEPLETE = fr.geoventure.geontm.items.machine.ItemRBMKRod.EnumDepleteFunc.register(NS + ":FLAT", e -> 1D);
        MATERIAL = fr.geoventure.geontm.inventory.material.Mats.register(MATERIAL_ID, "probium").colors(0x40FF40, 0x103F10, 0x40FF40);
        HAZARD = fr.geoventure.geontm.hazard.HazardRegistry.registerType(fr.geoventure.geocore.Ids.of(NS, "probe"), new ProbeHazard());
        PARTICLE = fr.geoventure.geontm.particle.helper.GeoNtmEffectNT.register(NAME);
        Map<String, fr.geoventure.geontm.api.computer.ComputerComponents.Method<fr.geoventure.geontm.tileentity.machine.TileEntityMachineFluidTank>> methods =
                new LinkedHashMap<>();
        methods.put("getFill", (tank, args) -> new Object[] {tank.tank.getFill()});
        COMPONENT = fr.geoventure.geontm.api.computer.ComputerComponents.register(fr.geoventure.geontm.tileentity.machine.TileEntityMachineFluidTank.class,
                "geoprobe_tank", methods, () -> fr.geoventure.geontm.blocks.machine.ModMachineBlocks.machine_fluidtank.get());

        // fluid traits: a parameterised trait and a flag, both usable in any fluid_property file and patch
        fr.geoventure.geontm.inventory.fluid.FluidProperties.registerTrait(ProbeTrait.NAME, ProbeTrait.class,
                json -> new ProbeTrait(json.get("level").getAsInt()), trait -> {
                    com.google.gson.JsonObject json = new com.google.gson.JsonObject();
                    json.addProperty("level", ((ProbeTrait) trait).level);
                    return json;
                });
        fr.geoventure.geontm.inventory.fluid.FluidProperties.registerFlag(NS + ":inert", ProbeFlag.INSTANCE);
        PROBE_FUEL = fr.geoventure.geontm.inventory.fluid.Fluids.register(NS, "probe_fuel", 0x40FF40);
        fr.geoventure.geontm.inventory.fluid.FluidProperties.applyBundled(ProbeRecords.class, List.of(PROBE_FUEL));
        fr.geoventure.geontm.inventory.fluid.FluidProperties.applyBundledPatches(ProbeRecords.class, NS);
        fr.geoventure.geontm.inventory.fluid.Fluids.declareVanilla(NS, List.of(PROBE_FUEL));

        // vanilla registries: attributes, placement
        fr.geoventure.geocore.registry.LivingAttributes.register(PROBE_COW, Cow::createAttributes);
        fr.geoventure.geocore.world.Spawns.placement(() -> PROBE_COW.get(), fr.geoventure.geocore.world.Spawns.Placement.ON_GROUND,
                fr.geoventure.geocore.world.Spawns.Rule.MOB);
    }

    /** The probe's fluid trait ({@code "traits": {"geoprobe:marker": {"level": n}}}). */
    public static final class ProbeTrait {
        public static final String NAME = ProbeEntry.MOD_ID + ":marker";
        public final int level;

        public ProbeTrait(int level) {
            this.level = level;
        }
    }

    /** The probe's fluid flag ({@code "flags": ["geoprobe:inert"]}). */
    public static final class ProbeFlag {
        public static final ProbeFlag INSTANCE = new ProbeFlag();

        private ProbeFlag() {}
    }

    public static final class ProbeSatellite extends fr.geoventure.geontm.saveddata.satellites.Satellite {
        @Override
        public fr.geoventure.geontm.saveddata.satellites.SatelliteType type() {
            return SATELLITE;
        }

        @Override
        public String getType() {
            return "Probe";
        }
    }

    /** A hazard that does nothing: only its name is under test. */
    public static final class ProbeHazard implements fr.geoventure.geontm.hazard.type.IHazardType {
        @Override
        public void onUpdate(net.minecraft.world.entity.LivingEntity target, double level, net.minecraft.world.item.ItemStack stack) {}

        @Override
        public void updateEntity(net.minecraft.world.entity.item.ItemEntity item, double level) {}

        @Override
        public void addHazardInformation(net.minecraft.world.entity.player.Player player, List<Component> list, double level,
                                         net.minecraft.world.item.ItemStack stack,
                                         List<fr.geoventure.geontm.hazard.modifier.IHazardModifier> modifiers) {}
    }
}
