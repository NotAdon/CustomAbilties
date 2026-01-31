package me.dum.utils;

import lombok.Getter;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;

public abstract class FileCreator {
    @Getter private final String configName;
    @Getter protected YamlConfiguration config = new YamlConfiguration();
    private final JavaPlugin plugin;
    @Getter private File configF;

    public FileCreator(String path, String configName, JavaPlugin plugin) {
        this.configName = configName;
        this.plugin = plugin;

        try {
            createFiles(path);
        } catch(IOException ex) {
            ex.printStackTrace();
        }
    }

    public void saveFile() {
        try {
            config.save(configF);
        } catch(IOException e){
            e.printStackTrace();
        }
    }

    private void createFiles(String path) throws IOException {
        configF = new File(plugin.getDataFolder().getAbsolutePath() + path, configName + ".yml");

        if (!configF.exists()) {
            configF.getParentFile().mkdirs();
            String replaced = path.replaceFirst("/", "");
            plugin.saveResource(replaced + "/" + configName + ".yml", false);
        }

        try {
            config.load(configF);
        } catch(IOException | InvalidConfigurationException ex) {
            ex.printStackTrace();
        }
    }
}
