package kqffee.tagged.cca;

import kqffee.tagged.Tagged;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentFactoryRegistry;
import org.ladysnake.cca.api.v3.entity.EntityComponentInitializer;
import org.ladysnake.cca.api.v3.entity.RespawnCopyStrategy;

public class TaggedComponents implements EntityComponentInitializer {
    public static final ComponentKey<CombatTagsComponent> COMBAT_TAGS = ComponentRegistry.getOrCreate(Identifier.of(Tagged.MOD_ID, "combat_tags"), CombatTagsComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        registry.beginRegistration(PlayerEntity.class, COMBAT_TAGS).respawnStrategy(RespawnCopyStrategy.ALWAYS_COPY).end(CombatTagsComponent::new);
    }
}
