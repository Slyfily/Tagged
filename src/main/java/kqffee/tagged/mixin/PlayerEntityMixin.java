package kqffee.tagged.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import kqffee.tagged.cca.TaggedComponents;
import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(PlayerEntity.class)
public class PlayerEntityMixin {

    @WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;isAttackable()Z"))
    private boolean preventAttacking(Entity entity, Operation<Boolean> original) {
        if ((Object) this instanceof PlayerEntity player) {
            if (player.getWorld().getGameRules().getBoolean(TaggedGameRules.DISABLE_COOLDOWN_ATTACKS)
                    && player.getItemCooldownManager().isCoolingDown(player.getMainHandStack().getItem())) return false;
        }
        return original.call(entity);
    }

    @WrapOperation(method = "checkFallFlying", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ElytraItem;isUsable(Lnet/minecraft/item/ItemStack;)Z"))
    private boolean preventFlyingWhenOnCooldown(ItemStack stack, Operation<Boolean> original) {
        if ((Object) this instanceof PlayerEntity player) {
            if (!player.isCreative() && player.getItemCooldownManager().isCoolingDown(Items.ELYTRA)) {
                return false;
            }
        }
        return original.call(stack);
    }
}
