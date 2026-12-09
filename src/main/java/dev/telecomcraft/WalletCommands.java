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
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var root = literal("tc");
            root.then(literal("balance").executes(c -> { WalletManager.sendBalance(c.getSource().getPlayerOrThrow()); return 1; }));
            root.then(literal("pay").then(argument("player", EntityArgumentType.player())
                    .then(argument("amount", IntegerArgumentType.integer(1, 1000000)).executes(c -> {
                        ServerPlayerEntity sender=c.getSource().getPlayerOrThrow();
                        ServerPlayerEntity target=EntityArgumentType.getPlayer(c,"player");
                        int amount=IntegerArgumentType.getInteger(c,"amount");
                        if(!WalletManager.transfer(sender.getUuid(),target.getUuid(),amount)){
                            sender.sendMessage(Text.literal("Transfer failed: check your balance and recipient."),false); return 0;
                        }
                        sender.sendMessage(Text.literal("Sent $"+amount+" to "+target.getName().getString()),false);
                        target.sendMessage(Text.literal("Received $"+amount+" from "+sender.getName().getString()),false);
                        return 1;
                    }))));
            var internet=literal("internet");
            internet.then(literal("status").executes(c->{InternetManager.sendStatus(c.getSource().getPlayerOrThrow());return 1;}));
            internet.then(literal("on").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrThrow();boolean ok=InternetManager.setEnabled(p.getUuid(),true);p.sendMessage(Text.literal(ok?"Mobile internet enabled.":"No valid subscription."),false);return ok?1:0;}));
            internet.then(literal("off").executes(c->{ServerPlayerEntity p=c.getSource().getPlayerOrThrow();boolean ok=InternetManager.setEnabled(p.getUuid(),false);p.sendMessage(Text.literal(ok?"Mobile internet disabled.":"No valid subscription."),false);return ok?1:0;}));
            var grant=literal("grant").requires(s->s.hasPermissionLevel(2));
            grant.then(argument("player",EntityArgumentType.player()).then(argument("days",IntegerArgumentType.integer(1,3650)).executes(c->{
                ServerPlayerEntity p=EntityArgumentType.getPlayer(c,"player");int days=IntegerArgumentType.getInteger(c,"days");
                if(!InternetManager.grant(p.getUuid(),days))return 0;
                p.sendMessage(Text.literal("Internet subscription activated for "+days+" day(s)."),false);
                c.getSource().sendFeedback(()->Text.literal("Granted "+days+" day(s) to "+p.getName().getString()),true);return 1;
            })));
            internet.then(grant); root.then(internet);

            var tower=literal("tower").requires(s->s.hasPermissionLevel(2));
            tower.then(literal("create").executes(c->{
                int id=TelecomNetworkManager.createTower(c.getSource().getPlayerOrThrow());
                c.getSource().sendFeedback(()->Text.literal("Registered tower #"+id+" at your position."),true);return id;
            }));
            tower.then(literal("connect").then(argument("id",IntegerArgumentType.integer(1)).executes(c->{
                int id=IntegerArgumentType.getInteger(c,"id");boolean ok=TelecomNetworkManager.connectNearest(id);
                c.getSource().sendFeedback(()->Text.literal(ok?"Tower #"+id+" connected to nearest factory.":"No nearby factory or invalid tower."),true);return ok?1:0;
            })));
            tower.then(literal("add").then(argument("id",IntegerArgumentType.integer(1)).then(argument("player",EntityArgumentType.player()).executes(c->{
                int id=IntegerArgumentType.getInteger(c,"id");ServerPlayerEntity p=EntityArgumentType.getPlayer(c,"player");
                boolean ok=TelecomNetworkManager.addSubscriber(id,p.getUuid());
                c.getSource().sendFeedback(()->Text.literal(ok?"Added "+p.getName().getString()+" to tower #"+id+" (max 3).":"Could not add: tower missing or full."),true);return ok?1:0;
            }))));
            tower.then(literal("remove").then(argument("player",EntityArgumentType.player()).executes(c->{
                ServerPlayerEntity p=EntityArgumentType.getPlayer(c,"player");boolean ok=TelecomNetworkManager.removeSubscriber(p.getUuid());
                c.getSource().sendFeedback(()->Text.literal(ok?"Removed "+p.getName().getString()+" from their tower.":"Player has no tower assignment."),true);return ok?1:0;
            })));
            root.then(tower);

            var factory=literal("factory").requires(s->s.hasPermissionLevel(2));
            factory.then(literal("create").executes(c->{
                int id=TelecomNetworkManager.createFactory(c.getSource().getPlayerOrThrow());
                c.getSource().sendFeedback(()->Text.literal("Registered internet factory #"+id+" (online)."),true);return id;
            }));
            factory.then(literal("on").then(argument("id",IntegerArgumentType.integer(1)).executes(c->{
                int id=IntegerArgumentType.getInteger(c,"id");boolean ok=TelecomNetworkManager.setFactoryEnabled(id,true);
                c.getSource().sendFeedback(()->Text.literal(ok?"Factory #"+id+" is online.":"Factory not found."),true);return ok?1:0;
            })));
            factory.then(literal("off").then(argument("id",IntegerArgumentType.integer(1)).executes(c->{
                int id=IntegerArgumentType.getInteger(c,"id");boolean ok=TelecomNetworkManager.setFactoryEnabled(id,false);
                c.getSource().sendFeedback(()->Text.literal(ok?"Factory #"+id+" is offline; linked towers lose service.":"Factory not found."),true);return ok?1:0;
            })));
            root.then(factory);

            var network=literal("network");
            network.then(literal("status").executes(c->{TelecomNetworkManager.sendStatus(c.getSource().getPlayerOrThrow());return 1;}));
            network.then(literal("info").executes(c->{c.getSource().sendFeedback(()->Text.literal(TelecomNetworkManager.summary()),false);return 1;}));
            root.then(network);
            dispatcher.register(root);
        });
    }
}
