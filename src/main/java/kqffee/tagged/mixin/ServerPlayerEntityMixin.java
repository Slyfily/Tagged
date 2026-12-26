package kqffee.tagged.mixin;

import kqffee.tagged.cca.TaggedComponents;
import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.server.network.ServerPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerEntity.class)
public abstract class ServerPlayerEntityMixin {
    @Inject(method = "onDeath", at = @At("TAIL"))
    private void clearAllCombatTags(DamageSource damageSource, CallbackInfo ci) {
        if ((Object)this instanceof ServerPlayerEntity player) {
            TaggedComponents.COMBAT_TAGS.get(player).clearTags();

            for (ServerPlayerEntity otherPlayer : player.getServer().getPlayerManager().getPlayerList()) {
                TaggedComponents.COMBAT_TAGS.get(otherPlayer).removeCombatTag(player);
            }
        }
    }

    @Inject(method = "damage", at = @At("HEAD"))
    private void disableElytra(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object)this instanceof ServerPlayerEntity player) {
            if (player.getWorld().getGameRules().getBoolean(TaggedGameRules.ELYTRA_DISABLING) && player.isFallFlying() && source.getAttacker() instanceof PlayerEntity playerEntity && playerEntity != player) {
                player.stopFallFlying();
                player.getItemCooldownManager().set(Items.ELYTRA, player.getWorld().getGameRules().getInt(TaggedGameRules.ELYTRA_DISABLE_TIME));
            }
        }
    }

    @Inject(method = "damage", at = @At("TAIL"))
    private void allyCheck(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof ServerPlayerEntity player) {
            if (cir.getReturnValue()) {
                if (source.getSource() instanceof PlayerEntity playerSource) {
                    TaggedComponents.COMBAT_TAGS.get(player).tryAddCombatTag(playerSource);
                    TaggedComponents.COMBAT_TAGS.get(player).testAlly(playerSource);
                    TaggedComponents.COMBAT_TAGS.get(playerSource).testAlly(player);
                }
                else if (source.getAttacker() instanceof PlayerEntity playerAttacker) {
                    TaggedComponents.COMBAT_TAGS.get(player).tryAddCombatTag(playerAttacker);
                    TaggedComponents.COMBAT_TAGS.get(player).testAlly(playerAttacker);
                    TaggedComponents.COMBAT_TAGS.get(playerAttacker).testAlly(player);
                }
            }
        }
    }
}
