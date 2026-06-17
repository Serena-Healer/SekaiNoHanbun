package scellena.sekai_hanbun.data.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.WorldServer;
import scellena.sekai_hanbun.dialogue.ConversationObject;
import scellena.sekai_hanbun.dialogue.StoryHelper;
import scellena.sekai_hanbun.network.CPackets.PlayerDataSyncPacket;
import scellena.sekai_hanbun.network.PacketHandler;

public class PlayerDataHandler {

    public EntityPlayer owner;
    boolean reserveUpdate = true;

    public final int inf = 1000000007;

    public boolean initializedFlag = false;

    public static final int dataVersion = 0;

    public ConversationObject conversation = null;
    public String nickname = null;

    public PlayerDataHandler(){

    }

    public void setOwner(EntityPlayer player){
        owner = player;
        update();
    }

    public NBTTagCompound getNBT(){
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("version", dataVersion);
        if(nickname != null) {
            nbt.setString("nickname", nickname);
        }
        return nbt;
    }

    public void readNBT(NBTBase nbtin){
        if(nbtin instanceof NBTTagCompound){
            NBTTagCompound nbt = (NBTTagCompound) nbtin;
            if(nbt.hasKey("version")) {
                int version = nbt.getInteger("version");

                if(nbt.hasKey("nickname"))
                    nickname = nbt.getString("nickname");

                if(version != dataVersion){
                    adjustVersion(version);
                }

                initializedFlag = true;
            }else{
                reset();
            }
        }
    }

    //アップデートする
    public void adjustVersion(int oldVersion){
    }

    public void reset(){
        update();
    }

    public void onTick(){
        if(reserveUpdate){
            if(!owner.isDead && !owner.world.isRemote){
                reserveUpdate = false;
                syncCapability();
            }
        }

        StoryHelper.proceedTutorial(owner);
    }

    public void update(){
        reserveUpdate = true;
    }

    public void syncCapability(){
        if(owner != null && !owner.world.isRemote){
            PlayerDataSyncPacket packet = new PlayerDataSyncPacket(owner);
            ((WorldServer)(owner.world)).getPlayers(EntityPlayerMP.class, entityPlayerMP -> true).forEach(p -> {
                if(p != null){
                    PacketHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) p);
                }
            });
        }
    }

}
