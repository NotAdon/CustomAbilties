package me.dum;

import lombok.Getter;
import me.dum.commands.ReloadCommand;
import me.dum.listeners.AbilityListener;
import me.dum.listeners.LoreUpdateListener;
import me.dum.managers.AbilityManager;
import org.bukkit.plugin.java.JavaPlugin;

@Getter
public class Main extends JavaPlugin {

    private AbilityManager abilityManager;

    @Override
    public void onEnable() {
        abilityManager = new AbilityManager(this);
        getServer().getPluginManager().registerEvents(new AbilityListener(this, abilityManager), this);
        getServer().getPluginManager().registerEvents(new LoreUpdateListener(this, abilityManager), this);
        getCommand("abilitiesreload").setExecutor(new ReloadCommand(abilityManager));
        getLogger().info("Abilities plugin enabled!");
    }


    @Override
    public void onDisable() {
        getLogger().info("Abilities plugin disabled!");
    }

}