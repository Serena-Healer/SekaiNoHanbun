package scellena.sekai_hanbun.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import scellena.sekai_hanbun.client.util.GuiUtils;
import scellena.sekai_hanbun.data.player.PlayerCapabilityProvider;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;

/**
 * 会話メッセージボックス
 */
public class Dialogue extends GameGuiComponent {

    final int width = 240;

    public Dialogue() {
        super(240, 40, 0, -40);
        xScaling = 0.5;
        yScaling = 1.0;
    }

    @Override
    public void render(RenderGameOverlayEvent event) {
        FontRenderer renderer = Minecraft.getMinecraft().fontRenderer;
        PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(Minecraft.getMinecraft().player);
        if(data != null && data.conversation != null && !data.conversation.isFinished() && data.conversation.getDisplayFlag()){
            String message = data.conversation.getCurrentLine();
            String name = data.conversation.getEntityName();
            if(data.conversation.getDisplayedEntityTalkingName() != null) name = data.conversation.getDisplayedEntityTalkingName();

            int color1 = -4684277;
            int color2 = 0;
            GuiUtils.drawHorizontalGradientRect(getX(event) - 16, getY(event) - 4, getX(event) + width / 2, getY(event) + height + 4, color2, color1, 0);
            //GuiUtils.drawHorizontalGradientRect(getX(event), getY(event) - 4, getX(event) + width, getY(event) + height + 4, color1, color1, 0);
            GuiUtils.drawHorizontalGradientRect(getX(event) + width / 2, getY(event) - 4, getX(event) + width + 16, getY(event) + height + 4, color1, color2, 0);

            StringBuilder t = new StringBuilder();
            int y = 0;
            for(int i=0; i<message.length(); i++){
                char c = message.charAt(i);
                boolean dy = false;
                if(c == '\\'){
                    dy = true;
                }else if(renderer.getStringWidth(t.toString() + c) > width){
                    dy = true;
                    for(int j=0; j<t.length(); j++){
                        if(t.toString().charAt(t.length() - j - 1) != ' ') continue;
                        t.replace(t.length() - j - 1, t.length(), "");
                        i -= j;
                        break;
                    }
                    i--;
                }
                if(dy || i == message.length() - 1){
                    if(!dy) t.append(c);
                    if((i - t.length()) <= data.conversation.getCharCount()){
                        renderer.drawStringWithShadow(t.substring(0, Math.min(data.conversation.getCharCount() - (i - t.length()) + 2, t.length())), getX(event), getY(event) + (y + 1) * renderer.FONT_HEIGHT, Integer.parseInt("ffffff", 16));
                    }
                    y++;
                    t = new StringBuilder();
                }else{
                    t.append(c);
                }
            }
            renderer.drawStringWithShadow(name, getX(event), getY(event), Integer.parseInt("00ff00", 16));
        }
    }

}
