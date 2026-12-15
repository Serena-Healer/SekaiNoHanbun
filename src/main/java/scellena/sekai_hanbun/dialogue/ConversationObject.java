package scellena.sekai_hanbun.dialogue;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.text.translation.I18n;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import scellena.sekai_hanbun.SekaiNoHanbun;
import scellena.sekai_hanbun.dialogue.inline_commands.InlineCommandBase;
import scellena.sekai_hanbun.dialogue.inline_commands.InlineCommandRegistry;
import scellena.sekai_hanbun.network.CPackets.CConversationReadyPacket;
import scellena.sekai_hanbun.network.PacketHandler;
import scellena.sekai_hanbun.network.SPackets.SSyncConversationProgressPacket;
import scellena.sekai_hanbun.util.Utilities;

import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;

/**
 * NPCとの会話を処理するオブジェクト。
 * 一人当たり最大同時に1個のインスタンスを保持する。
 */
public class ConversationObject {

    EntityPlayer owner;

    Entity talkingEntity;
    String entityTalkingName;
    String entityTalkingNameChanged;
    String entityTalkingNameTemporal = null;
    boolean isFinished = false;
    boolean isWaitingSelection = false;
    boolean commandLineResolved = false;
    public int speed;
    public List<String> actions = new ArrayList<>();
    int tick = 1;
    int line = 0;
    public int delayTick = 0;
    SoundEvent event;
    float pitch;

    int charCount = 0;
    boolean clientPendingFlag = false;
    boolean stop = false;
    boolean displayFlag = true;

    List<EntityPlayer> pending = new ArrayList<>();
    public List<EntityPlayer> allPlayers = new ArrayList<>();

    public ConversationObject(EntityPlayer owner, String name, String entityTalkingName, int speed, SoundEvent sound, float pitch){
        this(owner, DialogueParser.loadDialogueFile(name), entityTalkingName, speed, sound, pitch);
    }

    public ConversationObject(EntityPlayer owner, List<String> actions, String entityTalkingName, int speed, SoundEvent sound, float pitch){
        this.entityTalkingName = entityTalkingName;
        this.entityTalkingNameChanged = null;
        this.speed = speed;
        this.event = sound;
        this.pitch = pitch;
        this.owner = owner;
        allPlayers.add(owner);
        this.actions = actions;
        if(actions == null) this.actions = new ArrayList<>();
        isWaitingSelection = false;
    }

    public SoundEvent getEvent() {
        return event;
    }

    public float getPitch() {
        return pitch;
    }

    public ConversationObject(EntityPlayer owner, String name, Entity entityTalkingName, int speed, SoundEvent sound, float pitch){
        this(owner, name, Utilities.getEntityDisplayNameKey(entityTalkingName), speed, sound, pitch);
        this.talkingEntity = entityTalkingName;
    }

    public ConversationObject(EntityPlayer owner, List<String> rawText, Entity entityTalkingName, int speed, SoundEvent sound, float pitch){
        this(owner, rawText, Utilities.getEntityDisplayNameKey(entityTalkingName), speed, sound, pitch);
        this.talkingEntity = entityTalkingName;
    }

    public void onEndConversation(){
        finish();
    }

