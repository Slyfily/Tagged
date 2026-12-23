package kqffee.tagged.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;
import me.shedaniel.cloth.clothconfig.shadowed.blue.endless.jankson.Comment;

@Config(name = "tagged_config")
public class TaggedConfig implements ConfigData {
    @ConfigEntry.Gui.CollapsibleObject
    public CombatTags combat_tags = new CombatTags();
    @ConfigEntry.Gui.CollapsibleObject
    public AllyChecks ally_check_display = new AllyChecks();

    public static class CombatTags {
        public boolean showCombatTag = true;
        public int combatTagXOffset = 0;
        public int combatTagYOffset = 0;
        @Comment("The icon must be changed via resource pack (tagged/textures/gui/sprite/hud/tag.png)")
        @ConfigEntry.ColorPicker
        public int tagDurationTextColor = 16733525;
        public boolean notifications = false;
        public boolean mutualTagNotification = false;
    }

    public static class AllyChecks {
        @Comment("Mode 1 hides text, mode 2 shows text, mode 3 only shows when disabled")
        @ConfigEntry.BoundedDiscrete(max = 3, min = 1)
        public int showAllyCheckMode = 1;
        public int allyCheckTextXOffset = 0;
        public int allyCheckTextYOffset = 0;
        @ConfigEntry.ColorPicker
        public int allyCheckEnabledTextColor = 11184810;
        @ConfigEntry.ColorPicker
        public int allyCheckDisabledTextColor = 11184810;
    }
}