package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;


@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(method = "tryUseTotem", at = @At("RETURN"))
    private void handleTotemCooldownTime(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValue()) {
            if ((Object) this instanceof PlayerEntity player) {
                int time = player.getWorld().getGameRules().getInt(TaggedGameRules.TOTEM_COOLDOWN_TIME);
                if (!(source.getSource() instanceof PlayerEntity) || !(source.getAttacker() instanceof PlayerEntity)) {
                    if (source.getSource() instanceof LivingEntity || source.getAttacker() instanceof LivingEntity) time = player.getWorld().getGameRules().getInt(TaggedGameRules.MOB_TOTEM_COOLDOWN_MODIFIER);
                }
                player.getItemCooldownManager().set(Items.TOTEM_OF_UNDYING, time);
            }
        }
    }
}
