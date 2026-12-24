package kqffee.tagged.cca;

import kqffee.tagged.Tagged;
import kqffee.tagged.payload.NotificationPayload;
import kqffee.tagged.registry.TaggedGameRules;
import kqffee.tagged.registry.TaggedTags;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtOps;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.text.TextCodecs;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.ArrayList;
import java.util.UUID;

public class CombatTagsComponent implements AutoSyncedComponent, ServerTickingComponent {
    private final PlayerEntity player;
    private boolean allyChecks = true;
    private ArrayList<Pair<UUID, Integer>> combatTags = new ArrayList<>();
    private ArrayList<Triple<UUID, Integer, Integer>> trustedList = new ArrayList<>();

    public CombatTagsComponent(PlayerEntity player) {
        this.player = player;
    }

    public boolean allyChecksEnabled() {
        return this.allyChecks;
    }

    public void toggleAllyChecks() {
        this.allyChecks = !this.allyChecks;
        TaggedComponents.COMBAT_TAGS.sync(this.player);
    }

    public boolean testAlly(PlayerEntity potentialAlly) {
        if (!this.allyChecks) return false;

        boolean isAlly = false;

        for (Triple<UUID, Integer, Integer> trustedGroup : this.trustedList) {
            if (trustedGroup.getLeft().equals(potentialAlly.getUuid())) {
                this.trustedList.set(this.trustedList.indexOf(trustedGroup), Triple.of(trustedGroup.getLeft(), trustedGroup.getMiddle() + 1, this.player.getWorld().getGameRules().getInt(TaggedGameRules.AUTO_UNTRUST_COUNT_DECREMENT_TIME)));
                isAlly = true;
                break;
            }
        }
        TaggedComponents.COMBAT_TAGS.sync(this.player);

        return isAlly;
    }

    public boolean trustPlayer(PlayerEntity ally) {
        if (this.player.getUuid().equals(ally.getUuid())) return false;

        for (int i = 0; i < trustedList.size(); i++) {
            if (trustedList.get(i).getLeft().equals(ally.getUuid())) {
                trustedList.set(i, Triple.of(ally.getUuid(), 0, 0));
                TaggedComponents.COMBAT_TAGS.sync(this.player);
                return false;
            }
        }
        trustedList.add(Triple.of(ally.getUuid(), 0, 0));
        TaggedComponents.COMBAT_TAGS.sync(this.player);

        return true;
    }

    public boolean unTrustPlayer(PlayerEntity ally) {
        for (int i = 0; i < trustedList.size(); i++) {
            if (trustedList.get(i).getLeft().equals(ally.getUuid())) {
                trustedList.remove(i);
                TaggedComponents.COMBAT_TAGS.sync(this.player);
                return true;
            }
        }
        TaggedComponents.COMBAT_TAGS.sync(this.player);

        return false;
    }

    public void tryAddCombatTag(PlayerEntity aggressor) {
        if (!TaggedComponents.COMBAT_TAGS.get(aggressor).isAlly(this.player) && !this.player.getUuid().equals(aggressor.getUuid())) {
            addCombatTag(aggressor);
            TaggedComponents.COMBAT_TAGS.get(aggressor).addShortCombatTag(this.player);
        }
    }

    public void addCombatTag(PlayerEntity aggressor) {

        for (int i = 0; i < combatTags.size(); i++) {
            if (combatTags.get(i).getLeft().equals(aggressor.getUuid())) {
                combatTags.get(i).setRight(this.player.getWorld().getGameRules().getInt(TaggedGameRules.COMBAT_TAG_DURATION));
                TaggedComponents.COMBAT_TAGS.sync(this.player);
                return;
            }
        }
        combatTags.add(new Pair<>(aggressor.getUuid(), this.player.getWorld().getGameRules().getInt(TaggedGameRules.COMBAT_TAG_DURATION)));

        if (this.player instanceof ServerPlayerEntity) {
            NbtCompound payloadNbt = new NbtCompound();
            payloadNbt.putInt("type", 0);
            payloadNbt.putString("key", "gameplay.tagged.enter_combat");
            payloadNbt.putString("name", getPlayerName(aggressor).getString());
            payloadNbt.putInt("color_index", Formatting.RED.getColorIndex());
            ServerPlayNetworking.send((ServerPlayerEntity) this.player, new NotificationPayload(payloadNbt));
        }

        TaggedComponents.COMBAT_TAGS.sync(this.player);
    }

    public void addShortCombatTag(PlayerEntity aggressor) {
        if (this.player.getWorld().getGameRules().getInt(TaggedGameRules.MUTUAL_COMBAT_TAG_DURATION) <= 0) return;

        for (int i = 0; i < combatTags.size(); i++) {
            if (combatTags.get(i).getLeft().equals(aggressor.getUuid())) {
                return;
            }
        }
        combatTags.add(new Pair<>(aggressor.getUuid(), this.player.getWorld().getGameRules().getInt(TaggedGameRules.MUTUAL_COMBAT_TAG_DURATION)));
        if (this.player instanceof ServerPlayerEntity) {
            NbtCompound payloadNbt = new NbtCompound();
            payloadNbt.putInt("type", 1);
            payloadNbt.putString("key", "gameplay.tagged.mutual_enter_combat");
            payloadNbt.putString("name", getPlayerName(aggressor).getString());
            payloadNbt.putInt("color_index", Formatting.RED.getColorIndex());
            ServerPlayNetworking.send((ServerPlayerEntity) this.player, new NotificationPayload(payloadNbt));
        }

        TaggedComponents.COMBAT_TAGS.sync(this.player);
    }

