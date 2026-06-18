package scellena.sekai_hanbun.dialogue.inline_commands;

import net.minecraftforge.registries.IForgeRegistryEntry;
import scellena.sekai_hanbun.dialogue.ConversationObject;

public abstract class InlineCommandBase extends IForgeRegistryEntry.Impl<InlineCommandBase> {

    boolean syncRequired = true;
    String name;

    public InlineCommandBase(boolean syncRequired, String name) {
        this.syncRequired = syncRequired;
        this.name = name;
        setRegistryName(name);
    }

    public abstract void run(ConversationObject object, String[] args);
    public abstract void onTick(ConversationObject object, String[] args);

    public boolean isSyncRequired() {
        return syncRequired;
    }

    public InlineCommandBase setSyncRequired(boolean syncRequired) {
        this.syncRequired = syncRequired;
        return this;
    }

    public String getName() {
        return name;
    }

    public String getReplaceText(){
        return "";
    }

}
