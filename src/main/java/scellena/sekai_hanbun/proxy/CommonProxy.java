package scellena.sekai_hanbun.proxy;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.CapabilityManager;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.*;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.registries.RegistryBuilder;
import scellena.sekai_hanbun.Confiance5th;
import scellena.sekai_hanbun.client.GuiHandler;
import scellena.sekai_hanbun.commands.CommandsHandler;
import scellena.sekai_hanbun.data.entity.EntityCapabilityStorage;
import scellena.sekai_hanbun.data.entity.EntityDataHandler;
import scellena.sekai_hanbun.data.player.CapabilityStorage;
import scellena.sekai_hanbun.data.player.PlayerDataHandler;
import scellena.sekai_hanbun.dialogue.inline_commands.InlineCommandBase;
import scellena.sekai_hanbun.dialogue.inline_commands.InlineCommandRegistry;
import scellena.sekai_hanbun.events.handler.CapabilityEventHandler;
import scellena.sekai_hanbun.network.PacketHandler;
import scellena.sekai_hanbun.util.OreDict;
import scellena.sekai_hanbun.util.SoundsHandler;

import java.util.Objects;

public abstract class CommonProxy {

    public void construct(FMLConstructionEvent event){
        MinecraftForge.EVENT_BUS.register(new CapabilityEventHandler());
    }

    public void preinit(FMLPreInitializationEvent event) {
        long startTime = System.nanoTime();

        PacketHandler.initPackets();
        System.out.println("Packet inited");

        CommandsHandler.init();
        System.out.println("Command inited");
        CapabilityManager.INSTANCE.register(PlayerDataHandler.class, new CapabilityStorage(), PlayerDataHandler.class);
        CapabilityManager.INSTANCE.register(EntityDataHandler.class, new EntityCapabilityStorage(), EntityDataHandler.class);

        System.out.println(Confiance5th.MOD_NAME + " : PreInit took: " + (System.nanoTime() - startTime) + "ms.");
    }

    public void init(FMLInitializationEvent event) {
        long startTime = System.nanoTime();

        System.out.println("Registering GUI");
        NetworkRegistry.INSTANCE.registerGuiHandler(Confiance5th.INSTANCE, new GuiHandler());
        System.out.println("Registered GUI");
        OreDict.init();
        System.out.println("Ore Dictionary inited");

        System.out.println(Confiance5th.MOD_NAME + " : Init took: " + (System.nanoTime() - startTime) + "ms.");
    }

    public void postinit(FMLPostInitializationEvent event) {
    }

    @Mod.EventBusSubscriber
    public static class ObjectRegistryHandler {

        @SubscribeEvent
        @SideOnly(Side.CLIENT)
        public static void addSounds(RegistryEvent.Register<SoundEvent> event){
            SoundsHandler.init();
        }

        @SubscribeEvent
        public static void addRegistries(RegistryEvent.NewRegistry event){
            RegistryBuilder<InlineCommandBase> dungeons = new RegistryBuilder<>();
            dungeons.setType(InlineCommandBase.class);
            dungeons.setName(new ResourceLocation(Confiance5th.MOD_ID, "inline_command"));
            InlineCommandRegistry.REGISTRY = dungeons.create();
            InlineCommandRegistry.init();
        }
    }

    public void serverInit(FMLServerStartingEvent event){
        CommandsHandler.allCommands.forEach(event::registerServerCommand);
    }

    public abstract World getWorld();
}
