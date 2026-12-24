package kqffee.tagged.client;

import kqffee.tagged.Tagged;
import kqffee.tagged.config.TaggedConfig;
import kqffee.tagged.payload.NotificationPayload;
import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.JanksonConfigSerializer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.nbt.NbtOps;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Formatting;

public class TaggedClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        AutoConfig.register(TaggedConfig.class, JanksonConfigSerializer::new);
        Tagged.taggedConfig = AutoConfig.getConfigHolder(TaggedConfig.class).getConfig();

        ClientPlayNetworking.registerGlobalReceiver(NotificationPayload.ID, (payload, context) -> {
            MinecraftClient client = context.client();
            if (client == null) return;

            Text name = Text.literal(payload.nbtCompound().getString("name"));

            client.execute(() -> {
                if (payload.nbtCompound().getInt("type")==0) {
                    if (Tagged.taggedConfig.combat_tags.notifications) {
                        context.player().sendMessage(Text.translatable(payload.nbtCompound().getString("key"), name).formatted(Formatting.byColorIndex(payload.nbtCompound().getInt("color_index"))));
                    }
                }
                else if (payload.nbtCompound().getInt("type")==1) {
                    if (Tagged.taggedConfig.combat_tags.mutualTagNotification) {
                        context.player().sendMessage(Text.translatable(payload.nbtCompound().getString("key"), name).formatted(Formatting.byColorIndex(payload.nbtCompound().getInt("color_index"))));
                    }
                }
            });
        });
    }
}
