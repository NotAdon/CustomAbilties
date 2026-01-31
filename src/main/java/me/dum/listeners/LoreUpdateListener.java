package me.dum.listeners;

import me.dum.managers.AbilityManager;
import me.dum.utils.Utils;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;

public class LoreUpdateListener implements Listener {

    private final JavaPlugin plugin;
    private final AbilityManager abilityManager;
    private final NamespacedKey key;

    public LoreUpdateListener(JavaPlugin plugin, AbilityManager abilityManager) {
        this.plugin = plugin;
        this.abilityManager = abilityManager;
        this.key = new NamespacedKey(plugin, "fireball_ability");
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent e) {
        for (ItemStack item : e.getPlayer().getInventory().getContents()) update(item);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> update(e.getCurrentItem()), 1L);
    }

    @EventHandler
    public void onHeld(PlayerItemHeldEvent e) {
        update(e.getPlayer().getInventory().getItem(e.getNewSlot()));
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent e) {
        update(e.getMainHandItem());
        update(e.getOffHandItem());
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent e) {
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> update(e.getItemDrop().getItemStack()), 1L);
    }

    @EventHandler
    public void onPickup(EntityPickupItemEvent e) {
        if (!(e.getEntity() instanceof Player p)) return;
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            for (ItemStack item : p.getInventory().getContents()) update(item);
        }, 1L);
    }

    private void update(ItemStack item) {
        if (item == null || item.getType().isAir()) return;

        ItemMeta meta = item.getItemMeta();
        if (meta == null) return;

        boolean hasKey = meta.getPersistentDataContainer().has(key, PersistentDataType.BYTE);

        if (!hasKey) {
            String trigger = abilityManager.getConfig().getString("abilities.fireball.lore", "Fireball");
            if (trigger == null || trigger.isBlank()) return;

            List<String> lore = meta.getLore();
            if (lore == null || lore.isEmpty()) return;

            boolean match = false;
            for (String line : lore) {
                if (line == null) continue;
                String stripped = ChatColor.stripColor(line);
                if (stripped != null && stripped.equalsIgnoreCase(trigger)) {
                    match = true;
                    break;
                }
            }
            if (!match) return;

            meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
            item.setItemMeta(meta);

            meta = item.getItemMeta();
            if (meta == null) return;
        }

        List<String> fancy = abilityManager.getConfig().getStringList("abilities.fireball.fancyLore");
        int cooldown = abilityManager.getConfig().getInt("abilities.fireball.cooldown");

        if (fancy == null || fancy.isEmpty()) return;

        List<String> newLore = new ArrayList<>();
        for (String line : fancy) {
            newLore.add(Utils.c(line.replace("%cooldown%", String.valueOf(cooldown))));
        }

        meta.setLore(newLore);
        item.setItemMeta(meta);
    }
}
