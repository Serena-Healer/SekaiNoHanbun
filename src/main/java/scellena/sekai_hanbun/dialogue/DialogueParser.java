package scellena.sekai_hanbun.dialogue;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;
import net.minecraftforge.fml.relauncher.Side;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import scala.actors.threadpool.Arrays;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.events.InlineVariableEvent;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class DialogueParser {

    private static final Logger LOGGER = LogManager.getLogger();

    //分割扱いキー（絶対被らない文字列を用意する）
    public static final String SPLIT_KEY = "a0411001-56b9-4d52-902a-9a34963c02ba";

    public static List<String> loadDialogueFile(String key)
    {
        key = key.replace(".", "/");
        if(!key.contains(":")) key = SekaiNoHanbun.MOD_ID + ":" + key;

        try
        {
            InputStream stream = null;
            for(ModContainer container : Loader.instance().getActiveModList()){
                if(key.startsWith(container.getModId() + ":")) {
                    String k2 = key.substring(container.getModId().length() + 1);
                    File source = container.getSource();
                    if (FMLLaunchHandler.isDeobfuscatedEnvironment()) {
                        /*
                        if(source.isFile()){
                            FileSystem fs = FileSystems.newFileSystem(source.toPath(), (ClassLoader)null);
                            File f = fs.getPath().toFile();
                            if (!f.exists())
                                throw new FileNotFoundException(fs.getPath("/assets/" + container.getModId().toLowerCase() + "/dialogue/" + k2 + ".txt").toString());
                            stream = new FileInputStream(f);
                        }else if(source.isDirectory()){
                            URI p = source.toURI().resolve("assets/" + container.getModId().toLowerCase() + "/dialogue/" + k2 + ".txt");
                            File f = new File(p.getPath());
                            if (!f.exists())
                                throw new FileNotFoundException(source.toURI().resolve(p).getPath());
                            stream = new FileInputStream(f);
                        }
                         */
                        stream = container.getMod().getClass().getResourceAsStream("/assets/" + container.getModId().toLowerCase() + "/dialogue/" + k2 + ".txt");
                        break;
                    }
                }
            }

            if(stream == null) return null;

            List<String> ans = new ArrayList<>();
            stream = new ByteArrayInputStream(IOUtils.toByteArray(stream));
            for (String s : IOUtils.readLines(stream, StandardCharsets.UTF_8))
            {
                if (!s.isEmpty() && s.charAt(0) != '#')
                {
                    ans.add(s);
                }
            }
            return ans;
        }
        catch (IOException exception) {
            exception.printStackTrace();
            return null;
        }
    }

    public static String interpretLine(ConversationObject obj, String text){
        StringBuilder builder = new StringBuilder();
        for(int i=0; i<text.length(); i++){
            if(FMLCommonHandler.instance().getSide() == Side.CLIENT && text.substring(i).startsWith("{") && text.substring(i).contains("}")){
                int bracketEndsAt = text.substring(i).indexOf("}");
                String key = text.substring(i + 1, i + bracketEndsAt);
                InlineVariableEvent event = new InlineVariableEvent(obj.getOwner(), key, null);
                MinecraftForge.EVENT_BUS.post(event);
                String value = event.getValue();
                builder.append(value);
                i += bracketEndsAt;
            }else{
                builder.append(text.charAt(i));
            }
        }
        return builder.toString();
    }

    public static List<String> interpretText(String text){
        return Arrays.asList(text.toString().split(SPLIT_KEY + "|\\n"));
    }

}
