package me.dum.commands;

import me.dum.managers.AbilityManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class ReloadCommand implements CommandExecutor {

    private final AbilityManager abilityManager;

    public ReloadCommand(AbilityManager abilityManager) {
        this.abilityManager = abilityManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (sender instanceof Player p && !p.hasPermission("abilities.reload")) {
            p.sendMessage("&cYou don't have permission to reload abilities.");
            return true;
        }

        abilityManager.reloadAbilities();
        sender.sendMessage("&aAbilities reloaded.");
        return true;
    }
}
