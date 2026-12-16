package fr.geoventure.geospace.fork;

import net.minecraft.world.entity.EntityTypes;

import fr.geoventure.geontm.blocks.machine.BlockRefueler;
import fr.geoventure.geontm.blocks.generic.BlockWandLoot;
import fr.geoventure.geontm.entity.mob.EntityMaskMan;
import fr.geoventure.geontm.handler.ArmorModEvents;
import fr.geoventure.geontm.interfaces.ILookOverlay;
import fr.geoventure.geontm.tileentity.machine.TileEntityMachineTeleporter;
import fr.geoventure.geontm.tileentity.machine.TileEntityRefueler;
import fr.geoventure.geospace.registry.SpaceItems;
import fr.geoventure.geospace.registry.SpaceSpecialItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import fr.geoventure.geontm.blocks.ModBlocks;
import fr.geoventure.geontm.entity.logic.EntityPlaneBase;
import fr.geoventure.geontm.explosion.ExplosionTom;
import fr.geoventure.geontm.explosion.vanillant.ExplosionVNT;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockAllocatorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockMutatorDebris;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockProcessorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.EntityProcessorCross;
import fr.geoventure.geontm.explosion.vanillant.standard.PlayerProcessorStandard;
import fr.geoventure.geontm.items.food.ItemLemon;
import fr.geoventure.geontm.items.food.ItemPancake;
import fr.geoventure.geontm.items.special.ItemEnergy;
import fr.geoventure.geontm.particle.helper.ExplosionCreator;
import fr.geoventure.geontm.tileentity.machine.storage.TileEntityFileCabinet;
import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.Ids;
import fr.geoventure.geocore.registry.Entities;
import fr.geoventure.geocore.registry.Substitutions;
import fr.geoventure.geocore.world.Compat;
import fr.geoventure.geocore.world.CompatConsumables;
import fr.geoventure.geocore.world.Spawns;
import java.util.List;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Space changes to GEONTM explosions, cabinet contents and consumable containers. */
public final class ForkTweaks {

    private ForkTweaks() {}

    /** Space 1.7 ModItems food values, applied before construction while retaining each item's class and other properties. */
    public static void substituteFoods() {
        substituteLemon("bio_wafer", 4, 0.6F);
        substituteLemon("fooditem", 2, 0.6F);
        substituteLemon("pudding", 6, 0.6F);
        // ItemPancake's 1.7 constructor calls setAlwaysEdible in addition to its authored nutrition and saturation.
        Substitutions.item(NtmSpace.MOD_ID, "geontm:pancake", properties -> new ItemPancake(
                CompatConsumables.foodAlwaysEdible(properties, 20, 1.0F, List.of())));
    }

    private static void substituteLemon(String id, int nutrition, float saturation) {
        Substitutions.item(NtmSpace.MOD_ID, "geontm:" + id, properties -> new ItemLemon(
                CompatConsumables.food(properties, nutrition, saturation, List.of()), id));
    }

    private static boolean started;

    public static synchronized void init() {
        if (started) return;
        started = true;
        // Keep Host's late death-cancellation and mob-loot gates; the causing player includes indirect player kills.
        ArmorModEvents.KILLED_BY_PLAYER.register((entity, killer) -> {
            if (entity instanceof Villager && killer instanceof ServerPlayer) {
                Compat.spawnAtLocation(entity, (ServerLevel) entity.level(),
                        new ItemStack(SpaceItems.FLESH.get(), 5), 0F);
            }
        });
        ILookOverlay.PROVIDERS.register(ForkTweaks::refueler);
        SpaceItemEvents.init();
        ExplosionTom.lavaRadius = 500;
        BlockWandLoot.scaleInventoryDraws = true;
        EntityPlaneBase.CRASH.register((plane, x, y, z) -> ExplosionCreator.composeEffectLarge(plane.level(), x, y, z));
        TileEntityFileCabinet.TICK.register(ForkTweaks::soyuz);
        TileEntityMachineTeleporter.SENT.register(ForkTweaks::bread);
        // 1.7 Space EntityMaskMan.dropFewItems:119 drops the V1 where NTM drops the bottled cloud
        // (M65, coin and skull stay), through the actual custom-loot slot on every loader.
        EntityMaskMan.SPECIAL_DROP = () -> new ItemStack(SpaceSpecialItems.V1.get());
        ItemEnergy.EMPTY.register(id -> id.equals("coffee")
                ? BuiltInRegistries.ITEM.getOptional(Ids.of("geospace", "cmug_empty")).orElse(null) : null);
    }

    /** hbm-space {@code TileEntityFileCabinet.updateEntity}'s soyuz check. */
    static void soyuz(TileEntityFileCabinet cabinet) {
        Level level = cabinet.getLevel();
        if (level == null || level.isClientSide()) return;
        for (int i = 0; i < cabinet.getContainerSize(); i++) {
            ItemStack slot = cabinet.getItem(i);
            if (slot.isEmpty() || !BuiltInRegistries.ITEM.getKey(slot.getItem()).toString().startsWith("geontm:missile_soyuz")) continue;
            BlockPos pos = cabinet.getBlockPos();
            double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
            ExplosionVNT xnt = new ExplosionVNT(level, x, y, z, 15);
            xnt.setBlockAllocator(new BlockAllocatorStandard(48));
            xnt.setBlockProcessor(new BlockProcessorStandard().setNoDrop()
                    .withBlockEffect(new BlockMutatorDebris(() -> ModBlocks.block_slag.get().defaultBlockState())));
            xnt.setEntityProcessor(new EntityProcessorCross(7.5D).withRangeMod(3));
            xnt.setPlayerProcessor(new PlayerProcessorStandard());
            xnt.explode();
            // 1.7 composeEffect(15, 5, 1, 45, 10, 16, 50, 1, 3, -2, 200) = composeEffectStandard
            ExplosionCreator.composeEffectStandard(level, x, y, z);
            if (cabinet.isRemoved()) return;
        }
    }


    /** hbm-space {@code TileEntityMachineTeleporter.teleport}: a sent bread item leaves a slime at the exit. */
    static void bread(Entity sent, ServerLevel destination, Vec3 exit) {
        if (!(sent instanceof ItemEntity item) || !item.getItem().is(Items.BREAD)) return;
        Slime slime = Entities.createTriggered(EntityTypes.SLIME, destination);
        slime.setPos(exit.x, exit.y, exit.z);
        slime.setYRot(sent.getYRot());
        slime.setXRot(sent.getXRot());
        Spawns.finalizeTriggered(slime, destination);
        // 1.7's slime is size 1, 2 or 4 at equal odds
        slime.setSize(1 << slime.getRandom().nextInt(3), true);
        destination.addFreshEntity(slime);
    }

    /** hbm-space {@code BlockRefueler.printHook}; the readout contains no client-only state. */
    static ILookOverlay.Data refueler(Level level, BlockPos pos,
                                                       Player player) {
        if (!(level.getBlockState(pos).getBlock() instanceof BlockRefueler block)
                || !(level.getBlockEntity(pos) instanceof TileEntityRefueler refueler)) return null;
        var type = refueler.tank.getTankType();
        return new ILookOverlay.Data(block.getName().getString(), 0xffff00, 0x404000,
                List.of("&[" + type.getColor() + "&]" + type.getDisplayNameString()));
    }
}
