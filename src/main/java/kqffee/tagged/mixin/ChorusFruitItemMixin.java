package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ChorusFruitItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChorusFruitItem.class)
public class ChorusFruitItemMixin extends Item {
    public ChorusFruitItemMixin(Settings settings) {
        super(settings);
    }

    @Inject(method = "finishUsing", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item;finishUsing(Lnet/minecraft/item/ItemStack;Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"), cancellable = true)
    private void preventTeleportingWhileChained(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        cir.setReturnValue(super.finishUsing(stack, world, user));
        cir.cancel();
    }

    @Inject(method = "finishUsing", at = @At("RETURN"))
    private void chorusCdGameRule(ItemStack stack, World world, LivingEntity user, CallbackInfoReturnable<ItemStack> cir) {
        if (user instanceof PlayerEntity) ((PlayerEntity )user).getItemCooldownManager().set(Items.CHORUS_FRUIT, world.getGameRules().getInt(TaggedGameRules.CHORUS_COOLDOWN_TIME));
    }
}
