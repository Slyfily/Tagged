package kqffee.tagged.mixin;

import kqffee.tagged.Tagged;
import kqffee.tagged.cca.TaggedComponents;
import kqffee.tagged.registry.TaggedTags;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.Items;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(EnderPearlEntity.class)
public class EnderPearlEntityMixin {
    @Inject(method = "canTeleportEntityTo", at = @At("HEAD"), cancellable = true)
    private static void preventTeleportsInCombat(Entity entity, World world, CallbackInfoReturnable<Boolean> cir) {
        if (entity instanceof PlayerEntity player && TaggedComponents.COMBAT_TAGS.get(player).inCombat()) {
            if (Items.ENDER_PEARL.getRegistryEntry().isIn(TaggedTags.DISABLED_IN_COMBAT)) {
                cir.setReturnValue(false);
                cir.cancel();
            }
        }
    }
}
