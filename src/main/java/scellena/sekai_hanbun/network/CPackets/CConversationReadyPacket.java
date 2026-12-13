package scellena.sekai_hanbun.network.CPackets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.client.gui.DialogueSelectScreen;

import java.nio.charset.Charset;
import java.util.logging.Level;

public class CConversationReadyPacket implements IMessage {

    private String label = "";

    public CConversationReadyPacket() {
    }

    public CConversationReadyPacket(String label) {
        this.label = label;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        label = buffer.readCharSequence(buffer.readableBytes(), Charset.defaultCharset()).toString();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeCharSequence(label, Charset.defaultCharset());
    }

    public static class PacketSyncHandler implements IMessageHandler<CConversationReadyPacket, IMessage> {
        @Override
        public IMessage onMessage(CConversationReadyPacket message, MessageContext ctx) {
            // System.out.println("Client update");
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(Minecraft.getMinecraft().player);
                    if(data != null && data.conversation != null) {
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: server issued ready!");
                        if(message.label.length() > 0){
                            data.conversation.goTo(message.label);
                        }else {
                            data.conversation.skip();
                        }
                        //選択画面閉じる
                        if(Minecraft.getMinecraft().currentScreen instanceof DialogueSelectScreen){
                            Minecraft.getMinecraft().currentScreen.onGuiClosed();
                        }
                    }
                }
            });
            return null;
        }
    }
}
