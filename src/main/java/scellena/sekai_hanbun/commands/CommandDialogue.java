package scellena.sekai_hanbun.commands;

import net.minecraft.command.CommandBase;
import net.minecraft.command.CommandException;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.dialogue.ConversationObject;
import scellena.sekai_hanbun.dialogue.DialogueParser;
import scellena.sekai_hanbun.network.CPackets.CConversationTextPacket;
import scellena.sekai_hanbun.network.PacketHandler;

import javax.annotation.Nullable;
import java.util.List;

public class CommandDialogue extends CommandBase {
    @Override
    public String getName() {
        return "dialogue";
    }

    @Override
    public String getUsage(ICommandSender sender) {
        return "dialogue P M S";
    }

    public int getRequiredPermissionLevel()
    {
        return 2;
    }

    @Override
    public void execute(MinecraftServer server, ICommandSender sender, String[] args) throws CommandException {
        String t = buildString(args, 2);
        List<String> dialogue;
        List<Entity> target = getEntityList(server, sender, args[0]);
        Entity speaker;
        if(args[1].equals("none")){
            speaker = null;
        }else{
            speaker = getEntity(server, sender, args[1]);
        }
        ConversationObject serverObject;
        boolean isRawText = false;
        if(t.split(":").length == 2 && !(t.startsWith("*"))){
            serverObject = new ConversationObject((EntityPlayer) target.get(0), t, speaker == null ? "" : speaker.getName(), 200000, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1);
        }else {
            t = t.replace("|", DialogueParser.SPLIT_KEY);
            dialogue = DialogueParser.interpretText(t);
            serverObject = new ConversationObject((EntityPlayer) target.get(0), dialogue, speaker == null ? "" : speaker.getName(), 200000, SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1);
            isRawText = true;
        }
        for(Entity entity : target){
            if(entity instanceof EntityPlayer){
                PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(entity);
                data.conversation = serverObject;
                PacketHandler.INSTANCE.sendTo(new CConversationTextPacket(t, (speaker == null ? -1 : speaker.getEntityId()), isRawText), (EntityPlayerMP) entity);
            }
        }
    }

    @Override
    public boolean isUsernameIndex(String[] args, int index) {
        return index == 0 || index == 1;
    }

    @Override
    public List<String> getTabCompletions(MinecraftServer server, ICommandSender sender, String[] args, @Nullable BlockPos targetPos) {
        List<String> ans = super.getTabCompletions(server, sender, args, targetPos);
        if(args.length == 0)ans.add("none");
        return ans;
    }
}
