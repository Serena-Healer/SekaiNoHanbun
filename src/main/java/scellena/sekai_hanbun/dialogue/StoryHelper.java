package scellena.sekai_hanbun.dialogue;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.translation.I18n;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.network.CPackets.CConversationTextPacket;
import scellena.sekai_hanbun.network.PacketHandler;

public class StoryHelper {

    public static void onInteractToEntity(EntityPlayer player, Entity target){
        //会話スターターのNPCに話しかけた場合会話を省略
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
        if(data.conversation != null && data.conversation.talkingEntity == target && !data.conversation.isFinished()){
            data.conversation.onRightClickEntity();
        }else {
            String TOKEN_CONVERSATION = "conversation=";
            String TOKEN_QUEST = "quest=";
            target.getTags().forEach(tag -> {
                if (tag.contains(TOKEN_CONVERSATION)) {
                    String name = tag.substring(TOKEN_CONVERSATION.length());
                    StoryHelper.startConversationEntity(player, name, target, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1);
                }
            });
        }
    }

    /**
     * 会話を開始する。サーバー側で呼ぶこと。
     * 言語ファイルに「story.(会話ID)」が無い場合は保存がされないので
     * 何度でも会話できる。(この場合会話中以外常にtrueが返されることになる)
     * 11/25変更: 常に会話を保存するようにしました(何度でも会話できます)。
     * @param player プレイヤー
     * @param tutorial チュートリアル名
     * @param flag trueの場合会話実行済みは動作させません(falseを返します)
     * @return 会話が正常に開始された場合true
     */
    public static boolean startBasicConversation(EntityPlayer player, String tutorial, String speaker, SoundEvent sound, float pitch, boolean flag){
        //クライアントで呼ばれないようにする
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
        if(player.getEntityWorld().isRemote){
            return false;
        }
        if(data == null){
            return false;
        }else if(data.conversation != null && data.conversation.talkingEntity == null && !data.conversation.isFinished()) {
            data.conversation.skip();
            return false;
        }else {
            data.conversation = new ConversationObject(player, tutorial, speaker, 200000, sound, pitch);
            PacketHandler.INSTANCE.sendTo(new CConversationTextPacket(tutorial, -1, false), (EntityPlayerMP) player);
            return true;
        }
    }

    public static boolean startBasicConversation(EntityPlayer player, String tutorial, String speaker, SoundEvent sound, float pitch) {
        return startBasicConversation(player, tutorial, speaker, sound, pitch, false);
    }

    public static boolean startConversationEntity(EntityPlayer player, String tutorial, Entity speaker, SoundEvent sound, float pitch, boolean flag){
        if(speaker == null) return startBasicConversation(player, tutorial, null, sound, pitch, flag);
        //クライアントで呼ばれないようにする
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
        //if(player.getEntityWorld().isRemote){
        //    return !data.tutorialFinished.contains(tutorial);
        //}
        if(data == null){
            return false;
        }else if(data.conversation != null && data.conversation.talkingEntity == speaker && !data.conversation.isFinished()) {
            data.conversation.skip();
            return false;
        }else {
            data.conversation = new ConversationObject(player, tutorial, speaker, 200000, sound, pitch);
            PacketHandler.INSTANCE.sendTo(new CConversationTextPacket(tutorial, speaker.getEntityId(), false), (EntityPlayerMP) player);
            return true;
        }
    }

    public static boolean startConversationEntity(EntityPlayer player, String tutorial, Entity speaker, SoundEvent sound, float pitch) {
        return startConversationEntity(player, tutorial, speaker, sound, pitch, false);
    }

    public static void proceedTutorial(EntityPlayer player){
        if(player == null)return;
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
        if(data == null)return;
        ConversationObject tutorial = data.conversation;
        if(tutorial == null)return;
        tutorial.onTick();
    }

}
