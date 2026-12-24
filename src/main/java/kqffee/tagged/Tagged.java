package kqffee.tagged;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import kqffee.tagged.cca.CombatTagsComponent;
import kqffee.tagged.cca.TaggedComponents;
import kqffee.tagged.config.TaggedConfig;
import kqffee.tagged.payload.NotificationPayload;
import kqffee.tagged.registry.TaggedGameRules;
import kqffee.tagged.registry.TaggedTags;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.MutableText;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Pair;
import net.minecraft.world.GameRules;
import org.apache.commons.lang3.tuple.Triple;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Tagged implements ModInitializer {
    public static TaggedConfig taggedConfig;
    public static final String MOD_ID = "tagged";

    @Override
    public void onInitialize() {
        TaggedGameRules.registerTaggedGameRules();
        TaggedTags.registerTaggedTags();

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("toggleallychecks")
                            .requires(source -> source.hasPermissionLevel(0))
                                    .executes(context -> {
                                        if (context.getSource().getPlayer()==null) return 0;

                                        TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).toggleAllyChecks();
                                        context.getSource().sendFeedback(() -> {
                                            if (TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).allyChecksEnabled()) return Text.translatable("gameplay.tagged.enable_ally_checks").formatted(Formatting.GREEN);
                                            else return Text.translatable("gameplay.tagged.disable_ally_checks").formatted(Formatting.RED);
                                        }, false);

                                        return 1;
                                    })
                            );
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("trust")
                            .requires(source -> source.hasPermissionLevel(0))
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(context -> {
                                        if (context.getSource().getPlayer()==null) return 0;

                                        int i = 0;

                                        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "players")) {
                                            if (TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).trustPlayer(player)) {
                                                context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.trust", player.getDisplayName()).formatted(Formatting.GREEN), false);
                                                i++;
                                            }
                                        }

                                        return i;
                                    })
                            ));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("untrust")
                            .requires(source -> source.hasPermissionLevel(0))
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(context -> {
                                        if (context.getSource().getPlayer()==null) return 0;

                                        int i = 0;

                                        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "players")) {
                                            if (TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).unTrustPlayer(player)) {
                                                context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.untrust", player.getDisplayName()).formatted(Formatting.RED), false);
                                                i++;
                                            }
                                        }

                                        return i;
                                    })
                            ));
                });

        CommandRegistrationCallback.EVENT.register( (dispatcher,
                                                     registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("allylist").requires(source -> source.hasPermissionLevel(2))
                    .executes(context -> {
                        int i = 0;

                        if (context.getSource().getServer().getGameRules().getBoolean(TaggedGameRules.DISABLE_ALLY_LIST_IN_COMBAT)) return i;

                        MutableText text = Text.empty();
                        List<Text> names = new ArrayList<>();
                        if (context.getSource().getPlayer() != null) {
                            for (Triple<UUID, Integer, Integer> trustedGroup : TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).allyList()) {
                                if (context.getSource().getServer().getPlayerManager().getPlayer(trustedGroup.getLeft()) != null) {
                                    PlayerEntity potentialAlly = context.getSource().getServer().getPlayerManager().getPlayer(trustedGroup.getLeft());

                                    if (potentialAlly.shouldRenderName() && !potentialAlly.isInvisible() && !potentialAlly.hasStatusEffect(StatusEffects.INVISIBILITY)) {
                                        names.add(context.getSource().getServer().getPlayerManager().getPlayer(trustedGroup.getLeft()).getName());
                                        i++;
                                    }
                                }
                            }
                        }

                        if (!names.isEmpty()) {
                            text.append(Text.translatable("gameplay.tagged.ally_list", names.size()));

                            for (int j = 0; j < names.size(); j++) {
                                text.append(names.get(j));
                                if (j < names.size()-1) text.append(Text.literal(", "));
                            }

                            context.getSource().sendFeedback(() -> text.formatted(Formatting.RED), false);
                        }
                        else {
                            context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.no_allies").formatted(Formatting.GRAY), false);
                        }

                        return i;
                    }));
        });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("clearallies")
                            .requires(source -> source.hasPermissionLevel(2))
                            .executes(context -> {
                                int i = 0;

                                if (context.getSource().getPlayer() != null) {
                                    TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).clearTags();
                                    i++;
                                }

                                return i;
                            })
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(context -> {
                                        int i = 0;

                                        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "players")) {
                                            TaggedComponents.COMBAT_TAGS.get(player).clearTrusts();
                                            i++;
                                        }
                                        return i;
                                    })
                            ));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("apologize")
                            .requires(source -> source.hasPermissionLevel(0))
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(Tagged::apologize)
                            ));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("mb")
                            .requires(source -> source.hasPermissionLevel(0))
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(Tagged::apologize)
                            ));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("mball")
                            .requires(source -> source.hasPermissionLevel(0))
                                .executes(context -> {
                                    if (context.getSource().getPlayer()==null) return 0;

                                    int i = 0;

                                    for (ServerPlayerEntity player : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                                        if (TaggedComponents.COMBAT_TAGS.get(player).removeCombatTag(context.getSource().getPlayer())) {
                                            context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.apologize", CombatTagsComponent.getPlayerName(player)).formatted(Formatting.GRAY), false);
                                            i++;
                                        }
                                    }

                                    return i;
                                }));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("combattaglist")
                            .requires(source -> source.hasPermissionLevel(0))
                            .executes(context -> {
                                int i = 0;

                                MutableText text = Text.empty();
                                List<Text> names = new ArrayList<>();
                                if (context.getSource().getPlayer() != null) {
                                    for (Pair<UUID, Integer> combatTag : TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).tagList()) {
                                        if (context.getSource().getServer().getPlayerManager().getPlayer(combatTag.getLeft()) != null) {
                                            names.add(CombatTagsComponent.getPlayerName(context.getSource().getServer().getPlayerManager().getPlayer(combatTag.getLeft())));

                                            i++;
                                        }
                                    }
                                }

                                if (!names.isEmpty()) {
                                    text.append(Text.translatable("gameplay.tagged.tag_list"));

                                    for (int j = 0; j < names.size(); j++) {
                                        text.append(names.get(j));
                                        if (j < names.size()-1) text.append(Text.literal(", "));
                                    }

                                    context.getSource().sendFeedback(() -> text.formatted(Formatting.RED), false);
                                }
                                else {
                                    context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.no_tags").formatted(Formatting.GRAY), false);
                                }

                                return i;
                            }));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("appliedcombattaglist")
                            .requires(source -> source.hasPermissionLevel(0))
                            .executes(context -> {
                                int i = 0;

                                MutableText text = Text.empty();
                                List<Text> names = new ArrayList<>();
                                if (context.getSource().getPlayer() != null) {
                                    for (ServerPlayerEntity player : context.getSource().getServer().getPlayerManager().getPlayerList()) {
                                        for (Pair<UUID, Integer> combatTag : TaggedComponents.COMBAT_TAGS.get(player).tagList()) {
                                            if (context.getSource().getServer().getPlayerManager().getPlayer(combatTag.getLeft()) != null && combatTag.getLeft().equals(context.getSource().getPlayer().getUuid())) {
                                                names.add(CombatTagsComponent.getPlayerName(player));
                                                i++;
                                                break;
                                            }
                                        }
                                    }
                                }

                                if (!names.isEmpty()) {
                                    text.append(Text.translatable("gameplay.tagged.applied_tag_list", names.size()));

                                    for (int j = 0; j < names.size(); j++) {
                                        text.append(names.get(j));
                                        if (j < names.size()-1) text.append(Text.literal(", "));
                                    }

                                    context.getSource().sendFeedback(() -> text.formatted(Formatting.RED), false);
                                }
                                else {
                                    context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.no_tags_applied").formatted(Formatting.GRAY), false);
                                }

                                return i;
                            }));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("cleartags")
                            .requires(source -> source.hasPermissionLevel(2))
                                .executes(context -> {
                                    int i = 0;

                                    if (context.getSource().getPlayer() != null) {
                                        TaggedComponents.COMBAT_TAGS.get(context.getSource().getPlayer()).clearTags();
                                        i++;
                                    }

                                    return i;
                                })
                            .then(CommandManager.argument("players", EntityArgumentType.players())
                                    .executes(context -> {
                                        int i = 0;

                                        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "players")) {
                                            TaggedComponents.COMBAT_TAGS.get(player).clearTags();
                                            i++;
                                        }
                                        return i;
                                    })
                            ));
                });

        CommandRegistrationCallback.EVENT.register(
                (dispatcher,
                 registryAccess, environment) -> {
                    dispatcher.register(CommandManager.literal("forceapplycombattag")
                            .requires(source -> source.hasPermissionLevel(2))
                            .then(CommandManager.argument("tagged", EntityArgumentType.players())
                                    .then(CommandManager.argument("taggers", EntityArgumentType.players())
                                            .executes(context -> {
                                                if (context.getSource().getPlayer()==null) return 0;

                                                int i = 0;

                                                for (ServerPlayerEntity tagged : EntityArgumentType.getPlayers(context, "tagged")) {
                                                    for (ServerPlayerEntity tagger : EntityArgumentType.getPlayers(context, "taggers")) {
                                                        TaggedComponents.COMBAT_TAGS.get(tagged).addCombatTag(tagger);
                                                    }
                                                    i++;
                                                }

                                                return i;
                                            }))
                            ));
                });

        CommandRegistrationCallback.EVENT.register( (dispatcher,
                                                     registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("isallyto").requires(source -> source.hasPermissionLevel(2))
                    .then(CommandManager.argument("player", EntityArgumentType.player())
                            .then(CommandManager.argument("ally", EntityArgumentType.player())
                                    .executes(context -> {
                                        int i = 0;

                                        if (TaggedComponents.COMBAT_TAGS.get(EntityArgumentType.getPlayer(context, "player")).isAlly(EntityArgumentType.getPlayer(context, "ally"))) i = 1;

                                        return i;
                                    }))));
        });

        CommandRegistrationCallback.EVENT.register( (dispatcher,
                                                     registryAccess, environment) -> {
            dispatcher.register(CommandManager.literal("listtaggedgamerules").requires(source -> source.hasPermissionLevel(2))
                    .executes(context -> {
                        ServerWorld world = context.getSource().getWorld();
                        int i = 0;

                        for (GameRules.Key gameRule : TaggedGameRules.TAGGED_GAME_RULES) {
                            i++;
                            context.getSource().sendFeedback(() -> Text.literal(gameRule.getName() + ": " ).formatted(Formatting.GRAY).append(Text.literal("" + world.getGameRules().get(gameRule)).formatted(Formatting.YELLOW)), true);
                        }

                        return i;
                    }));
        });

        PayloadTypeRegistry.playS2C().register(NotificationPayload.ID, NotificationPayload.CODEC);
    }

    private static int apologize(CommandContext<ServerCommandSource> context) throws CommandSyntaxException {
        if (context.getSource().getPlayer()==null) return 0;

        int i = 0;

        for (ServerPlayerEntity player : EntityArgumentType.getPlayers(context, "players")) {
            if (TaggedComponents.COMBAT_TAGS.get(player).removeCombatTag(context.getSource().getPlayer())) {
                if (player.shouldRenderName() && !player.hasStatusEffect(StatusEffects.INVISIBILITY) && !player.isInvisible()) context.getSource().sendFeedback(() -> Text.translatable("gameplay.tagged.apologize", CombatTagsComponent.getPlayerName(player)).formatted(Formatting.GRAY), false);
                i++;
            }
        }

        return i;
    }
}
