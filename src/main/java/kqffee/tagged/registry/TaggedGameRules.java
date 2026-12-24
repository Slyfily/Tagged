package kqffee.tagged.registry;

import net.fabricmc.fabric.api.gamerule.v1.GameRuleFactory;
import net.fabricmc.fabric.api.gamerule.v1.GameRuleRegistry;
import net.minecraft.world.GameRules;

import java.util.ArrayList;
import java.util.List;

public interface TaggedGameRules {
     List<GameRules.Key> TAGGED_GAME_RULES = new ArrayList<>();

     GameRules.Key<GameRules.IntRule> COMBAT_TAG_DURATION = GameRuleRegistry.register("combatTagDuration", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(3000));
     GameRules.Key<GameRules.IntRule> MUTUAL_COMBAT_TAG_DURATION = GameRuleRegistry.register("mutualCombatTagDuration", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(200));
     GameRules.Key<GameRules.IntRule> AUTO_UNTRUST_COUNT = GameRuleRegistry.register("autoUntrustCount", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(8));
     GameRules.Key<GameRules.IntRule> AUTO_UNTRUST_COUNT_DECREMENT_TIME = GameRuleRegistry.register("autoUntrustCountDecrementTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(40));
     GameRules.Key<GameRules.BooleanRule> DISABLE_ALLY_LIST_IN_COMBAT = GameRuleRegistry.register("disableAllyListInCombat", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(false));
     GameRules.Key<GameRules.BooleanRule> RIPTIDE_IN_COMBAT = GameRuleRegistry.register("riptideEnabledInCombat", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(false));

     GameRules.Key<GameRules.IntRule> ELYTRA_DISABLE_TIME = GameRuleRegistry.register("elytraDisableTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(1200));
     GameRules.Key<GameRules.IntRule> TOTEM_COOLDOWN_TIME = GameRuleRegistry.register("genericTotemCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(6000));
     GameRules.Key<GameRules.IntRule> MOB_TOTEM_COOLDOWN_MODIFIER = GameRuleRegistry.register("mobTotemCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(600));
     GameRules.Key<GameRules.IntRule> NOTCH_COOLDOWN_TIME = GameRuleRegistry.register("enchantedGoldenAppleCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(1200));
     GameRules.Key<GameRules.IntRule> PEARL_COOLDOWN_TIME = GameRuleRegistry.register("enderPearlCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(80));
     GameRules.Key<GameRules.IntRule> CHORUS_COOLDOWN_TIME = GameRuleRegistry.register("chorusFruitCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(20));
     GameRules.Key<GameRules.IntRule> WIND_CHARGE_COOLDOWN_TIME = GameRuleRegistry.register("windChargeCooldownTime", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(10));
     GameRules.Key<GameRules.IntRule> MACE_CD_TIME = GameRuleRegistry.register("maceCooldownTimeTagged", GameRules.Category.PLAYER, GameRuleFactory.createIntRule(0));
     GameRules.Key<GameRules.BooleanRule> ELYTRA_DISABLING = GameRuleRegistry.register("allowElytraDisabling", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(false));
     GameRules.Key<GameRules.BooleanRule> NOTCH_ENABLED = GameRuleRegistry.register("enchantedGoldenApplesEnabled", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
     GameRules.Key<GameRules.BooleanRule> PEARLS_ENABLED = GameRuleRegistry.register("enderPearlsEnabled", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
     GameRules.Key<GameRules.BooleanRule> DISABLE_COOLDOWN_ATTACKS = GameRuleRegistry.register("preventCoolingDownItemAttacking", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
     GameRules.Key<GameRules.BooleanRule> DISABLE_END_CRYSTALS = GameRuleRegistry.register("disableEndCrystals", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
     GameRules.Key<GameRules.BooleanRule> DISABLE_RESPAWN_ANCHOR_EXPLOSION = GameRuleRegistry.register("disableRespawnAnchorExplosion", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));
     GameRules.Key<GameRules.BooleanRule> ALLOW_RESPAWN_ANCHOR_USE_IN_OTHER_DIMENSIONS = GameRuleRegistry.register("expandRespawnAnchorUse", GameRules.Category.PLAYER, GameRuleFactory.createBooleanRule(true));


     static void registerTaggedGameRules() {
          TAGGED_GAME_RULES.add(COMBAT_TAG_DURATION);
          TAGGED_GAME_RULES.add(AUTO_UNTRUST_COUNT);
          TAGGED_GAME_RULES.add(AUTO_UNTRUST_COUNT_DECREMENT_TIME);
          TAGGED_GAME_RULES.add(RIPTIDE_IN_COMBAT);

          TAGGED_GAME_RULES.add(ELYTRA_DISABLE_TIME);
          TAGGED_GAME_RULES.add(TOTEM_COOLDOWN_TIME);
          TAGGED_GAME_RULES.add(MOB_TOTEM_COOLDOWN_MODIFIER);
          TAGGED_GAME_RULES.add(PEARL_COOLDOWN_TIME);
          TAGGED_GAME_RULES.add(CHORUS_COOLDOWN_TIME);
          TAGGED_GAME_RULES.add(WIND_CHARGE_COOLDOWN_TIME);
          TAGGED_GAME_RULES.add(MACE_CD_TIME);
          TAGGED_GAME_RULES.add(ELYTRA_DISABLING);
          TAGGED_GAME_RULES.add(NOTCH_ENABLED);
          TAGGED_GAME_RULES.add(PEARLS_ENABLED);
          TAGGED_GAME_RULES.add(DISABLE_COOLDOWN_ATTACKS);
          TAGGED_GAME_RULES.add(DISABLE_END_CRYSTALS);
          TAGGED_GAME_RULES.add(DISABLE_RESPAWN_ANCHOR_EXPLOSION);
          TAGGED_GAME_RULES.add(ALLOW_RESPAWN_ANCHOR_USE_IN_OTHER_DIMENSIONS);
     }
}
