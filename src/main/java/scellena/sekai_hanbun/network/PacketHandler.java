package scellena.sekai_hanbun.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.network.CPackets.*;
import scellena.sekai_hanbun.network.SPackets.SConversationChoicePacket;
import scellena.sekai_hanbun.network.SPackets.SSyncConversationProgressPacket;

public class PacketHandler {

    public static SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(SekaiNoHanbun.MOD_ID);
    static int id = 0;

    public static void initPackets() {
        //クライアント側
        INSTANCE.registerMessage(PlayerDataSyncPacket.PacketSyncHandler.class, PlayerDataSyncPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(EntityDataSyncPacket.PacketSyncHandler.class, EntityDataSyncPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(WorldDataSyncPacket.PacketSyncHandler.class, WorldDataSyncPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CConversationTextPacket.PacketSyncHandler.class, CConversationTextPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(CConversationReadyPacket.PacketSyncHandler.class, CConversationReadyPacket.class, id++, Side.CLIENT);

        //サーバー側
        INSTANCE.registerMessage(SSyncConversationProgressPacket.PacketSyncHandler.class, SSyncConversationProgressPacket.class, id++, Side.SERVER);
        INSTANCE.registerMessage(SConversationChoicePacket.PacketSyncHandler.class, SConversationChoicePacket.class, id++, Side.SERVER);
    }

}