    public boolean removeCombatTag(PlayerEntity aggressor) {
        for (Pair<UUID, Integer> combatTag : this.combatTags) {
            if (combatTag.getLeft().equals(aggressor.getUuid())) {
                this.combatTags.remove(combatTag);
                if (this.player instanceof ServerPlayerEntity) {
                    NbtCompound payloadNbt = new NbtCompound();
                    payloadNbt.putInt("type", 0);
                    payloadNbt.putString("key", "gameplay.tagged.exit_combat");
                    payloadNbt.putString("name", getPlayerName(aggressor).getString());
                    payloadNbt.putInt("color_index", Formatting.GRAY.getColorIndex());
                    ServerPlayNetworking.send((ServerPlayerEntity) this.player, new NotificationPayload(payloadNbt));
                }

                if (this.combatTags.isEmpty()) {
                    for (Item item : Registries.ITEM.stream().toList()) {
                        if (item.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                            this.player.getItemCooldownManager().remove(item);
                        }
                    }
                }

                TaggedComponents.COMBAT_TAGS.sync(this.player);
                return true;
            }
        }
        TaggedComponents.COMBAT_TAGS.sync(this.player);
        return false;
    }

    public boolean removeCombatTag(UUID aggressor) {
        for (Pair<UUID, Integer> combatTag : this.combatTags) {
            if (combatTag.getLeft().equals(aggressor)) {
                this.combatTags.remove(combatTag);
                if (this.player instanceof ServerPlayerEntity) {
                    NbtCompound payloadNbt = new NbtCompound();
                    payloadNbt.putInt("type", 0);
                    payloadNbt.putString("key", "gameplay.tagged.exit_combat");
                    payloadNbt.putString("name", getPlayerName(aggressor).getString());
                    payloadNbt.putInt("color_index", Formatting.GRAY.getColorIndex());
                    ServerPlayNetworking.send((ServerPlayerEntity) this.player, new NotificationPayload(payloadNbt));
                }

                if (this.combatTags.isEmpty()) {
                    for (Item item : Registries.ITEM.stream().toList()) {
                        if (item.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                            this.player.getItemCooldownManager().remove(item);
                        }
                    }
                }

                TaggedComponents.COMBAT_TAGS.sync(this.player);
                return true;
            }
        }
        TaggedComponents.COMBAT_TAGS.sync(this.player);
        return false;
    }

    public boolean inCombat() {
        return !this.combatTags.isEmpty();
    }

    public boolean isAlly(PlayerEntity player) {
        if (!this.allyChecks  || !TaggedComponents.COMBAT_TAGS.get(player).allyChecksEnabled()) return false;

        for (Triple<UUID, Integer, Integer> trustedGroup : this.trustedList) {
            if (trustedGroup.getLeft().equals(player.getUuid())) return true;
        }

        return false;
    }

    public int longestTag() {
        int i = 0;

        for (Pair<UUID, Integer> combatTag : this.combatTags) {
            i = Math.max(i, combatTag.getRight());
        }

        return i;
    }

    public ArrayList<Pair<UUID, Integer>> tagList() {
        return this.combatTags;
    }

    public ArrayList<Triple<UUID, Integer, Integer>> allyList() {
        return this.trustedList;
    }

    public void clearTags() {
        this.combatTags = new ArrayList<>();

        for (Item item : Registries.ITEM.stream().toList()) {
            if (item.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                this.player.getItemCooldownManager().remove(item);
            }
        }
    }

    public void clearTrusts() {
        this.trustedList = new ArrayList<>();
    }

    public static Text getPlayerName(PlayerEntity playerEntity) {
        return (playerEntity.shouldRenderName() && !playerEntity.isInvisible() && !playerEntity.hasStatusEffect(StatusEffects.INVISIBILITY)) ? playerEntity.getDisplayName() : Text.translatable("gameplay.tagged.hidden");
    }

    public Text getPlayerName(UUID uuid) {
        if (this.player.getServer() == null || this.player.getServer().getPlayerManager().getPlayer(uuid) == null) {
            if (this.player.getServer() != null && this.player.getServer().getUserCache() != null && this.player.getServer().getUserCache().getByUuid(uuid).isPresent()) {
                return Text.literal(this.player.getServer().getUserCache().getByUuid(uuid).get().getName());
            }

            return Text.translatable("gameplay.tagged.hidden");
        }

        return getPlayerName(this.player.getServer().getPlayerManager().getPlayer(uuid));
    }

