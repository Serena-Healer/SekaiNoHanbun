package scellena.sekai_hanbun.dialogue.inline_commands;

import net.minecraftforge.fml.client.FMLClientHandler;
import scellena.sekai_hanbun.client.gui.DialogueSelectScreen;
import scellena.sekai_hanbun.dialogue.ConversationObject;

import java.util.ArrayList;
import java.util.List;

public class CommandChoice extends InlineCommandBase{
    public CommandChoice() {
        super(true, "choice");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        object.pause();
        if(object.getOwner().world.isRemote) {
            List<String> display = new ArrayList<>();
            List<String> id = new ArrayList<>();
            for (int i = 0; i < args.length / 2; i++) {
                display.add(args[i * 2]);
                id.add(args[i * 2 + 1]);
            }
            FMLClientHandler.instance().showGuiScreen(new DialogueSelectScreen(display, id));
        }
    }

    @Override
    public void onTick(ConversationObject object, String[] args) {

    }
}
