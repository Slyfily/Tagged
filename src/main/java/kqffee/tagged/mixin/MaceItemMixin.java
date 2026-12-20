package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MaceItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(MaceItem.class)
public class MaceItemMixin {
    @Shadow
    public static boolean shouldDealAdditionalDamage(LivingEntity attacker) {
        throw new UnsupportedOperationException("Implemented via mixin");
    }

    @Inject(method = "postHit", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/MaceItem;shouldDealAdditionalDamage(Lnet/minecraft/entity/LivingEntity;)Z", shift = At.Shift.AFTER))
    private void maceCd(ItemStack stack, LivingEntity target, LivingEntity attacker, CallbackInfoReturnable<Boolean> cir) {
        if (shouldDealAdditionalDamage(attacker)) {
            if (attacker instanceof PlayerEntity player && !stack.hasEnchantments() && attacker.getWorld().getGameRules().getInt(TaggedGameRules.MACE_CD_TIME) != 0) player.getItemCooldownManager().set(stack.getItem(), attacker.getWorld().getGameRules().getInt(TaggedGameRules.MACE_CD_TIME));
        }
    }
}
