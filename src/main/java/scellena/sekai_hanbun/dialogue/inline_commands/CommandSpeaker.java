package scellena.sekai_hanbun.dialogue.inline_commands;

import net.minecraftforge.fml.client.FMLClientHandler;
import scellena.sekai_hanbun.client.gui.DialogueSelectScreen;
import scellena.sekai_hanbun.dialogue.ConversationObject;

import java.util.ArrayList;
import java.util.List;

public class CommandSpeaker extends InlineCommandBase{
    public CommandSpeaker() {
        super(false, "speaker");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        if(args[0].equals("default")){
            object.setEntityTalkingNameChanged(null);
        }else if(args[0].equals("none")) {
            object.setEntityTalkingNameChanged("");
        }else {
            object.setEntityTalkingNameChanged(args[0]);
        }
    }

    @Override
    public void onTick(ConversationObject object, String[] args) {

    }
}
