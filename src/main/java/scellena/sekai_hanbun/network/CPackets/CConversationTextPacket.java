package scellena.sekai_hanbun.network.CPackets;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.Minecraft;
import net.minecraft.init.SoundEvents;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.dialogue.ConversationObject;
import scellena.sekai_hanbun.dialogue.DialogueParser;

import java.nio.charset.Charset;

public class CConversationTextPacket implements IMessage {

    private String text;
    private boolean isRawText;
    private int entityId;

    public CConversationTextPacket() {
    }

    public CConversationTextPacket(String text, int id, boolean isRawText) {
        this.text = text;
        this.entityId = id;
        this.isRawText = isRawText;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        entityId = buffer.readInt();
        isRawText = buffer.readBoolean();
        text = (String) buffer.readCharSequence(buffer.readableBytes(), Charset.defaultCharset());
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeInt(entityId);
        buffer.writeBoolean(isRawText);
        buffer.writeCharSequence(text, Charset.defaultCharset());
    }

    public static class PacketSyncHandler implements IMessageHandler<CConversationTextPacket, IMessage> {
        @Override
        public IMessage onMessage(CConversationTextPacket message, MessageContext ctx) {
            // System.out.println("Client update");
            Minecraft.getMinecraft().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(Minecraft.getMinecraft().player);
                    if(data != null) {
                        if(message.isRawText) {
                            data.conversation = new ConversationObject(Minecraft.getMinecraft().player, DialogueParser.interpretText(message.text), (message.entityId == -1 ? null : Minecraft.getMinecraft().world.getEntityByID(message.entityId)),
                                    200000, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1);
                        }else{
                            data.conversation = new ConversationObject(Minecraft.getMinecraft().player, message.text, (message.entityId == -1 ? null : Minecraft.getMinecraft().world.getEntityByID(message.entityId)),
                                    200000, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1);
                        }
                    }
                }
            });
            return null;
        }
    }
}
