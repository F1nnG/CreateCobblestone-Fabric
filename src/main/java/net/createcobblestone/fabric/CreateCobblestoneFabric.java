package net.createcobblestone.fabric;

import net.createcobblestone.fabric.data.GeneratorTypeLoader;
import net.createcobblestone.fabric.data.ResourceReloadListener;
import net.createcobblestone.fabric.index.BlockEntities;
import net.createcobblestone.fabric.index.Blocks;
import net.createcobblestone.fabric.index.Config;
import net.createcobblestone.fabric.index.CreativeTabs;
import net.createcobblestone.fabric.index.Network;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.PackType;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class CreateCobblestoneFabric implements ModInitializer {
    public static final String MOD_ID = "createcobblestone";
    public static final String NAME = "Create Cobblestone Fabric";
    public static final Logger LOGGER = LoggerFactory.getLogger(NAME);

    @Override
    public void onInitialize() {
        LOGGER.info("{} initializing on platform: {}", NAME, "Fabric");

        Config.register();
        Blocks.register();
        BlockEntities.register();
        Blocks.registerItems(); // the item's default data refers to the block entity type
        CreativeTabs.register();
        Network.register();

        ResourceLoader.get(PackType.SERVER_DATA)
                .registerReloadListener(asResource("generator_types"), new ResourceReloadListener());
        // Runs when a player joins and, for every player, after /reload
        ServerLifecycleEvents.SYNC_DATA_PACK_CONTENTS.register(
                (player, joined) -> GeneratorTypeLoader.sendGeneratorTypesToClient(player));
    }

    public static Identifier asResource(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }
}
