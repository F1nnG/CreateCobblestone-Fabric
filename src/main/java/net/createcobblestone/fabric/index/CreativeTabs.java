package net.createcobblestone.fabric.index;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.data.GeneratorType;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

public class CreativeTabs {

    public static CreativeModeTab MAIN_TAB;

    public static void register() {
        MAIN_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, CreateCobblestoneFabric.asResource("main"),
                FabricCreativeModeTab.builder()
                        .title(Component.translatable("itemGroup.create_cobblestone"))
                        .icon(() -> new ItemStack(Blocks.MECHANICAL_GENERATOR_ITEM))
                        .displayItems((parameters, output) -> addGenerators(output))
                        .build());
    }

    private static void addGenerators(CreativeModeTab.Output output) {
        output.accept(new ItemStack(Blocks.MECHANICAL_GENERATOR_ITEM));

        for (GeneratorType type : GeneratorType.getTypes()) {
            ItemStack stack = new ItemStack(Blocks.MECHANICAL_GENERATOR_ITEM);
            type.writeToItemStack(stack);
            output.accept(stack);

            if (Config.common().enableDebugLogging.get()) {
                CreateCobblestoneFabric.LOGGER.info("Added {} generator to creative menu", type.getId());
            }
        }
    }
}
