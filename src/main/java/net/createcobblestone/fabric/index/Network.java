package net.createcobblestone.fabric.index;

import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.data.GeneratorTypesPayload;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.resources.Identifier;

public class Network {
    public static final Identifier GENERATOR_TYPES_PACKET = CreateCobblestoneFabric.asResource("generator_types_packet");

    public static void register() {
        CreateCobblestoneFabric.LOGGER.info("Registering packets for " + CreateCobblestoneFabric.NAME);

        PayloadTypeRegistry.clientboundPlay().register(GeneratorTypesPayload.TYPE, GeneratorTypesPayload.STREAM_CODEC);
    }
}
