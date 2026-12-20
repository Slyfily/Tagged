package kqffee.tagged.mixin;

import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.item.EndCrystalItem;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.item.Items;
import net.minecraft.util.ActionResult;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EndCrystalItem.class)
public class EndCrystalItemMixin {
    @Inject(method = "useOnBlock", at = @At("HEAD"), cancellable = true)
    private void preventCrystalUsage(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        if (context.getWorld().getGameRules().getBoolean(TaggedGameRules.DISABLE_END_CRYSTALS)) {
            if (context.getWorld().getRegistryKey() != World.END || context.getWorld().getBlockState(context.getBlockPos()).getBlock().asItem() == Items.OBSIDIAN) {
                cir.setReturnValue(ActionResult.FAIL);
                cir.cancel();
            }
        }
    }
}
