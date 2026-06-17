package scellena.sekai_hanbun.dialogue.inline_commands;

import scellena.sekai_hanbun.dialogue.ConversationObject;

public class CommandGoto extends InlineCommandBase{
    public CommandGoto() {
        super(false, "goto");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        object.goTo(args[0]);
    }

    @Override
    public void onTick(ConversationObject object, String[] args) {

    }
}
