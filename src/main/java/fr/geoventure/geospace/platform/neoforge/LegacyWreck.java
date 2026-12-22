package fr.geoventure.geospace.platform.neoforge;

//? if neoforge {
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Une fusée, un rover ou un atterrisseur d'Ad Astra laissé dans le monde : rend sa soute et l'équivalent de l'engin, puis
 * s'efface. Les projectiles et tourbillons, sans objet, s'effacent sans rien rendre.
 */
public final class LegacyWreck extends Entity {

    private final List<ItemStack> contents = new ArrayList<>();

    public LegacyWreck(EntityType<? extends LegacyWreck> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput in) {
        contents.clear();
        in.read("Contents", ItemStack.OPTIONAL_CODEC.listOf()).ifPresent(contents::addAll);
        Identifier old = Identifier.tryParse(in.getStringOr("id", ""));
        if (old == null || !old.getNamespace().equals("ad_astra")) return;
        // Le rover et les fusées ont un objet du même nom ; l'atterrisseur n'en a jamais eu.
        if (old.getPath().startsWith("tier_")) BuiltInRegistries.ITEM.getOptional(old).ifPresent(item -> contents.add(new ItemStack(item)));
        ListTag hold = new ListTag();
        in.listOrEmpty("Inventory", CompoundTag.CODEC).forEach(hold::add);
        contents.addAll(LegacyContents.read(hold, in.lookup()));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput out) {
        out.store("Contents", ItemStack.OPTIONAL_CODEC.listOf(), List.copyOf(contents));
    }

    public List<ItemStack> contents() {
        return contents;
    }

    @Override
    public void tick() {
        if (!(level() instanceof ServerLevel level)) return;
        LegacyContents.drop(level, getX(), getY() + 0.5, getZ(), contents);
        contents.clear();
        discard();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return false;
    }
}
//?}
