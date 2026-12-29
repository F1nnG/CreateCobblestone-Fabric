package net.createcobblestone.fabric.index;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class BlockEntities {
    public static BlockEntityType<MechanicalGeneratorBlockEntity> MECHANICAL_GENERATOR;

    public static void register() {
        CreateCobblestoneFabric.LOGGER.info("Registering blockEntities for " + CreateCobblestoneFabric.NAME);

        MECHANICAL_GENERATOR = Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, Blocks.MECHANICAL_GENERATOR_ID,
                FabricBlockEntityTypeBuilder.create(MechanicalGeneratorBlockEntity::new, Blocks.MECHANICAL_GENERATOR_BLOCK).build());

        // Create Fly and vanilla use the Container directly, this is for pipes and storage of other mods
        ItemStorage.SIDED.registerForBlockEntity(ContainerStorage::of, MECHANICAL_GENERATOR);
    }
}
