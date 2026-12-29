package net.createcobblestone.fabric.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.level.block.Blocks;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static net.createcobblestone.fabric.CreateCobblestoneFabric.LOGGER;

public class GeneratorTypeLoader {

    private static volatile List<GeneratorTypesPayload.GeneratorTypePayload> loadedTypes = List.of();

    public static void loadGeneratorTypes(ResourceManager resourceManager) {
        List<GeneratorTypesPayload.GeneratorTypePayload> types = new ArrayList<>();

        LOGGER.info("Loading generator types from datapacks");

        Map<Identifier, Resource> resources = resourceManager.listResources("generator_types", location -> location.getPath().endsWith(".json"));

        for (Map.Entry<Identifier, Resource> entry : resources.entrySet()) {
            Identifier id = entry.getKey();
            Resource resource = entry.getValue();

            try (InputStream inputStream = resource.open()) {

                JsonObject generatorJsonData = JsonParser.parseString(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();

                String block = generatorJsonData.get("block").getAsString();

                if (BuiltInRegistries.BLOCK.getValue(Identifier.parse(block)) == Blocks.AIR) {
                    LOGGER.error("Generator type {} has no block assigned, or the block does not exist: {}", id, block);
                    continue;
                }

                int generatorStress = -1;
                float outputPerSecondPerRpm = -1;
                int generatorStorage = -1;

                if (generatorJsonData.has("enabled") && !generatorJsonData.get("enabled").getAsBoolean()) {
                    // Enabled at default, but disabled when actively disabled. Completely removes the generator type, also from creative tab.
                    continue;
                }

                if (generatorJsonData.has("stress")) {
                    generatorStress = generatorJsonData.get("stress").getAsInt();
                }

                if (generatorJsonData.has("outputPerSecondPerRpm")) {
                    outputPerSecondPerRpm = generatorJsonData.get("outputPerSecondPerRpm").getAsFloat();
                }

                if (generatorJsonData.has("storage")) {
                    generatorStorage = generatorJsonData.get("storage").getAsInt();
                }

                // Deprecated
                if (generatorJsonData.has("ratio")) {

                    if (generatorJsonData.has("outputPerSecondPerRpm")) {
                        LOGGER.error("Generator type {} has both ratio and outputPerSecondPerRpm, outputPerSecondPerRpm will be used", id);
                    } else {
                        // Convert ratio to outputPerSecondPerRpm
                        LOGGER.warn("Generator type {} has deprecated ratio, please use outputPerSecondPerRpm instead. (Converted to {} outputPerSecondPerRpm)", id, 1/(generatorJsonData.get("ratio").getAsFloat())*20);

                        outputPerSecondPerRpm = 1/(generatorJsonData.get("ratio").getAsFloat())*20;
                    }
                }

                types.add(new GeneratorTypesPayload.GeneratorTypePayload(id.toString(), block, generatorStress, outputPerSecondPerRpm, generatorStorage));

            } catch (Exception e) {
                LOGGER.error("Error loading generator type: " + id, e);
            }
        }

        loadedTypes = List.copyOf(types);
        GeneratorType.replaceAll(loadedTypes);
        LOGGER.info("Generator types loading done ({} types)", types.size());
    }

    public static void sendGeneratorTypesToClient(ServerPlayer player) {
        GeneratorTypesPayload payload = new GeneratorTypesPayload(loadedTypes);
        ServerPlayNetworking.send(player, payload);
        LOGGER.info("Sent generator update payload ({} entries)", payload.list().size());
    }

    public static void loadGeneratorTypesFromPacket(GeneratorTypesPayload payload) {
        LOGGER.info("Received generator update payload ({} entries)", payload.list().size());
        GeneratorType.replaceAll(payload.list());
    }
}
