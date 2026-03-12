package com.howlstudio.serverrules;
import com.hypixel.hytale.component.Ref; import com.hypixel.hytale.component.Store;
import com.hypixel.hytale.server.core.Message;
import com.hypixel.hytale.server.core.command.system.CommandContext;
import com.hypixel.hytale.server.core.command.system.basecommands.AbstractPlayerCommand;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import java.nio.file.*; import java.util.*;
public class RulesManager {
    private final Path dataDir;
    private final List<String> rules=new ArrayList<>();
    private static final List<String> DEFAULTS=List.of(
        "Be respectful to all players and staff.",
        "No griefing, stealing, or trolling.",
        "No hacking, cheating, or exploits.",
        "No spamming or excessive caps.",
        "Follow staff instructions at all times."
    );
    public RulesManager(Path d){this.dataDir=d;try{Files.createDirectories(d);}catch(Exception e){}load();}
    public int getCount(){return rules.size();}
    public void save(){try{Files.writeString(dataDir.resolve("rules.txt"),String.join("\n",rules));}catch(Exception e){}}
    private void load(){try{Path f=dataDir.resolve("rules.txt");if(!Files.exists(f)){rules.addAll(DEFAULTS);save();return;}rules.addAll(Files.readAllLines(f));}catch(Exception e){rules.addAll(DEFAULTS);}}
    public AbstractPlayerCommand getRulesCommand(){
        return new AbstractPlayerCommand("rules","Display server rules. /rules"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                playerRef.sendMessage(Message.raw("§6=== Server Rules ==="));
                for(int i=0;i<rules.size();i++)playerRef.sendMessage(Message.raw("  §e"+(i+1)+".§r "+rules.get(i)));
                playerRef.sendMessage(Message.raw("§7Breaking rules may result in a kick or ban."));
            }
        };
    }
    public AbstractPlayerCommand getSetRuleCommand(){
        return new AbstractPlayerCommand("setrule","[Admin] Manage rules. /setrule add <text> | del <n> | set <n> <text>"){
            @Override protected void execute(CommandContext ctx,Store<EntityStore> store,Ref<EntityStore> ref,PlayerRef playerRef,World world){
                String[]args=ctx.getInputString().trim().split("\\s+",3);String sub=args.length>0?args[0]:"";
                switch(sub.toLowerCase()){
                    case"add"->{if(args.length<2)break;rules.add(args.length==3?args[1]+" "+args[2]:args[1]);save();playerRef.sendMessage(Message.raw("[Rules] Added rule #"+rules.size()));}
                    case"del"->{try{int n=Integer.parseInt(args[1])-1;if(n<0||n>=rules.size())break;String r=rules.remove(n);save();playerRef.sendMessage(Message.raw("[Rules] Deleted: "+r));}catch(Exception e){break;}}
                    case"set"->{try{int n=Integer.parseInt(args[1])-1;String txt=args.length>2?args[2]:"";if(n<0||n>=rules.size()||txt.isEmpty())break;rules.set(n,txt);save();playerRef.sendMessage(Message.raw("[Rules] Updated rule #"+(n+1)));}catch(Exception e){break;}}
                    default->playerRef.sendMessage(Message.raw("Usage: /setrule add <text> | del <n> | set <n> <text>"));
                }
            }
        };
    }
}
