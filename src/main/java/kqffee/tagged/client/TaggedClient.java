package kqffee.tagged.client;

import kqffee.tagged.Tagged;
import kqffee.tagged.config.TaggedConfig;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;

public class TaggedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AutoConfig.register(TaggedConfig.class, JanksonConfigSerializer::new);
        Tagged.taggedConfig = AutoConfig.getConfigHolder(TaggedConfig.class).getConfig();
    }
}
