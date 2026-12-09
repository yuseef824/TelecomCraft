package dev.telecomcraft.client;
import dev.telecomcraft.MessagePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class MessagesScreen extends Screen {
 private TextFieldWidget recipient,message;
 private String status="Use a friend's TelecomCraft ID.";
 public MessagesScreen(){super(Text.literal("Phone Messages"));}
 @Override protected void init(){
  int left=width/2-142,top=height/2-205;
  recipient=new TextFieldWidget(textRenderer,left+16,top+248,252,20,Text.literal("Account ID"));recipient.setMaxLength(11);recipient.setPlaceholder(Text.literal("Friend ID: TC-XXXXXXXX"));
  message=new TextFieldWidget(textRenderer,left+16,top+280,252,20,Text.literal("Message"));message.setMaxLength(240);message.setPlaceholder(Text.literal("Write a message..."));
  addDrawableChild(recipient);addDrawableChild(message);
  if(client!=null&&client.getNetworkHandler()!=null){PhoneMessages.clear();ClientPlayNetworking.send(new MessagePayloads.RequestInbox("load"));}
 }
 @Override public void render(DrawContext ctx,int mx,int my,float delta){
  ctx.fill(0,0,width,height,0xB9000000);int x=width/2-150,y=height/2-215;
  ctx.fill(x-4,y-4,x+304,y+434,0xFF9A9DA2);ctx.fill(x,y,x+300,y+430,0xFF151B20);ctx.fill(x+7,y+7,x+293,y+423,0xFF242C32);
  ctx.drawText(textRenderer,Text.literal("‹  MESSAGES"),x+17,y+22,0xFFE0C17D,true);
  ctx.drawText(textRenderer,Text.literal("FRIEND REQUESTS"),x+16,y+48,0xFFE0C17D,false);
  int ry=y+66;for(String id:PhoneContacts.requests()){if(ry>y+132)break;ctx.drawText(textRenderer,Text.literal(id),x+18,ry,0xFFFFFFFF,false);ctx.fill(x+145,ry-4,x+198,ry+13,0xFF39795E);ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("ACCEPT"),x+171,ry,0xFFFFFFFF);ctx.fill(x+204,ry-4,x+273,ry+13,0xFF8B4848);ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("REJECT"),x+238,ry,0xFFFFFFFF);ry+=23;}
  ctx.drawText(textRenderer,Text.literal("RECENT MESSAGES"),x+16,y+148,0xFFB9C4BE,false);ctx.fill(x+14,y+166,x+286,y+225,0xFF171E22);
  int ly=y+174;for(var e:PhoneMessages.latest(2)){ctx.drawText(textRenderer,Text.literal(e.sender()),x+22,ly,0xFFE0C17D,false);ctx.drawText(textRenderer,Text.literal(e.body().length()>35?e.body().substring(0,35)+"…":e.body()),x+22,ly+11,0xFFE6E8E2,false);ly+=25;}
  ctx.drawText(textRenderer,Text.literal("TO FRIEND ID"),x+16,y+238,0xFFB9C4BE,false);ctx.drawText(textRenderer,Text.literal("MESSAGE"),x+16,y+270,0xFFB9C4BE,false);ctx.drawText(textRenderer,Text.literal(status),x+16,y+309,0xFFB9C4BE,false);
  ctx.fill(x+80,y+346,x+220,y+376,0xFFD0AE68);ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("SEND"),x+150,y+356,0xFF202522);
  super.render(ctx,mx,my,delta);
 }
 @Override public boolean mouseClicked(double mx,double my,int button){
  int x=width/2-150,y=height/2-215;
  if(button==0){int ry=y+66;for(String id:PhoneContacts.requests()){if(ry>y+132)break;if(my>=ry-5&&my<=ry+14&&mx>=x+145&&mx<=x+273){boolean accept=mx<x+200;ClientPlayNetworking.send(new MessagePayloads.FriendAction(id,accept));PhoneContacts.resolveRequest(id);status=accept?"Friend accepted.":"Request rejected.";return true;}ry+=23;}}
  if(button==0&&mx>=x+80&&mx<=x+220&&my>=y+346&&my<=y+376){
   if(client==null||client.getNetworkHandler()==null)status="Join a multiplayer server first.";
   else if(recipient.getText().isBlank()||message.getText().isBlank())status="Enter a friend ID and message.";
   else{ClientPlayNetworking.send(new MessagePayloads.Send(recipient.getText().strip().toUpperCase(),message.getText().strip()));message.setText("");status="Sending...";}return true;
  }
  if(button==0&&mx>=x-3&&mx<=x+92&&my>=y+12&&my<=y+44){MinecraftClient.getInstance().setScreen(new PhoneScreen());return true;}
  return super.mouseClicked(mx,my,button);
 }
 @Override public boolean shouldPause(){return false;}
}
