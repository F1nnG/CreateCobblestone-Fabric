package net.createcobblestone.fabric.blocks;

import net.createcobblestone.fabric.data.GeneratorType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

public class MechanicalGeneratorBlockItem extends BlockItem {

    public MechanicalGeneratorBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context, @NotNull TooltipDisplay display, @NotNull Consumer<Component> tooltip, @NotNull TooltipFlag tooltipFlag) {
        GeneratorType type = GeneratorType.fromItemStack(stack);

        if (type != GeneratorType.NONE) {
            tooltip.accept(
                    Component.translatable("block.createcobblestone.generators.hovertext.itemprefix")
                            .append(type.getBlock().getName())
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        } else {
            tooltip.accept(
                    Component.translatable("block.createcobblestone.generators.hovertext.no_item")
                            .withStyle(ChatFormatting.DARK_GRAY)
            );
        }

        super.appendHoverText(stack, context, display, tooltip, tooltipFlag);
    }
}
