package scellena.sekai_hanbun.events;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.eventhandler.Event;

public class InlineVariableEvent extends Event {

    EntityPlayer player;
    String key;
    String value;

    public InlineVariableEvent(EntityPlayer player, String key, String value) {
        this.player = player;
        this.key = key;
        this.value = value;
    }

    public EntityPlayer getPlayer() {
        return player;
    }

    public String getKey() {
        return key;
    }

    public InlineVariableEvent setValue(Object object) {
        this.value = object.toString();
        return this;
    }

    public String getValue() {
        return value;
    }
}
