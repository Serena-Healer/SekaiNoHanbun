package scellena.sekai_hanbun.dialogue.inline_commands;

import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.registries.ForgeRegistry;
import net.minecraftforge.registries.IForgeRegistry;

public class InlineCommandRegistry {

    public static IForgeRegistry<InlineCommandBase> REGISTRY;

    public static void init(){
        REGISTRY.register(new CommandRunMCCommand());
        REGISTRY.register(new CommandRunMCCommandPlayer());
        REGISTRY.register(new CommandChoice());
        REGISTRY.register(new CommandGoto());
        REGISTRY.register(new CommandEnd());
        REGISTRY.register(new CommandSpeaker());
        REGISTRY.register(new CommandWait());
    }

}
