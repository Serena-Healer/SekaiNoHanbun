package scellena.sekai_hanbun.client.gui;

import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * GUI画面に表示する要素を管理するオブジェクト。
 */
@SideOnly(Side.CLIENT)
public abstract class GameGuiComponent {

    int width;
    int height;
    int defaultX;
    int defaultY;

    int x;
    int y;

    double xScaling = 0.0;
    double yScaling = 0.0;

    public GameGuiComponent(int width, int height, int defaultX, int defaultY) {
        this.width = width;
        this.height = height;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
        this.x = defaultX;
        this.y = defaultY;
    }

    public abstract void render(RenderGameOverlayEvent event);

    public int getX(RenderGameOverlayEvent event) {
        return (int) (x + (event.getResolution().getScaledWidth() - width) * xScaling);
    }

    public GameGuiComponent setX(int x) {
        this.x = x;
        return this;
    }

    public int getY(RenderGameOverlayEvent event) {
        return (int) (y + (event.getResolution().getScaledHeight() - height) * yScaling);
    }

    public GameGuiComponent setY(int y) {
        this.y = y;
        return this;
    }

}
