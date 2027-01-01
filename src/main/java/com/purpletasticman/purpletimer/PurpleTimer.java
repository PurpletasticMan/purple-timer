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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;

import java.util.stream.Stream;

public class PurpleTimer implements ModInitializer {
    @Override
    public void onInitialize() {
        PayloadTypeRegistry.clientboundPlay().register(TimerPayload.TYPE, TimerPayload.CODEC);

        CommandRegistrationCallback.EVENT.register((dispatcher, registry, environment) -> dispatcher.register(
                Commands.literal("timer")
                        .then(Commands.argument("target", StringArgumentType.word())
                                .suggests((ctx, builder) -> SharedSuggestionProvider.suggest(
                                        Stream.concat(Stream.of("all"), ctx.getSource().getServer().getPlayerList().getPlayers().stream()
                                                .map(ServerPlayer::getScoreboardName)), builder))
                                .then(Commands.argument("minutes", IntegerArgumentType.integer(0, 5999))
                                        .then(Commands.argument("seconds", IntegerArgumentType.integer(0, 59))
                                                .executes(PurpleTimer::run))))));
    }

    /**
     * For other mods (call on the server thread). target is a player name or "all"; 0, 0 stops the timer.
     * Returns how many players got the timer.
     */
    public static int startTimer(MinecraftServer server, String target, int minutes, int seconds) {
        int total = (int) Math.max(0, Math.min(minutes * 60L + seconds, 359999));
        int sent = 0;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!target.equalsIgnoreCase("all") && !target.equalsIgnoreCase(player.getScoreboardName())) continue;
            if (ServerPlayNetworking.canSend(player, TimerPayload.TYPE)) {
                ServerPlayNetworking.send(player, new TimerPayload(total));
                sent++;
            }
        }
        return sent;
    }

    private static int run(CommandContext<CommandSourceStack> ctx) {
        CommandSourceStack source = ctx.getSource();
        if (!source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER)) {
            source.sendFailure(Component.literal("You need to be an operator to use /timer"));
            return 0;
        }
        String target = ctx.getArgument("target", String.class);
        int minutes = ctx.getArgument("minutes", Integer.class);
        int seconds = ctx.getArgument("seconds", Integer.class);
        int sent = startTimer(source.getServer(), target, minutes, seconds);
        if (sent == 0) {
            source.sendFailure(Component.literal("No player with Purple Timer found for: " + target));
            return 0;
        }
        String verb = minutes == 0 && seconds == 0 ? "Stopped" : "Started";
        source.sendSuccess(() -> Component.literal(verb + " timer for " + sent + " player(s)"), true);
        return sent;
    }
}
