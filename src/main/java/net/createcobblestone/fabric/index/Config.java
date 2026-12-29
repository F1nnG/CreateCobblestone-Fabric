package net.createcobblestone.fabric.index;

import com.zurrtum.create.catnip.config.Builder;
import net.createcobblestone.fabric.CreateCobblestoneFabric;
import net.createcobblestone.fabric.config.CreateCobblestoneCommon;

/**
 * The config is stored in config/createcobblestone-common.json, using the config system of Create Fly.
 */
public class Config {

    private static volatile CreateCobblestoneCommon common;

    public static CreateCobblestoneCommon common() {
        return common;
    }

    public static void register() {
        common = load();
    }

    /**
     * Reads the file again. Keeps the current values if the file is broken.
     */
    public static void reload() {
        try {
            common = load();
        } catch (RuntimeException e) {
            CreateCobblestoneFabric.LOGGER.error("Could not reload the config, keeping the current values", e);
        }
    }

    private static CreateCobblestoneCommon load() {
        return Builder.create(CreateCobblestoneCommon::new, CreateCobblestoneFabric.MOD_ID, "common", true);
    }
}
