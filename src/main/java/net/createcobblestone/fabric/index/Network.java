package net.createcobblestone.fabric.index;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.data.GeneratorTypeLoader;
import net.createcobblestone.fabric.data.GeneratorTypesPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;


public class Network {
    public static final ResourceLocation GENERATOR_TYPES_PACKET = CreateCobblestoneFabric.asResource("generator_types_packet");

    public static void handleGeneratorTypesOnClient(final GeneratorTypesPayload payload, final IPayloadContext ctx) {
        ctx.enqueueWork(() -> GeneratorTypeLoader.loadGeneratorTypesFromPacket(payload));
    }
}
