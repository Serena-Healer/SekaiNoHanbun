package scellena.sekai_hanbun.dialogue.inline_commands;

import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSenderWrapper;
import net.minecraft.command.ICommandManager;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import scellena.sekai_hanbun.dialogue.ConversationObject;

public class CommandRunMCCommandPlayer extends InlineCommandBase{
    public CommandRunMCCommandPlayer() {
        super(true, "cmdp");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        World world = object.getOwner().world;
        if(!world.isRemote){
            MinecraftServer server = world.getMinecraftServer();
            Entity entity = object.getOwner();
            ICommandSender icommandsender = CommandSenderWrapper.create(entity).withSendCommandFeedback(server.worlds[0].getGameRules().getBoolean("commandBlockOutput"));
            ICommandManager icommandmanager = server.getCommandManager();

            StringBuilder cmd = new StringBuilder();
            for(int i=0; i<args.length; i++) {
                if(cmd.length() > 0)cmd.append(" ");
                cmd.append(args[i]);
            }
            try
            {
                int j = icommandmanager.executeCommand(icommandsender, cmd.toString());

                if (j < 1)
                {
                    throw new CommandException("commands.execute.allInvocationsFailed", new Object[] {cmd.toString()});
                }
            }
            catch (Throwable var23)
            {
                var23.printStackTrace();
                //throw new CommandException("commands.execute.failed", new Object[] {cmd, entity.getName()});
            }
        }
    }

    @Override
    public void onTick(ConversationObject object) {

    }
}
