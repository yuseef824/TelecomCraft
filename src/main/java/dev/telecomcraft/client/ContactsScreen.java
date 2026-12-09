package dev.telecomcraft.client;

import dev.telecomcraft.MessagePayloads;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ContactsScreen extends Screen {
    private TextFieldWidget idField;
    private String status="Add a friend using their TelecomCraft ID.";
    public ContactsScreen(){super(Text.literal("Contacts"));}
    @Override protected void init(){
        int x=width/2-132,y=height/2-180;
        idField=new TextFieldWidget(textRenderer,x+12,y+232,240,20,Text.literal("Account ID"));
        idField.setMaxLength(11); idField.setPlaceholder(Text.literal("TC-XXXXXXXX"));
        addDrawableChild(idField);
        if(client!=null && client.getNetworkHandler()!=null) ClientPlayNetworking.send(new MessagePayloads.RequestContacts("load"));
    }
    @Override public void render(DrawContext ctx,int mx,int my,float delta){
        ctx.fill(0,0,width,height,0xB9000000);
        int x=width/2-140,y=height/2-190;
        ctx.fill(x-4,y-4,x+284,y+394,0xFF9A9DA2);ctx.fill(x,y,x+280,y+390,0xFF151B20);
        ctx.drawText(textRenderer,Text.literal("‹ CONTACTS"),x+16,y+18,0xFFE0C17D,true);
        ctx.drawText(textRenderer,Text.literal("MY TELECOMCRAFT ID"),x+16,y+52,0xFFB9C4BE,false);
        ctx.drawText(textRenderer,Text.literal(PhoneContacts.ownId().isEmpty()?"Connecting...":PhoneContacts.ownId()),x+16,y+72,0xFFFFFFFF,true);
        ctx.drawText(textRenderer,Text.literal("FRIENDS"),x+16,y+112,0xFFE0C17D,true);
        int yy=y+134;
        for(String id:PhoneContacts.contacts()){if(yy>y+215)break;ctx.drawText(textRenderer,Text.literal(id),x+20,yy,0xFFE6E8E2,false);yy+=18;}
        if(PhoneContacts.contacts().isEmpty())ctx.drawText(textRenderer,Text.literal("No contacts yet."),x+20,y+139,0xFFB8C0BA,false);
        ctx.drawText(textRenderer,Text.literal("ADD FRIEND  (+)"),x+16,y+222,0xFFB9C4BE,false);
        ctx.drawText(textRenderer,Text.literal(status),x+16,y+260,0xFFB9C4BE,false);
        ctx.fill(x+72,y+300,x+208,y+330,0xFFD0AE68);
        ctx.drawCenteredTextWithShadow(textRenderer,Text.literal("+ ADD"),x+140,y+310,0xFF202522);
        ctx.fill(x+100,y+360,x+180,y+363,0xFFB6B9B7);
        super.render(ctx,mx,my,delta);
    }
    @Override public boolean mouseClicked(double mx,double my,int button){
        int x=width/2-140,y=height/2-190;
        if(button==0 && mx>=x+72&&mx<=x+208&&my>=y+300&&my<=y+330){
            String id=idField.getText().trim().toUpperCase();
            if(client==null||client.getNetworkHandler()==null)status="Join a multiplayer server first.";
            else if(!id.matches("TC-[A-Z0-9]{1,8}"))status="Enter a valid TelecomCraft ID.";
            else {ClientPlayNetworking.send(new MessagePayloads.AddFriend(id));status="Request sent...";}
            return true;
        }
        if(button==0&&mx>=x-2&&mx<=x+110&&my>=y+8&&my<=y+42){MinecraftClient.getInstance().setScreen(new PhoneScreen());return true;}
        return super.mouseClicked(mx,my,button);
    }
    @Override public boolean shouldPause(){return false;}
}
