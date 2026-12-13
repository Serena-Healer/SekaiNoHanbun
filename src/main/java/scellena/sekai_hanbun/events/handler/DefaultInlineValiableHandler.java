package scellena.sekai_hanbun.events.handler;

import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import scellena.sekai_hanbun.events.InlineVariableEvent;

public class DefaultInlineValiableHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public void injectInlineValiables(InlineVariableEvent event){
        String key = event.getKey();
        if(key.equals("name")){
            event.setValue(event.getPlayer().getName());
        }
    }

}
