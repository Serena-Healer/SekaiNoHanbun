package scellena.sekai_hanbun.dialogue.inline_commands;

import scellena.sekai_hanbun.dialogue.ConversationObject;

public class CommandWait extends InlineCommandBase{

    public CommandWait() {
        super(false, "wait");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        object.delayTick = Integer.parseInt(args[0]);
        object.pause();
        object.setDisplayFlag(false);
    }

    @Override
    public void onTick(ConversationObject object) {
        object.delayTick--;
        if(object.delayTick == 0){
            object.setDisplayFlag(true);
            object.resume();
        }
    }

}
