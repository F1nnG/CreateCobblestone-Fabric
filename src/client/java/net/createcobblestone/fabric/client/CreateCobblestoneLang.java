package net.createcobblestone.fabric.client;

import com.zurrtum.create.client.catnip.lang.LangBuilder;
import net.createcobblestone.fabric.CreateCobblestoneFabric;

public class CreateCobblestoneLang {

    public static LangBuilder builder() {
        return new LangBuilder(CreateCobblestoneFabric.MOD_ID);
    }

    public static LangBuilder translate(String langKey, Object... args) {
        return builder().translate(langKey, args);
    }

}
