package scellena.sekai_hanbun.network.SPackets;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;
import net.minecraftforge.fml.relauncher.Side;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;

public class SSyncConversationProgressPacket implements IMessage {

    public SSyncConversationProgressPacket() {
    }

    @Override
    public void fromBytes(ByteBuf buffer) {
    }

    @Override
    public void toBytes(ByteBuf buffer) {
    }

    public static class PacketSyncHandler implements IMessageHandler<SSyncConversationProgressPacket, IMessage> {
        @Override
        public IMessage onMessage(SSyncConversationProgressPacket message, MessageContext ctx) {
            ctx.getServerHandler().player.getServerWorld().addScheduledTask(new Runnable() {
                @Override
                public void run() {
                    World world = SekaiNoHanbun.proxy.getWorld();
                    if (world == null || ctx.side == Side.CLIENT)
                        return;
                    EntityPlayer player = ctx.getServerHandler().player;
                    PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
                    if(data != null && data.conversation != null){
                        data.conversation.removePending(player);
                    }
                }
            });
            return null;
        }
    }

}
