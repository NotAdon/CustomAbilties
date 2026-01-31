package me.dum.managers;

import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Particle;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Fireball;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.util.Vector;

import java.io.File;
import java.util.HashMap;
import java.util.UUID;

public class AbilityManager {

    private final JavaPlugin plugin;
    private FileConfiguration config;
    private File configFile;

    private final HashMap<UUID, Long> fireballCooldowns = new HashMap<>();

    public AbilityManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }

    private void loadConfig() {
        File folder = new File(plugin.getDataFolder(), "abilities");
        if (!folder.exists()) folder.mkdirs();

        configFile = new File(folder, "abilities.yml");

        if (!configFile.exists()) {
            plugin.saveResource("abilities/abilities.yml", false);
        }

        config = YamlConfiguration.loadConfiguration(configFile);
    }

    public void reloadAbilities() {
        config = YamlConfiguration.loadConfiguration(configFile);
    }

    public FileConfiguration getConfig() {
        return config;
    }

    public void executeFireball(Player player) {
        if (!config.getBoolean("abilities.fireball.enabled", true)) {
            player.sendMessage(getMessage("abilityDisabled"));
            return;
        }

        String perm = config.getString("abilities.fireball.permission", "");
        if (perm != null && !perm.isBlank() && !player.hasPermission(perm)) {
            player.sendMessage(getMessage("noPermission"));
            return;
        }

        ItemStack heldItem = player.getInventory().getItemInMainHand();
        if (heldItem == null || heldItem.getType().isAir()) {
            player.sendMessage(getMessage("wrongWeapon"));
            return;
        }

        if (isOnCooldown(player)) {
            long timeLeft = getCooldownTimeLeft(player);
            player.sendMessage(getMessage("cooldown").replace("%time%", String.valueOf(timeLeft)));
            return;
        }

        double velocity = config.getDouble("abilities.fireball.velocity", 1.5);
        int cooldown = config.getInt("abilities.fireball.cooldown", 5);

        String launchSound = config.getString("abilities.fireball.sound.onLaunch", "");
        if (launchSound != null && !launchSound.isBlank()) {
            playSound(player, launchSound);
        }

        if (config.getBoolean("abilities.fireball.particles.enabled", true)) {
            String type = config.getString("abilities.fireball.particles.type", "FLAME");
            int count = config.getInt("abilities.fireball.particles.count", 10);
            try {
                player.getWorld().spawnParticle(Particle.valueOf(type), player.getLocation(), count);
            } catch (Exception ignored) {}
        }

        Vector direction = player.getLocation().getDirection();
        Fireball fireball = player.launchProjectile(Fireball.class);
        fireball.setVelocity(direction.multiply(velocity));

        if (config.getBoolean("abilities.fireball.explosion.enabled", true)) {
            fireball.setYield((float) config.getDouble("abilities.fireball.explosion.power", 2.0));
            fireball.setIsIncendiary(config.getBoolean("abilities.fireball.explosion.setFire", true));
        }

        player.sendMessage(getMessage("fireballLaunch"));
        setCooldown(player, cooldown);
    }

    private void playSound(Player player, String soundName) {
        if (soundName == null || soundName.isBlank()) return;

        try {
            String s = soundName.toLowerCase().replace("_", ".");
            if (!s.contains(":")) s = "minecraft:" + s;

            Key key = Key.key(s);

            player.playSound(
                    Sound.sound(key, Sound.Source.PLAYER, 1f, 1f),
                    player.getLocation().getX(),
                    player.getLocation().getY(),
                    player.getLocation().getZ()
            );
        } catch (Exception ignored) {}
    }

    private String getMessage(String key) {
        return config.getString("messages." + key, "Missing message: " + key).replace("&", "§");
    }

    private boolean isOnCooldown(Player player) {
        Long end = fireballCooldowns.get(player.getUniqueId());
        return end != null && System.currentTimeMillis() < end;
    }

    private long getCooldownTimeLeft(Player player) {
        long end = fireballCooldowns.get(player.getUniqueId());
        return Math.max(0L, (end - System.currentTimeMillis()) / 1000L);
    }

    private void setCooldown(Player player, int seconds) {
        fireballCooldowns.put(player.getUniqueId(), System.currentTimeMillis() + (seconds * 1000L));
    }
}
