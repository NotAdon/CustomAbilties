package me.dum.utils;

import lombok.AllArgsConstructor;
import org.bukkit.ChatColor;

public class Utils {
    public static String c(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }
}
