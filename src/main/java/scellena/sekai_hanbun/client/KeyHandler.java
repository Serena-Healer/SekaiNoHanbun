package scellena.sekai_hanbun.client;


import net.minecraft.client.settings.KeyBinding;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import org.lwjgl.input.Keyboard;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;

@SideOnly(Side.CLIENT)
public class KeyHandler {

    public static final KeyBinding DIALOGUE_PROCEED = new KeyBinding("key.sekai_no_hanbun.dialogue", Keyboard.KEY_RETURN,"key.categories." + SekaiNoHanbun.MOD_ID);

    @SubscribeEvent
    public void tickEvent(TickEvent.PlayerTickEvent e) {
        onTick(e);
    }

    private void onTick(TickEvent.PlayerTickEvent e) {
        EntityPlayer player = e.player;
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);

        if (e.side == Side.SERVER)
            return;

        if (e.phase == TickEvent.Phase.START) {
            if (FMLClientHandler.instance().getClient().inGameHasFocus) {
                if (DIALOGUE_PROCEED.isPressed()) {
                    if(data.conversation != null){
                        data.conversation.onSkipButtonPress();
                    }
                }
            }
        }
    }
}
