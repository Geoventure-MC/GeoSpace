package fr.geoventure.geospace.world.structure;

import fr.geoventure.geospace.NtmSpace;
import fr.geoventure.geocore.registry.DeferredRegister;
import fr.geoventure.geocore.registry.Registrar;
import fr.geoventure.geocore.registry.RegistryObject;
import fr.geoventure.geocore.world.Structures;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;

/**
 * The planet structures' types: {@code geospace:body_nbt} (hbm-space's NBT structures and the meteor dungeon, per body,
 * {@link BodyNbtStructure}; its pieces are GEONTM's {@code geontm:nbt_component}) and {@code geospace:body_dungeon} (the
 * spaceship and Ike's tomb, {@link BodyDungeonStructure}, piece {@code geospace:body_dungeon_piece}). The structures,
 * structure sets and their placement are data ({@code data/geospace/worldgen/structure}, {@code structure_set}).
 */
public final class SpaceStructureTypes {

    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES =
            DeferredRegister.create(Registries.STRUCTURE_TYPE, NtmSpace.MOD_ID);
    public static final DeferredRegister<StructurePieceType> STRUCTURE_PIECES =
            DeferredRegister.create(Registries.STRUCTURE_PIECE, NtmSpace.MOD_ID);
    private static final Registrar REG = Registrar.of(STRUCTURE_TYPES, STRUCTURE_PIECES);

    public static final RegistryObject<StructureType<BodyNbtStructure>> BODY_NBT =
            REG.register(Registries.STRUCTURE_TYPE, "body_nbt", () -> Structures.type(BodyNbtStructure.CODEC));
    public static final RegistryObject<StructureType<BodyDungeonStructure>> BODY_DUNGEON =
            REG.register(Registries.STRUCTURE_TYPE, "body_dungeon", () -> Structures.type(BodyDungeonStructure.CODEC));
    public static final RegistryObject<StructurePieceType> BODY_DUNGEON_PIECE =
            REG.register(Registries.STRUCTURE_PIECE, "body_dungeon_piece", () -> (StructurePieceType) BodyDungeonStructure.Piece::new);

    private SpaceStructureTypes() {}

    /** Registers the types and the 1.7 spawns ({@link SpaceStructures}). */
    public static void init() {
        SpaceStructures.registerSpawns();
    }
}
