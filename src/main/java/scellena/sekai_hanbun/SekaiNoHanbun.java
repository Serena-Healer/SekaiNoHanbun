package scellena.sekai_hanbun;

import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.Mod;
import scellena.sekai_hanbun.proxy.CommonProxy;

import java.util.logging.Logger;

@Mod(
        modid = SekaiNoHanbun.MOD_ID,
        name = SekaiNoHanbun.MOD_NAME,
        version = SekaiNoHanbun.VERSION
)
public class SekaiNoHanbun {

    public static final Logger LOGGER = Logger.getLogger("Sekai no Hanbun");
    public static final String MOD_ID = "sekai_no_hanbun";
    public static final String MOD_NAME = "Sekai no Hanbun";
    public static final String VERSION = "0.1";

    /**
     * This is the instance of your mod as created by Forge. It will never be null.
     */
    @Mod.Instance(MOD_ID)
    public static SekaiNoHanbun INSTANCE;


    @SidedProxy(clientSide = "scellena.sekai_hanbun.proxy.ClientProxy",serverSide = "scellena.sekai_hanbun.proxy.ServerProxy")
    public static CommonProxy proxy;

    /**
     * This is the first initialization event. Register tile entities here.
     * The registry events below will have fired prior to entry to this method.
     */

    @Mod.EventHandler
    public void construct(FMLConstructionEvent event){
        proxy.construct(event);
    }

    @Mod.EventHandler
    public void preinit(FMLPreInitializationEvent event) {
        proxy.preinit(event);
    }

    /**
     * This is the second initialization event. Register custom recipes
     */
    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        proxy.init(event);
    }

    /**
     * This is the final initialization event. Register actions from other mods here
     */
    @Mod.EventHandler
    public void postinit(FMLPostInitializationEvent event) {
        proxy.postinit(event);
    }

    @Mod.EventHandler
    public void serverInit(FMLServerStartingEvent event){
        proxy.serverInit(event);
    }

}