    public void onTick(){
        if(isFinished())return;

        for (InlineCommandBase cmd : InlineCommandRegistry.REGISTRY) {
            cmd.onTick(this);
        }
        //サーバー処理
        if(!owner.getEntityWorld().isRemote){
            if(!pending() && !isWaitingSelection) {
                //コマンドを処理
                if (actions.size() <= line) {
                    onEndConversation();
                }else {
                    String singleLine = DialogueParser.interpretLine(this, actions.get(line));
                    if(singleLine.startsWith("!") && commandLineResolved){
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Server command exexuted: " + singleLine + " (" + line + ")");
                        String[] input = singleLine.substring(1).split(" ");
                        String command = input[0];
                        String[] args = new String[input.length - 1];
                        for(int i=0; i<input.length-1; i++){
                            args[i] = input[i + 1];
                        }

                        for(InlineCommandBase cmd : InlineCommandRegistry.REGISTRY){
                            if(cmd.getName().equals(command)){
                                cmd.run(this, args);
                            }
                        }
                        line++;
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Line number is now " + line + " (step 1)");
                        commandLineResolved = false;
                    }
                }

                if(stop) return;
                while (!pending()) {
                    if (actions.size() <= line) {
                        onEndConversation();
                        break;
                    } else {
                        String singleLine = DialogueParser.interpretLine(this, actions.get(line));
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Line number is now " + line + " (step 2)");
                        if(singleLine.startsWith("!")){
                            String[] input = singleLine.substring(1).split(" ");
                            String command = input[0];
                            String[] args = new String[input.length - 1];
                            for(int i=0; i<input.length-1; i++){
                                args[i] = input[i + 1];
                            }

                            for(InlineCommandBase cmd : InlineCommandRegistry.REGISTRY){
                                if(cmd.getName().equals(command)){
                                    if(cmd.isSyncRequired()){
                                        pendPlayers();
                                    }
                                }
                            }
                            commandLineResolved = true;
                            break;
                        }else{
                            commandLineResolved = false;
                            line++;
                        }
                    }
                }
            }
        }

        //クライアント処理
        if(owner.getEntityWorld().isRemote){
            tick--;
            charCount+=2;
            while (tick <= 0 && !stop){
                if(actions.size() <= line){
                    onEndConversation();
                    return;
                }
                String singleLine = DialogueParser.interpretLine(this, actions.get(line));
                if (singleLine.startsWith("!") && commandLineResolved) {
                    SekaiNoHanbun.LOGGER.log(Level.INFO, "Client command executed: " + singleLine);
                    String[] input = singleLine.substring(1).split(" ");
                    String command = input[0];
                    String[] args = new String[input.length - 1];
                    for (int i = 0; i < input.length - 1; i++) {
                        args[i] = input[i + 1];
                    }
                    for (InlineCommandBase cmd : InlineCommandRegistry.REGISTRY) {
                        if (cmd.getName().equals(command)) {
                            cmd.run(this, args);
                        }
                    }
                    line++;
                    SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: Line number is now " + line + " (step 1)");
                    commandLineResolved = false;
                }
                if(stop) break;
                if(actions.size() <= line){
                    onEndConversation();
                }else{
                    singleLine = DialogueParser.interpretLine(this, actions.get(line));
                    //コマンド
                    if(singleLine.startsWith("!")) {
                        String[] input = singleLine.substring(1).split(" ");
                        String command = input[0];
                        String[] args = new String[input.length - 1];
                        for(int i=0; i<input.length-1; i++){
                            args[i] = input[i + 1];
                        }

                        for(InlineCommandBase cmd : InlineCommandRegistry.REGISTRY){
                            if(cmd.getName().equals(command)){
                                if(cmd.isSyncRequired()){
                                    SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: command pending from " + singleLine + " (" + line + ")");
                                    pendPlayers();
                                }
                            }
                        }

                        commandLineResolved = true;
                        break;
                    }
                    //ラベル・コメント
                    else if(singleLine.startsWith("@") || singleLine.startsWith("#")){
                        //なにもしない
                        commandLineResolved = false;
                        line++;
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: Line number is now " + line + " (step 2)");
                    }
                    //通常文
                    else{
                        if(singleLine.startsWith("*")){
                            if(singleLine.startsWith("*:")){
                                entityTalkingNameTemporal = "";
                            }else {
                                entityTalkingNameTemporal = singleLine.split(":")[0].substring(1);
                            }
                        }else{
                            entityTalkingNameTemporal = null;
                        }
                        tick = speed;
                        charCount = 0;
                        if(event != null)
                            Minecraft.getMinecraft().player.playSound(event, 1, pitch);
                        commandLineResolved = false;
                        line++;
                        SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: Line number is now " + line + " (step 2)");
                    }
                }
            }
        }
    }

    public void goTo(String label){
        //line++;
        for(int i=0; i<actions.size(); i++){
            if(actions.get(i).equals("@" + label)){
                line = i;
                SekaiNoHanbun.LOGGER.log(Level.INFO, "Line number is now " + line);
            }
        }
        skip();
    }

    public void skip(){
        tick = 0;
        resume();
        clientPendingFlag = false;
        //onTick();
    }

