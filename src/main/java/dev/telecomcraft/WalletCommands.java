package dev.telecomcraft;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.command.argument.EntityArgumentType;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

public final class WalletCommands {
    private WalletCommands() {}

    public static void register() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                dispatcher.register(literal("tc")
                        .then(literal("balance").executes(context -> {
                            ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                            WalletManager.sendBalance(player);
                            return 1;
                        }))
                        .then(literal("pay")
                                .then(argument("player", EntityArgumentType.player())
                                        .then(argument("amount", IntegerArgumentType.integer(1, 1000000))
                                                .executes(context -> {
                                                    ServerPlayerEntity sender = context.getSource().getPlayerOrThrow();
                                                    ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
                                                    int amount = IntegerArgumentType.getInteger(context, "amount");
                                                    if (!WalletManager.transfer(sender.getUuid(), target.getUuid(), amount)) {
                                                        sender.sendMessage(Text.literal("Transfer failed: check your balance and recipient."), false);
                                                        return 0;
                                                    }
                                                    sender.sendMessage(Text.literal("Sent $" + amount + " to " + target.getName().getString()), false);
                                                    target.sendMessage(Text.literal("Received $" + amount + " from " + sender.getName().getString()), false);
                                                    return 1;
                                                }))))
                        .then(literal("internet")
                                .then(literal("status").executes(context -> {
                                    InternetManager.sendStatus(context.getSource().getPlayerOrThrow());
                                    return 1;
                                }))
                                .then(literal("on").executes(context -> {
                                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                    boolean changed = InternetManager.setEnabled(player.getUuid(), true);
                                    player.sendMessage(Text.literal(changed ? "Mobile internet enabled." : "No valid subscription to enable."), false);
                                    return changed ? 1 : 0;
                                }))
                                .then(literal("off").executes(context -> {
                                    ServerPlayerEntity player = context.getSource().getPlayerOrThrow();
                                    boolean changed = InternetManager.setEnabled(player.getUuid(), false);
                                    player.sendMessage(Text.literal(changed ? "Mobile internet disabled." : "No valid subscription to disable."), false);
                                    return changed ? 1 : 0;
                                }))
                                .then(literal("grant")
                                        .requires(source -> source.hasPermissionLevel(2))
                                        .then(argument("player", EntityArgumentType.player())
                                                .then(argument("days", IntegerArgumentType.integer(1, 3650))
                                                        .executes(context -> {
                                                            ServerPlayerEntity target = EntityArgumentType.getPlayer(context, "player");
                                                            int days = IntegerArgumentType.getInteger(context, "days");
                                                            boolean granted = InternetManager.grant(target.getUuid(), days);
                                                            if (granted) {
                                                                target.sendMessage(Text.literal("Your mobile internet subscription was activated for " + days + " day(s)."), false);
                                                                context.getSource().sendFeedback(() -> Text.literal("Granted " + days + " day(s) to " + target.getName().getString()), true);
                                                                return 1;
                                                            }
                                                            return 0;
                                                        })))))
        );
    }
}