    @Override
    public void serverTick() {
        int combatTagCount = this.combatTags.size();
        this.combatTags.removeIf(combatTag -> {
            if (this.player.getServer()== null) return false;

            boolean remove = this.player.getServer().getPlayerManager().getPlayer(combatTag.getLeft()) == null || combatTag.getRight() <= 0;
            if (this.player instanceof ServerPlayerEntity) {
                NbtCompound payloadNbt = new NbtCompound();
                payloadNbt.putInt("type", 0);
                payloadNbt.putString("key", "gameplay.tagged.exit_combat");
                payloadNbt.putString("name", getPlayerName(combatTag.getLeft()).getString());
                payloadNbt.putInt("color_index", Formatting.GRAY.getColorIndex());
                ServerPlayNetworking.send((ServerPlayerEntity) this.player, new NotificationPayload(payloadNbt));
            }
            return remove;
        });
        if (this.combatTags.size() <= 0 && combatTagCount > 0) {
            for (Item item : Registries.ITEM.stream().toList()) {
                if (item.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                    this.player.getItemCooldownManager().set(item, 1000);

                    if (this.longestTag() <= 1) this.player.getItemCooldownManager().remove(item);
                }
            }
        }

        for (Pair<UUID, Integer> combatTag : this.combatTags) {
            combatTag.setRight(combatTag.getRight()-1);
        }

        this.trustedList.replaceAll(trustedGroup -> {
            int untrustCounter = trustedGroup.getMiddle();
            int cd = untrustCounter > 0 ? trustedGroup.getRight() - 1 : trustedGroup.getRight();

            if (cd <= 0) {
                if (untrustCounter>0) untrustCounter--;
                cd = this.player.getWorld().getGameRules().getInt(TaggedGameRules.AUTO_UNTRUST_COUNT_DECREMENT_TIME);
            }

            return Triple.of(trustedGroup.getLeft(), untrustCounter, Math.max(0, cd));
        });

        ArrayList<Integer> trustedToBeRemoved = new ArrayList<>();
        for (Triple<UUID, Integer, Integer> trustedGroup : this.trustedList) {
            if (trustedGroup.getMiddle() >= this.player.getWorld().getGameRules().getInt(TaggedGameRules.AUTO_UNTRUST_COUNT)) {
                if (this.player.getWorld().getPlayerByUuid(trustedGroup.getLeft()) instanceof PlayerEntity autoUntrusted) {
                    if (autoUntrusted.shouldRenderName() && !autoUntrusted.isInvisible() && !autoUntrusted.hasStatusEffect(StatusEffects.INVISIBILITY)   ) this.player.sendMessage(Text.translatable("gameplay.tagged.auto_untrust", getPlayerName(autoUntrusted)).formatted(Formatting.RED));
                }
                trustedToBeRemoved.add(this.trustedList.indexOf(trustedGroup));
            }
        }
        for (int i : trustedToBeRemoved) {
            this.trustedList.remove(i);
        }

        if (this.inCombat()) {
            for (Item item : Registries.ITEM.stream().toList()) {
                if (item.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                    this.player.getItemCooldownManager().set(item, 1000);

                    if (this.longestTag() <= 1) this.player.getItemCooldownManager().remove(item);
                }
            }
        }

        TaggedComponents.COMBAT_TAGS.sync(this.player);
    }

    @Override
    public void readFromNbt(NbtCompound tag, RegistryWrapper.WrapperLookup wrapperLookup) {
        this.allyChecks = tag.getBoolean("allyChecks");

        this.combatTags = new ArrayList<>();
        this.trustedList = new ArrayList<>();
        for (int i = 0; i < tag.getInt("tagCount"); i++) {
            if (tag.contains("aggressor" + i) && tag.contains("tagTime" + i)) {
                this.combatTags.add(new Pair<>(UUID.fromString(tag.getString("aggressor" + i)), tag.getInt("tagTime" + i)));
            }
        }

        for (int i = 0; i < tag.getInt("allyCount"); i++) {
            if (tag.contains("ally" + i) && tag.contains("untrustCounter" + i) && tag.contains("untrustCounterCd" + i)) {
                this.trustedList.add(Triple.of(UUID.fromString(tag.getString("ally" + i)), tag.getInt("untrustCounter" + i), tag.getInt("untrustCounterCd" + i)));
            }
        }
    }

    @Override
    public void writeToNbt(NbtCompound tag, RegistryWrapper.WrapperLookup wrapperLookup) {
        tag.putBoolean("allyChecks", this.allyChecks);

        tag.putInt("tagCount", this.combatTags.size());
        for (int i = 0; i < this.combatTags.size(); i++) {
            tag.putString("aggressor" + i, this.combatTags.get(i).getLeft().toString());
            tag.putInt("tagTime" + i, this.combatTags.get(i).getRight());
        }

        tag.putInt("allyCount", this.trustedList.size());
        for (int i = 0; i < this.trustedList.size(); i++) {
            tag.putString("ally" + i, this.trustedList.get(i).getLeft().toString());
            tag.putInt("untrustCounter" + i, this.trustedList.get(i).getMiddle());
            tag.putInt("untrustCounterCd" + i, this.trustedList.get(i).getRight());
        }
    }
}