    public void onRightClickEntity(){
        if(!isWaitingSelection) skip();
    }

    public void finish(){
        isFinished = true;
        SekaiNoHanbun.LOGGER.log(Level.INFO, "Finish flag on " + (owner.getEntityWorld().isRemote ? "Client" : "Server"));
    }

    public boolean isFinished(){
        return isFinished;
    }

    public void removeAllPending(){
        SekaiNoHanbun.LOGGER.log(Level.INFO, "Pending list all cleared!");
        pending.clear();
    }
    public void removePending(EntityPlayer player){
        if(!pending()) return;
        pending.remove(player);
        if(!pending()){
            SekaiNoHanbun.LOGGER.log(Level.INFO, "Pending list cleared!");
            for(EntityPlayer p1 : allPlayers){
                PacketHandler.INSTANCE.sendTo(new CConversationReadyPacket(), (EntityPlayerMP) p1);
            }
        }
    }
    public boolean pending(){
        for(EntityPlayer player : pending){
            if(!player.isDead){
                return true;
            }
        }
        return false;
    }
    public void pendPlayers(){
        //サーバー側ならレスポンスを待つ
        if(!owner.getEntityWorld().isRemote){
            pending = new ArrayList<>(allPlayers);
            SekaiNoHanbun.LOGGER.log(Level.INFO, "Server: waiting response from " + pending);
        }
        //クライアント側ならレスポンスを送って待つ
        else{
            PacketHandler.INSTANCE.sendToServer(new SSyncConversationProgressPacket());
            pause();
            clientPendingFlag = true;
            SekaiNoHanbun.LOGGER.log(Level.INFO, "Client: waiting response from server");
        }
    }

    public String getCurrentLine(){
        if(isFinished()) return "";
        if(owner.getEntityWorld().isRemote){
            for(int i=line-1; i>=0; i--){
                String string = DialogueParser.interpretLine(this, actions.get(i));
                if(string.startsWith("*")){
                    return string.substring(string.split(":")[0].length() + 1);
                }
                if(!string.startsWith("!") && !string.startsWith("@") && !string.startsWith("#")){
                    return string;
                }
            }
            return "";
        }
        return DialogueParser.interpretLine(this, actions.get(line));
    }

    @SideOnly(Side.CLIENT)
    public void onSkipButtonPress(){
        if(line == 0)return;
        if(isFinished()) return;
        String singleLine = DialogueParser.interpretLine(this, actions.get(line - 1));
        if(!singleLine.startsWith("!")){
            int length = singleLine.length();
            if(length <= charCount){
                skip();
            }else{
                charCount = length;
            }
        }
    }
    @SideOnly(Side.CLIENT)
    public int getCharCount(){
        if(line == 0)return 0;
        if(isFinished()) return 0;
        String singleLine = getCurrentLine();
        if(singleLine.length() < charCount) return singleLine.length();
        return charCount;
    }

    @SideOnly(Side.CLIENT)
    public String getEntityName(){
        if(talkingEntity != null) return talkingEntity.getDisplayName().getFormattedText();
        return I18n.translateToLocalFormatted(entityTalkingName);
    }

    public void pause(){
        stop = true;
    }
    public void resume(){
        stop = false;
    }

    public EntityPlayer getOwner() {
        return owner;
    }

    public Entity getTalkingEntity() {
        return talkingEntity;
    }

    public String getDisplayedEntityTalkingName() {
        if(entityTalkingNameTemporal != null) return entityTalkingNameTemporal;
        return entityTalkingNameChanged;
    }

    public ConversationObject setEntityTalkingNameChanged(String entityTalkingNameChanged) {
        this.entityTalkingNameChanged = entityTalkingNameChanged;
        return this;
    }

    /**
     * Get current settings of visibility. / 現在の表示・非表示状態を取得する。
     * @return true if it is visible / 表示中ならtrue
     */
    public boolean getDisplayFlag() {
        return displayFlag;
    }

    /**
     * Set visibility of the message box. / 会話ボックスの表示・非表示を切り替える。
     * @param displayFlag true if visible / 表示→true
     */
    public ConversationObject setDisplayFlag(boolean displayFlag) {
        this.displayFlag = displayFlag;
        return this;
    }
}
