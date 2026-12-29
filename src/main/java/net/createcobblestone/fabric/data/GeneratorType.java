package net.createcobblestone.fabric.data;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.index.BlockEntities;
import net.createcobblestone.fabric.index.Config;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.NotNull;

import java.util.*;

public class GeneratorType {
    /**
     * All types that are loaded now. Replaced as a whole and never changed, because in singleplayer the client and
     * the server share it: a generator must not tick while the list is half filled, that would reset its type.
     */
    private record Loaded(Map<String, GeneratorType> byId, Map<Identifier, GeneratorType> byBlock) {
    }

    private static volatile Loaded loaded = new Loaded(Map.of(), Map.of());

    private static final Map<String, String> LEGACY_IDS = Map.of(
            "cobblestone",       "createcobblestone:generator_types/cobblestone.json",
            "stone",             "createcobblestone:generator_types/stone.json",
            "basalt",            "createcobblestone:generator_types/basalt.json",
            "limestone",         "createcobblestone:generator_types/limestone.json",
            "scoria",            "createcobblestone:generator_types/scoria.json",
            "deepslate",         "createcobblestone:generator_types/deepslate.json",
            "cobbled_deepslate", "createcobblestone:generator_types/cobbled_deepslate.json"
    );
    private static final Set<String> DEEPSLATE_PATHS = Set.of(
            "createcobblestone:generator_types/deepslate.json",
            "createcobblestone:generator_types/cobbled_deepslate.json"
    );

    private final String id;
    private final Identifier block;
    private final int generatorStress;
    private final float outputPerSecondPerRpm;
    private final int generatorStorage;

    public static final GeneratorType NONE = new GeneratorType("none", BuiltInRegistries.BLOCK.getKey(Blocks.AIR), -1, -1, -1);

    private GeneratorType(String id, Identifier block, int generatorStress, float outputPerSecondPerRpm, int generatorStorage) {
        this.id = id;
        this.block = block;

        this.generatorStress = generatorStress;
        this.outputPerSecondPerRpm = outputPerSecondPerRpm;
        this.generatorStorage = generatorStorage;
    }

    /**
     * Replaces all loaded generator types with the given ones.
     */
    public static void replaceAll(List<GeneratorTypesPayload.GeneratorTypePayload> types) {
        Map<String, GeneratorType> byId = new LinkedHashMap<>();
        Map<Identifier, GeneratorType> byBlock = new HashMap<>();

        for (GeneratorTypesPayload.GeneratorTypePayload payload : types) {
            GeneratorType type = new GeneratorType(normalizeId(payload.id()), Identifier.parse(payload.block()),
                    payload.stress(), payload.ratio(), payload.storage());

            GeneratorType existing = byBlock.putIfAbsent(type.block, type);
            if (existing != null) {
                CreateCobblestoneFabric.LOGGER.error("Error initializing generator, generator type with block {} already exists (existing id: {}, new id: {})",
                        type.block, existing.id, type.id);
                continue;
            }
            byId.put(type.id, type);

            if (Config.common().enableDebugLogging.get()) {
                CreateCobblestoneFabric.LOGGER.info("Generator type {} initialized with block {} generatorStress {} outputPerSecondPerRpm {} generatorStorage {}",
                        type.id, type.block, type.generatorStress, type.outputPerSecondPerRpm, type.generatorStorage);
            }
        }

        loaded = new Loaded(byId, byBlock);
    }

    public String getId() {
        return id;
    }

    public Block getBlock() {
        return BuiltInRegistries.BLOCK.getValue(block);
    }

    public Item getItem() {
        return getBlock().asItem();
    }

    public int getGeneratorStress() {
        return (generatorStress == -1) ? Config.common().generatorStress.get() : generatorStress;
    }

    public float getOutputPerSecondPerRpm() {
        return (outputPerSecondPerRpm == -1)
                ? Config.common().outputPerSecondPerRpm.get().floatValue()
                : outputPerSecondPerRpm;
    }

    public int getStorage() {
        return (generatorStorage == -1) ? Config.common().maxStorage.get() : generatorStorage;
    }

    /**
     * The loaded type with the same id, or NONE if it no longer exists. Differs from this one after a reload.
     */
    public GeneratorType current() {
        return loaded.byId.getOrDefault(id, NONE);
    }

    public static @NotNull GeneratorType fromId(String id) {
        String norm = normalizeId(id);
        Map<String, GeneratorType> byId = loaded.byId;

        GeneratorType type = byId.get(norm);
        if (type != null) return type;

        // legacy remap
        String mapped = LEGACY_IDS.get(norm);
        if (mapped != null) {
            type = byId.get(mapped);
            if (type != null) return type;

            if (DEEPSLATE_PATHS.contains(mapped)) {
                CreateCobblestoneFabric.LOGGER.error("Deepslate generators are now added using a data pack. Please install it from the mod page. (generator: {})", mapped);
            }
        }

        // fallback
        return NONE;
    }

    public static @NotNull GeneratorType fromItemStack(ItemStack stack) {
        TypedEntityData<BlockEntityType<?>> data = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        String id = data == null ? "" : data.copyTagWithoutId().getStringOr("type", "");
        return id.isEmpty() ? NONE : fromId(id);
    }

    public static @NotNull GeneratorType fromBlock(Block block) {
        Identifier key = BuiltInRegistries.BLOCK.getKey(block);
        return Objects.requireNonNullElse(loaded.byBlock.get(key), NONE);
    }

    public static @NotNull GeneratorType fromItem(Item item) {
        Block block = Block.byItem(item);
        if (block != Blocks.AIR) {
            return fromBlock(block);
        }

        Identifier itemKey = BuiltInRegistries.ITEM.getKey(item);
        GeneratorType byItemKey = loaded.byBlock.get(itemKey);
        return Objects.requireNonNullElse(byItemKey, NONE);
    }

    public static List<GeneratorType> getTypes() {
        return List.copyOf(loaded.byId.values());
    }

    /**
     * The same data as in the original mod: {id: "createcobblestone:mechanical_generator", type: "..."}
     */
    public TypedEntityData<BlockEntityType<?>> toBlockEntityData() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", id);
        return TypedEntityData.of(BlockEntities.MECHANICAL_GENERATOR, tag);
    }

    public void writeToItemStack(ItemStack stack) {
        stack.set(DataComponents.BLOCK_ENTITY_DATA, toBlockEntityData());
    }

    private static String normalizeId(String id) {
        if (id == null || id.isEmpty()) {
            throw new IllegalArgumentException("Generator type ID cannot be null or empty");
        }
        return id.toLowerCase(Locale.ROOT);
    }
}
