package kqffee.tagged.registry;

import kqffee.tagged.Tagged;
import net.minecraft.item.Item;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.util.Identifier;

public interface TaggedTags {

    TagKey<Item> DISABLED_IN_COMBAT = createItemTag("disabled_in_combat");

    private static TagKey<Item> createItemTag(String id) {
        return TagKey.of(RegistryKeys.ITEM, Identifier.of(Tagged.MOD_ID, id));
    }

    static void registerTaggedTags() {}
}
