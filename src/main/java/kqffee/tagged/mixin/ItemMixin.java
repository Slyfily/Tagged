package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public class ItemMixin {
    @Inject(method = "use", at = @At("HEAD"), cancellable = true)
    private void checkIfEnchantedGoldenApplesAreEnabled(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        if (!world.getGameRules().getBoolean(TaggedGameRules.NOTCH_ENABLED) && user.getStackInHand(hand).isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
            cir.setReturnValue(TypedActionResult.fail(user.getStackInHand(hand)));
            cir.cancel();
        }
    }

    @Inject(method = "finishUsing", at = @At("RETURN"))
    private void addEnchantedGoldenAppleCd(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (user instanceof PlayerEntity player) {
            if (stack.isOf(Items.ENCHANTED_GOLDEN_APPLE)) {
                player.getItemCooldownManager().set(Items.ENCHANTED_GOLDEN_APPLE, world.getGameRules().getInt(TaggedGameRules.NOTCH_COOLDOWN_TIME));
            }
        }
    }

}
