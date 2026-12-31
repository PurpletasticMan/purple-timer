// PurpleTimer by PurpletasticMan
package com.purpletasticman.purpletimer;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.stream.Stream;

public class PurpleTimer implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(TimerPayload.TYPE, TimerPayload.CODEC);

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
                Commands.literal("purpletimer")
                        .then(Commands.argument("target", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Stream.concat(Stream.of("all"), ctx.getSource().getServer().getPlayerList().getPlayers().stream()
                                                .map(ServerPlayer::getScoreboardName)), builder))
                                .then(Commands.argument("seconds", IntegerArgumentType.integer(0, 359999))
                                        .executes(PurpleTimer::run)))));
    }

    private static int run(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            source.sendFailure(Component.literal("You need to be an operator to use /purpletimer"));
            return 0;
        }
        String target = ctx.getArgument("target", String.class);
        int seconds = ctx.getArgument("seconds", Integer.class);
        int sent = 0;
        int missing = 0;
        for (ServerPlayer player : source.getServer().getPlayerList().getPlayers()) {
            if (!target.equalsIgnoreCase("all") && !target.equalsIgnoreCase(player.getScoreboardName())) continue;
            if (ServerPlayNetworking.canSend(player, TimerPayload.TYPE)) {
                ServerPlayNetworking.send(player, new TimerPayload(seconds));
                sent++;
            } else {
                missing++;
            }
        }
        if (sent + missing == 0) {
            source.sendFailure(Component.literal("No player found: " + target));
            return 0;
        }
        String message = (seconds == 0 ? "Stopped" : "Started") + " timer for " + sent + " player(s)"
                + (missing > 0 ? " (" + missing + " don't have Purple Timer)" : "");
        source.sendSuccess(() -> Component.literal(message), true);
        return sent;
    }
}
