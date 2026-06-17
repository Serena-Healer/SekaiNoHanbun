package scellena.sekai_hanbun.client.gui;

import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

import java.util.HashMap;
import java.util.Map;

@SideOnly(Side.CLIENT)
public class GameGuiComponentHandler {

    public static final Map<String, GameGuiComponent> components = new HashMap<>();

    public static void init(){
        register("dialogue", new Dialogue());
    }

    public static GameGuiComponent register(String key, GameGuiComponent component){
        components.put(key, component);
        return component;
    }

}
