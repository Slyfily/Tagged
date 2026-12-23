package kqffee.tagged.mixin;

import kqffee.tagged.cca.TaggedComponents;
import kqffee.tagged.registry.TaggedGameRules;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.TridentItem;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TridentItem.class)
public class TridentItemMixin {
    @Inject(method = "onStoppedUsing", at = @At(value = "HEAD"), cancellable = true)
    private void tridentCooldown(ItemStack stack, World world, LivingEntity user, int remainingUseTicks, CallbackInfo ci) {
        if (user instanceof PlayerEntity player && TaggedComponents.COMBAT_TAGS.get(player).inCombat() && !world.getGameRules().getBoolean(TaggedGameRules.RIPTIDE_IN_COMBAT)) {
            if (world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RIPTIDE).isPresent()) {
                RegistryEntry<Enchantment> enchantment = world.getRegistryManager().get(RegistryKeys.ENCHANTMENT).getEntry(Enchantments.RIPTIDE).get();
                if (EnchantmentHelper.getLevel(enchantment, stack) != 0) {
                    if (player instanceof ServerPlayerEntity serverPlayer) serverPlayer.sendMessage(Text.translatable("gameplay.tagged.fail_item.combat", stack.getName()).formatted(Formatting.RED));
                    player.playSound(SoundEvents.ENTITY_ITEM_BREAK, 0.8F, 1.0F);
                    ci.cancel();
                }
            }
        }
    }
}
