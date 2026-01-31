package me.dum.managers;

import me.dum.utils.Utils;
import org.bukkit.configuration.file.FileConfiguration;

public class MessageManager {

    private final FileConfiguration cfg;

    public MessageManager(FileConfiguration cfg) {
        this.cfg = cfg;
    }

    public String get(String path) {
        return Utils.c(cfg.getString("messages." + path, "&cMissing message: " + path));
    }

    public String get(String path, String placeholder, String value) {
        String msg = cfg.getString("messages." + path, "&cMissing message: " + path);
        return Utils.c(msg.replace(placeholder, value));
    }
}
