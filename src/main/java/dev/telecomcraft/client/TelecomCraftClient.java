package dev.telecomcraft.client;
import dev.telecomcraft.TelecomCraft;
import dev.telecomcraft.MessagePayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.event.player.UseItemCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.ActionResult;
public class TelecomCraftClient implements ClientModInitializer {
 @Override public void onInitializeClient(){
  UseItemCallback.EVENT.register((player,world,hand)->{if(!player.getStackInHand(hand).isOf(TelecomCraft.SMARTPHONE))return ActionResult.PASS;if(world.isClient)MinecraftClient.getInstance().setScreen(new PhoneScreen());return ActionResult.SUCCESS;});
  ClientPlayNetworking.registerGlobalReceiver(MessagePayloads.Sync.ID,(p,c)->c.client().execute(()->PhoneMessages.add(p.sender(),p.body(),p.timestamp())));
  ClientPlayNetworking.registerGlobalReceiver(MessagePayloads.Profile.ID,(p,c)->c.client().execute(()->PhoneContacts.setOwnId(p.accountId())));
  ClientPlayNetworking.registerGlobalReceiver(MessagePayloads.Contact.ID,(p,c)->c.client().execute(()->PhoneContacts.addContact(p.accountId())));
  ClientPlayNetworking.registerGlobalReceiver(MessagePayloads.FriendRequest.ID,(p,c)->c.client().execute(()->PhoneContacts.addRequest(p.accountId())));
  ClientPlayNetworking.registerGlobalReceiver(MessagePayloads.FriendResult.ID,(p,c)->c.client().execute(()->PhoneContacts.notice(p.accountId()+" "+p.result())));
  ClientTickEvents.END_CLIENT_TICK.register(PhoneMedia::tick);
 }
}
