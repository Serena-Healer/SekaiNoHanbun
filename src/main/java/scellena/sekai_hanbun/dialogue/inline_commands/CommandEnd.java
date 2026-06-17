package scellena.sekai_hanbun.dialogue.inline_commands;

import scellena.sekai_hanbun.dialogue.ConversationObject;

public class CommandEnd extends InlineCommandBase{
    public CommandEnd() {
        super(false, "end");
    }

    @Override
    public void run(ConversationObject object, String[] args) {
        object.onEndConversation();
    }

    @Override
    public void onTick(ConversationObject object, String[] args) {

    }
}
