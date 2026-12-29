package net.createcobblestone.fabric.data;

import net.createcobblestone.fabric.index.Config;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class ResourceReloadListener implements ResourceManagerReloadListener {

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {
        Config.reload();
        GeneratorTypeLoader.loadGeneratorTypes(resourceManager);
    }
}
