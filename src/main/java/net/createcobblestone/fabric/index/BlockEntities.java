package net.createcobblestone.fabric.index;

import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlockEntity;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorVisual;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorRenderer;

import static net.createcobblestone.fabric.CreateCobblestoneFabric.REGISTRATE;
import static net.createcobblestone.fabric.index.Blocks.MECHANICAL_GENERATOR_BLOCK;

public class BlockEntities {
    public static BlockEntityEntry<MechanicalGeneratorBlockEntity> MECHANICAL_GENERATOR;

    public static void register() {
        CreateCobblestoneFabric.LOGGER.info("Registering blockEntities for " + CreateCobblestoneFabric.NAME);

        MECHANICAL_GENERATOR = REGISTRATE
                .blockEntity("mechanical_generator", MechanicalGeneratorBlockEntity::new)
                .visual(() -> MechanicalGeneratorVisual::new)
                .validBlocks(MECHANICAL_GENERATOR_BLOCK)
                .renderer(() -> MechanicalGeneratorRenderer::new)
                .register();
    }
}
