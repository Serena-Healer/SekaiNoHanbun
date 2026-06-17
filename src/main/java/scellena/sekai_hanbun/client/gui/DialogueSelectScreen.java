package scellena.sekai_hanbun.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.client.FMLClientHandler;
import scellena.sekai_hanbun.client.util.GuiUtils;
import scellena.sekai_hanbun.network.PacketHandler;
import scellena.sekai_hanbun.network.SPackets.SConversationChoicePacket;

import java.awt.*;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DialogueSelectScreen extends GuiScreen {

    List<String> display;
    List<String> id;
    int cursor = -1;

    public DialogueSelectScreen(List<String> display, List<String> id) {
        this.display = display;
        this.id = id;
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        super.drawScreen(mouseX, mouseY, partialTicks);
        ScaledResolution res = new ScaledResolution(mc);
        int width = res.getScaledWidth();
        int height = res.getScaledHeight();

        int lengthMax = 0;
        for(String str : display) lengthMax = (int)Math.max(lengthMax, fontRenderer.getStringWidth(str));

        cursor = -1;
        for(int i=0; i<id.size(); i++){
            int y = (height - 84) - (fontRenderer.FONT_HEIGHT * (id.size() - i));
            int x = (width / 2 + 120) - lengthMax;

            if(mouseX >= x - 16 && mouseX < x + lengthMax + 16 && mouseY >= y && mouseY < y + fontRenderer.FONT_HEIGHT){
                cursor = i;
            }

            int color1 = (cursor == i ? -13369549 : -4684277);
            int color2 = 0;
            GuiUtils.drawHorizontalGradientRect(x - 16, y, x + lengthMax / 2, y + fontRenderer.FONT_HEIGHT, color2, color1, 0);
            //GuiUtils.drawHorizontalGradientRect(x, y, x + lengthMax, y + fontRenderer.FONT_HEIGHT, color1, color1, 0);
            GuiUtils.drawHorizontalGradientRect(x + lengthMax / 2, y, x + lengthMax + 16, y + fontRenderer.FONT_HEIGHT, color1, color2, 0);
            fontRenderer.drawStringWithShadow(display.get(i), x, y, 16777215);
        }
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if(cursor >= 0){
            PacketHandler.INSTANCE.sendToServer(new SConversationChoicePacket(id.get(cursor)));
            Minecraft.getMinecraft().displayGuiScreen(null);
        }
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }

    @Override
    public void onGuiClosed() {
        super.onGuiClosed();
    }

}
