package com.slyph.cloverbadges.storage;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

public final class YamlFiles {
    private YamlFiles() {
    }

    public static YamlConfiguration load(File file) {
        YamlConfiguration yaml = new YamlConfiguration();
        try {
            yaml.load(file);
            return yaml;
        } catch (IOException | InvalidConfigurationException exception) {
            throw new LoadException(file, exception);
        }
    }

    public static YamlConfiguration loadPlayers(File file) {
        YamlConfiguration yaml = load(file);
        ConfigurationSection players = yaml.getConfigurationSection("players");
        try {
            if (players == null) {
                if (!yaml.getKeys(false).isEmpty()) {
                    throw new IllegalArgumentException("Expected a players section");
                }
                return yaml;
            }
            for (String key : players.getKeys(false)) {
                if (!UUID.fromString(key).toString().equalsIgnoreCase(key) || !players.isConfigurationSection(key)) {
                    throw new IllegalArgumentException("Invalid player entry");
                }
                String path = key + ".grants";
                if (!players.contains(path)) {
                    continue;
                }
                ConfigurationSection grants = players.getConfigurationSection(path);
                if (grants == null) {
                    throw new IllegalArgumentException("Invalid grants section for " + key);
                }
                for (String id : grants.getKeys(false)) {
                    String expiry = id + ".expires-at";
                    if ((!grants.isLong(expiry) && !grants.isInt(expiry)) || grants.getLong(expiry) < 0L) {
                        throw new IllegalArgumentException("Invalid expiry for " + key + "/" + id);
                    }
                }
            }
        } catch (IllegalArgumentException exception) {
            throw new LoadException(file, exception);
        }
        return yaml;
    }

    public static final class LoadException extends IllegalStateException {
        private final String fileName;

        private LoadException(File file, Exception cause) {
            super("Cannot load " + file.getName() + ". Check the file before retrying.", cause);
            fileName = file.getName();
        }

        public String fileName() {
            return fileName;
        }
    }
}
