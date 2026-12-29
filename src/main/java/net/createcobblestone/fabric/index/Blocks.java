package net.createcobblestone.fabric.index;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlock;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlockItem;
import net.createcobblestone.fabric.data.GeneratorType;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class Blocks {

    public static final Identifier MECHANICAL_GENERATOR_ID = CreateCobblestoneFabric.asResource("mechanical_generator");

    public static MechanicalGeneratorBlock MECHANICAL_GENERATOR_BLOCK;
    public static MechanicalGeneratorBlockItem MECHANICAL_GENERATOR_ITEM;

    public static void register() {
        CreateCobblestoneFabric.LOGGER.info("Registering blocks for " + CreateCobblestoneFabric.NAME);

        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, MECHANICAL_GENERATOR_ID);
        MECHANICAL_GENERATOR_BLOCK = Registry.register(BuiltInRegistries.BLOCK, key, new MechanicalGeneratorBlock(
                BlockBehaviour.Properties.of().setId(key).mapColor(MapColor.COLOR_BROWN).noOcclusion()));
    }

    public static void registerItems() {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, MECHANICAL_GENERATOR_ID);
        // "No type" is the default data of the item, so unset generators stack however they were obtained
        MECHANICAL_GENERATOR_ITEM = new MechanicalGeneratorBlockItem(MECHANICAL_GENERATOR_BLOCK, new Item.Properties()
                .setId(key)
                .useBlockDescriptionPrefix()
                .component(DataComponents.BLOCK_ENTITY_DATA, GeneratorType.NONE.toBlockEntityData()));
        MECHANICAL_GENERATOR_ITEM.registerBlocks(Item.BY_BLOCK, MECHANICAL_GENERATOR_ITEM);
        Registry.register(BuiltInRegistries.ITEM, key, MECHANICAL_GENERATOR_ITEM);
    }
}
