package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.WindChargeItem;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WindChargeItem.class)
public class WindChargeItemMixin extends Item {
    public WindChargeItemMixin(Settings settings) {
        super(settings);
    }

    @Inject(method = "use", at = @At("TAIL"))
    private void windChargeCd(World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<TypedActionResult<ItemStack>> cir) {
        user.getItemCooldownManager().set(Items.WIND_CHARGE, world.getGameRules().getInt(TaggedGameRules.WIND_CHARGE_COOLDOWN_TIME));
    }
}
