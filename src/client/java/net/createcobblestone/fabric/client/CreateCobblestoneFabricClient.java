package net.createcobblestone.fabric.client;

import com.zurrtum.create.api.behaviour.BlockEntityBehaviour;
import com.zurrtum.create.client.AllBlockEntityRenders;
import com.zurrtum.create.client.catnip.lang.FontHelper;
import com.zurrtum.create.client.foundation.blockEntity.behaviour.audio.KineticAudioBehaviour;
import com.zurrtum.create.client.content.kinetics.base.SingleAxisRotatingVisual;
import com.zurrtum.create.client.foundation.item.ItemDescription;
import com.zurrtum.create.client.foundation.item.KineticStats;
import com.zurrtum.create.client.foundation.item.TooltipModifier;
import net.createcobblestone.fabric.data.GeneratorTypeLoader;
import net.createcobblestone.fabric.data.GeneratorTypesPayload;
import net.createcobblestone.fabric.index.BlockEntities;
import net.createcobblestone.fabric.index.Blocks;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.world.item.Item;

public class CreateCobblestoneFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(GeneratorTypesPayload.TYPE,
                (payload, context) -> GeneratorTypeLoader.loadGeneratorTypesFromPacket(payload));

        // The visual only draws the shaft, so the renderer always has to run as well for the block on the sides
        AllBlockEntityRenders.visual(BlockEntities.MECHANICAL_GENERATOR,
                MechanicalGeneratorRenderer::new, SingleAxisRotatingVisual::shaft, be -> false);

        BlockEntityBehaviour.addClient(BlockEntities.MECHANICAL_GENERATOR, KineticAudioBehaviour::new);
        BlockEntityBehaviour.addClient(BlockEntities.MECHANICAL_GENERATOR, MechanicalGeneratorTooltipBehaviour::new);

        Item item = Blocks.MECHANICAL_GENERATOR_ITEM;
        TooltipModifier.REGISTRY.register(item, new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                .andThen(TooltipModifier.mapNull(KineticStats.create(item))));
    }
}
