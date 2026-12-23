package kqffee.tagged.mixin.client;

import kqffee.tagged.Tagged;
import kqffee.tagged.cca.TaggedComponents;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public abstract class InGameHudMixin {
    @Shadow
    @Nullable
    protected abstract PlayerEntity getCameraPlayer();

    @Shadow
    public abstract TextRenderer getTextRenderer();

    @Inject(method = "renderMainHud", at = @At("TAIL"))
    private void renderCombatTag(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (this.getCameraPlayer() == null) {
            return;
        }

        PlayerEntity player = this.getCameraPlayer();

        if (TaggedComponents.COMBAT_TAGS.get(player).inCombat() && Tagged.taggedConfig.combat_tags.showCombatTag) {
            context.drawGuiTexture(Identifier.of(Tagged.MOD_ID, "hud/tag"), (context.getScaledWindowWidth() / 2) - 16 + Tagged.taggedConfig.combat_tags.combatTagXOffset, 16 - Tagged.taggedConfig.combat_tags.combatTagYOffset, 32, 32);

            int mins = (TaggedComponents.COMBAT_TAGS.get(player).longestTag()/(20*60))%60;
            int sec = (TaggedComponents.COMBAT_TAGS.get(player).longestTag()/(20))%60;

            String minString = "" + mins;
            String secString = sec > 9 ? "" + sec : "0"+sec;

            String time = minString+":"+secString;

            if (TaggedComponents.COMBAT_TAGS.get(player).longestTag()/20 <= 9) time = (TaggedComponents.COMBAT_TAGS.get(player).longestTag()/20) + "s";

            context.drawText(this.getTextRenderer(), Text.literal(time).formatted(Formatting.BOLD).withColor(Tagged.taggedConfig.combat_tags.tagDurationTextColor), (context.getScaledWindowWidth() / 2) + 18 + Tagged.taggedConfig.combat_tags.combatTagXOffset, 28 - Tagged.taggedConfig.combat_tags.combatTagYOffset, Tagged.taggedConfig.combat_tags.tagDurationTextColor, true);
        }
        if (Tagged.taggedConfig.ally_check_display.showAllyCheckMode != 1) {
            boolean enabled = TaggedComponents.COMBAT_TAGS.get(player).allyChecksEnabled();

            if (Tagged.taggedConfig.ally_check_display.showAllyCheckMode == 2) {
                context.drawText(this.getTextRenderer(), Text.translatable(enabled ? "gameplay.tagged.ally_checks_enabled" : "gameplay.tagged.ally_checks_disabled").withColor(enabled ? Tagged.taggedConfig.ally_check_display.allyCheckEnabledTextColor : Tagged.taggedConfig.ally_check_display.allyCheckDisabledTextColor), 10 + Tagged.taggedConfig.ally_check_display.allyCheckTextYOffset, 10 - Tagged.taggedConfig.ally_check_display.allyCheckTextYOffset, enabled ? Tagged.taggedConfig.ally_check_display.allyCheckEnabledTextColor : Tagged.taggedConfig.ally_check_display.allyCheckDisabledTextColor, true);
            } else if (Tagged.taggedConfig.ally_check_display.showAllyCheckMode == 3 && !enabled) {
                context.drawText(this.getTextRenderer(), Text.translatable("gameplay.tagged.ally_checks_disabled").withColor(Tagged.taggedConfig.ally_check_display.allyCheckDisabledTextColor), 10 + Tagged.taggedConfig.ally_check_display.allyCheckTextYOffset, 10 - Tagged.taggedConfig.ally_check_display.allyCheckTextYOffset, Tagged.taggedConfig.ally_check_display.allyCheckDisabledTextColor, true);
            }
        }
    }
}
