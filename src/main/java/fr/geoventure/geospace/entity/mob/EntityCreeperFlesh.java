package fr.geoventure.geospace.entity.mob;

import fr.geoventure.geontm.entity.mob.EntityCreeperBase;
import fr.geoventure.geontm.explosion.vanillant.ExplosionVNT;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockAllocatorBulkie;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockMutatorBulkie;
import fr.geoventure.geontm.explosion.vanillant.standard.BlockProcessorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.EntityProcessorStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.ExplosionEffectStandard;
import fr.geoventure.geontm.explosion.vanillant.standard.PlayerProcessorStandard;
import fr.geoventure.geontm.particle.helper.ParticleCreators;
import fr.geoventure.geospace.registry.PopulateBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;

/**
 * hbm-space {@code EntityCreeperFlesh}, the creeper of Laythe's tumor caves: it bursts in a shower of giblets and its
 * explosion turns the blocks it breaks into {@code geospace:tumor} (radius 4, or 7 when charged; GEONTM's bulkie allocator
 * and mutator, as the volatile creeper's slag).
 */
public class EntityCreeperFlesh extends EntityCreeperBase {

    public EntityCreeperFlesh(EntityType<? extends EntityCreeperFlesh> type, Level level) {
        super(type, level);
    }

    /**
     * 1.7 {@code func_146077_cc}: the giblets packet ({@code cDiv} 2; GEONTM's giblet handler has no count divisor, so the
     * full count shows), then the explosion. The creeper is removed by {@link EntityCreeperBase} before this runs.
     */
    @Override
    protected void detonate(ServerLevel level) {
        ParticleCreators.giblets(level, this, 0, 2);

        ExplosionVNT vnt = new ExplosionVNT(level, getX(), getY(), getZ(), isPowered() ? 7 : 4, this);
        vnt.setBlockAllocator(new BlockAllocatorBulkie(30, isPowered() ? 16 : 8));
        vnt.setBlockProcessor(new BlockProcessorStandard()
                .withBlockEffect(new BlockMutatorBulkie(PopulateBlocks.TUMOR.get().defaultBlockState())));
        vnt.setEntityProcessor(new EntityProcessorStandard().withRangeMod(0.25F));
        vnt.setPlayerProcessor(new PlayerProcessorStandard());
        vnt.setSFX(new ExplosionEffectStandard());
        vnt.explode();
    }

    /**
     * hbm-space's {@code ChunkProviderLaythe.getPossibleCreatures}: a monster spawn on Laythe draws from the flesh
     * creeper list (and only from it) when the block below is {@code tumor}; Laythe's biomes list no other monster. The
     * creeper is listed on the Laythe biomes and this keeps it to the tumor. The type's rule is vanilla's monster rule.
     */
    @Override
    public boolean checkSpawnRules(LevelAccessor level, EntitySpawnReason reason) {
        if (reason != EntitySpawnReason.NATURAL && reason != EntitySpawnReason.CHUNK_GENERATION) return true;
        BlockPos below = blockPosition().below();
        return level.getBlockState(below).is(PopulateBlocks.TUMOR.get()) && super.checkSpawnRules(level, reason);
    }
}
