package com.howlstudio.serverrules;
import com.hypixel.hytale.server.core.command.system.CommandManager;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
public final class ServerRulesPlugin extends JavaPlugin {
    private RulesManager mgr;
    public ServerRulesPlugin(JavaPluginInit init){super(init);}
    @Override protected void setup(){
        System.out.println("[ServerRules] Loading...");
        mgr=new RulesManager(getDataDirectory());
        CommandManager.get().register(mgr.getRulesCommand());
        CommandManager.get().register(mgr.getSetRuleCommand());
        System.out.println("[ServerRules] Ready. "+mgr.getCount()+" rules loaded.");
    }
    @Override protected void shutdown(){if(mgr!=null)mgr.save();System.out.println("[ServerRules] Stopped.");}
}
