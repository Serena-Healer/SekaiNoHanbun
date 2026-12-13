package scellena.sekai_hanbun.network.SPackets;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.network.CPackets.CConversationReadyPacket;
import scellena.sekai_hanbun.network.PacketHandler;

import java.nio.charset.Charset;

public class SConversationChoicePacket implements IMessage {

    String key;

    public SConversationChoicePacket() {
    }

    public SConversationChoicePacket(String string) {
        this.key = string;
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
        key = buffer.readCharSequence(buffer.readableBytes(), Charset.defaultCharset()).toString();
    }

    @Override
    public void toBytes(ByteBuf buffer) {
        buffer.writeCharSequence(key, Charset.defaultCharset());
    }

    public static class PacketSyncHandler implements IMessageHandler<SConversationChoicePacket, IMessage> {
        @Override
        public IMessage onMessage(SConversationChoicePacket message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    World world = SekaiNoHanbun.proxy.getWorld();
                    if (world == null || ctx.side == Side.CLIENT)
                        return;
                    EntityPlayer player = ctx.getServerHandler().player;
                    PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
                    if(data.conversation != null){
                        data.conversation.removeAllPending();
                        data.conversation.goTo(message.key);
                        for(EntityPlayer p1 : data.conversation.allPlayers){
                            PacketHandler.INSTANCE.sendTo(new CConversationReadyPacket(message.key), (EntityPlayerMP) p1);
                        }
                        //StoryHelper.startConversationEntity((EntityPlayer) sender, data.conversation.getSelectionKey(suffix),data.conversation.getTalkingEntity(), data.conversation.getEvent(), data.conversation.getPitch());
                    }
                }
            });
            return null;
        }
    }

}
