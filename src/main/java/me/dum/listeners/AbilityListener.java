package me.dum.listeners;

import me.dum.managers.AbilityManager;
import org.bukkit.NamespacedKey;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

public class AbilityListener implements Listener {

    private final AbilityManager abilityManager;
    private final NamespacedKey key;

    public AbilityListener(JavaPlugin plugin, AbilityManager abilityManager) {
        this.abilityManager = abilityManager;
        this.key = new NamespacedKey(plugin, "fireball_ability");
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        Action a = event.getAction();
        if (a != Action.RIGHT_CLICK_AIR && a != Action.RIGHT_CLICK_BLOCK) return;

        ItemStack item = event.getPlayer().getInventory().getItemInMainHand();
        if (item == null || item.getType().isAir()) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        if (!meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE)) return;

        abilityManager.executeFireball(event.getPlayer());
    }
}
