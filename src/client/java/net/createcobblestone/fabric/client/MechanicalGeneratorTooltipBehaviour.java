package net.createcobblestone.fabric.client;

import com.zurrtum.create.client.foundation.blockEntity.behaviour.tooltip.KineticTooltipBehaviour;
import net.createcobblestone.fabric.blocks.MechanicalGeneratorBlockEntity;
import net.createcobblestone.fabric.data.GeneratorType;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Shown when looking at the generator with goggles. Create Fly keeps this out of the block entity itself.
 */
public class MechanicalGeneratorTooltipBehaviour extends KineticTooltipBehaviour<MechanicalGeneratorBlockEntity> {

    public MechanicalGeneratorTooltipBehaviour(MechanicalGeneratorBlockEntity be) {
        super(be);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
        boolean added = super.addToGoggleTooltip(tooltip, isPlayerSneaking);

        GeneratorType type = blockEntity.type;
        if (type == GeneratorType.NONE) {
            return added;
        }

        CreateCobblestoneLang
                .translate("gui.goggles.generators.itemprefix", type.getBlock().getName())
                .style(ChatFormatting.GREEN)
                .forGoggles(tooltip);

        return true;
    }
}
