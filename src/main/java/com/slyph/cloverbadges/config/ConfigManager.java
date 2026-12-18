package com.slyph.cloverbadges.config;

import com.slyph.cloverbadges.CloverBadges;
import com.slyph.cloverbadges.storage.YamlFiles;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

public final class ConfigManager {
    private static final Set<String> LEGACY_DEFAULT_PAINTS = Set.of("rose", "amber", "mint", "sky", "violet", "coral");
    private final CloverBadges plugin;
    private final File badgesFile;
    private final File messagesFile;
    private final File guiFile;
    private final File nicknameColorsFile;
    private final File messageColorsFile;
    private volatile YamlConfiguration badges;
    private volatile YamlConfiguration messages;
    private volatile YamlConfiguration gui;
    private volatile YamlConfiguration nicknameColors;
    private volatile YamlConfiguration messageColors;

    public ConfigManager(CloverBadges plugin) {
        this.plugin = plugin;
        this.badgesFile = new File(plugin.getDataFolder(), "badges.yml");
        this.messagesFile = new File(plugin.getDataFolder(), "messages.yml");
        this.guiFile = new File(plugin.getDataFolder(), "gui.yml");
        this.nicknameColorsFile = new File(plugin.getDataFolder(), "nickname-colors.yml");
        this.messageColorsFile = new File(plugin.getDataFolder(), "message-colors.yml");
        ensureFiles();
        reload();
    }

    private void ensureFiles() {
        plugin.saveDefaultConfig();
        if (!badgesFile.exists()) {
            plugin.saveResource("badges.yml", false);
        }
        if (!messagesFile.exists()) {
            plugin.saveResource("messages.yml", false);
        }
        if (!guiFile.exists()) {
            plugin.saveResource("gui.yml", false);
        }
        if (!nicknameColorsFile.exists()) {
            plugin.saveResource("nickname-colors.yml", false);
        }
        if (!messageColorsFile.exists()) {
            plugin.saveResource("message-colors.yml", false);
        }
    }

    public void reload() {
        YamlFiles.load(new File(plugin.getDataFolder(), "config.yml"));
        YamlConfiguration nextBadges = YamlFiles.load(badgesFile);
        YamlConfiguration nextMessages = YamlFiles.load(messagesFile);
        YamlConfiguration nextNicknameColors = YamlFiles.load(nicknameColorsFile);
        YamlConfiguration nextMessageColors = YamlFiles.load(messageColorsFile);
        YamlConfiguration nextGui = YamlFiles.load(guiFile);

        plugin.reloadConfig();
        plugin.getConfig().options().copyDefaults(true);
        plugin.saveConfig();

        migrateBadgeKeys(nextBadges);
        migrateMessageKeys(nextMessages);
        migrateNicknameColorKeys(nextNicknameColors);
        badges = applyDefaults(nextBadges, badgesFile, "badges.yml");
        messages = applyDefaults(nextMessages, messagesFile, "messages.yml");
        nicknameColors = applyDefaults(nextNicknameColors, nicknameColorsFile, "nickname-colors.yml");
        messageColors = applyDefaults(nextMessageColors, messageColorsFile, "message-colors.yml");

        gui = nextGui;
        migrateGuiKeys(gui);
        boolean migratedBadgeGui = migrateBadgeGuiSettings();
        gui = applyDefaults(gui, guiFile, "gui.yml");

        if (migratedBadgeGui) {
            try {
                badges.save(badgesFile);
            } catch (IOException exception) {
                plugin.getLogger().warning("Failed to migrate badge GUI settings from badges.yml: " + exception.getMessage());
            }
        }
    }

    private YamlConfiguration applyDefaults(YamlConfiguration configuration, File file, String resourceName) {
        try (InputStream inputStream = plugin.getResource(resourceName)) {
            if (inputStream == null) {
                return configuration;
            }
            YamlConfiguration defaults = YamlConfiguration.loadConfiguration(new InputStreamReader(inputStream, StandardCharsets.UTF_8));
            configuration.setDefaults(defaults);
            configuration.options().copyDefaults(true);
            configuration.save(file);
        } catch (IOException exception) {
            plugin.getLogger().warning("Failed to update " + resourceName + ": " + exception.getMessage());
        }
        return configuration;
    }

    private void migrateBadgeKeys(YamlConfiguration configuration) {
        ConfigurationSection section = configuration.getConfigurationSection("badges");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            configuration.set("badges." + key + ".description", null);
            configuration.set("badges." + key + ".how-to-get", null);
        }
    }

    private void migrateMessageKeys(YamlConfiguration configuration) {
        migratePath(configuration, "messages.help-take", "messages.help-remove");
        migratePath(configuration, "messages.badge-taken", "messages.badge-remove-success");
    }

    private void migrateNicknameColorKeys(YamlConfiguration configuration) {
        int version = configuration.getInt("config-version", 1);
        if (version < 2) {
            ConfigurationSection colors = configuration.getConfigurationSection("colors");
            if (colors != null && colors.getKeys(false).equals(LEGACY_DEFAULT_PAINTS)) {
                configuration.set("colors", null);
                configuration.set("starter.color-id", "spicy_apple");
            }
            configuration.set("config-version", 2);
            version = 2;
        }
        if (version < 3) {
            configuration.set("config-version", 3);
        }
    }

    private void migrateGuiKeys(YamlConfiguration configuration) {
        int layoutVersion = configuration.getInt("menu.layout-version", 1);
        if (layoutVersion < 2) {
            if (configuration.getInt("clear-all.slot", 40) == 40) {
                configuration.set("clear-all.slot", 49);
            }
            configuration.set("menu.layout-version", 2);
            layoutVersion = 2;
        }
        if (layoutVersion < 3) {
            if (configuration.getInt("clear-all.slot", 49) == 49) {
                configuration.set("clear-all.slot", 50);
            }
            configuration.set("menu.layout-version", 3);
            layoutVersion = 3;
        }
        if (layoutVersion < 4) {
            configuration.set("menu.layout-version", 4);
            layoutVersion = 4;
        }
        if (layoutVersion < 5) {
            if (configuration.getInt("menu.size", 54) == 54) {
                configuration.set("menu.size", 45);
            }
            if (configuration.getInt("info-book.slot", 48) == 48) {
                configuration.set("info-book.slot", 39);
            }
            if (configuration.getInt("clear-all.slot", 50) == 50) {
                configuration.set("clear-all.slot", 41);
            }
            configuration.set("menu.layout-version", 5);
            layoutVersion = 5;
        }
        if (layoutVersion < 6) {
            if (configuration.getInt("menu.size", 45) == 45) {
                configuration.set("menu.size", 54);
            }
            if (configuration.getInt("info-book.slot", 39) == 39) {
                configuration.set("info-book.slot", 48);
            }
            if (configuration.getInt("clear-all.slot", 41) == 41) {
                configuration.set("clear-all.slot", 50);
            }
            if (!configuration.contains("empty-state.size")) {
                configuration.set("empty-state.size", 45);
            }
            configuration.set("menu.layout-version", 6);
            layoutVersion = 6;
        }
        if (layoutVersion < 7) {
            configuration.set("menu.layout-version", 7);
            layoutVersion = 7;
        }
        if (layoutVersion < 8) {
            List<Integer> oldSlots = List.of(20, 22, 24, 29, 31, 33);
            if (configuration.getIntegerList("nickname-colors.color-slots").equals(oldSlots)) {
                configuration.set("nickname-colors.color-slots", List.of(20, 21, 22, 23, 24, 29, 30, 31, 32, 33));
            }
            if (configuration.getString("nickname-color.material", "NAME_TAG").equalsIgnoreCase("NAME_TAG")) {
                configuration.set("nickname-color.material", "PLAYER_HEAD");
            }
            migrateNicknameColorMaterial(configuration, "rose", "PINK_DYE");
            migrateNicknameColorMaterial(configuration, "amber", "ORANGE_DYE");
            migrateNicknameColorMaterial(configuration, "mint", "LIME_DYE");
            migrateNicknameColorMaterial(configuration, "sky", "LIGHT_BLUE_DYE");
            migrateNicknameColorMaterial(configuration, "violet", "PURPLE_DYE");
            migrateNicknameColorMaterial(configuration, "coral", "RED_DYE");
            configuration.set("menu.layout-version", 8);
            layoutVersion = 8;
        }
        if (layoutVersion < 9) {
            if (!configuration.contains("nickname-colors.empty-slot.material")) {
                configuration.set("nickname-colors.empty-slot.material", "LIGHT_GRAY_STAINED_GLASS_PANE");
                configuration.set("nickname-colors.empty-slot.name", "&7");
                configuration.set("nickname-colors.empty-slot.lore", List.of(
                        " &C4C4C4◇ Пусто...",
                        "",
                        " &A3A3A3Здесь появится следующая полученная покраска ",
                        "&7"
                ));
            }
            configuration.set("menu.layout-version", 9);
            layoutVersion = 9;
        }
        if (layoutVersion < 10) {
            for (String legacyId : LEGACY_DEFAULT_PAINTS) {
                if (!nicknameColors.contains("colors." + legacyId)) {
                    configuration.set("nickname-color-items." + legacyId, null);
                }
            }
            if (!configuration.contains("nickname-colors.pagination.previous.slot")) {
                configuration.set("nickname-colors.pagination.previous.slot", 47);
            }
            if (!configuration.contains("nickname-colors.pagination.next.slot")) {
                configuration.set("nickname-colors.pagination.next.slot", 51);
            }
            configuration.set("menu.layout-version", 10);
            layoutVersion = 10;
        }
        if (layoutVersion < 11) {
            configuration.set("menu.layout-version", 11);
            layoutVersion = 11;
        }
        if (layoutVersion < 12) {
            if (configuration.getInt("page-switcher.slot", 4) == 4) {
                configuration.set("page-switcher.slot", 3);
            }
            if (!configuration.contains("message-colors-switcher.slot")) {
                configuration.set("message-colors-switcher.slot", 5);
            }
            configuration.set("menu.layout-version", 12);
            layoutVersion = 12;
        }
        if (layoutVersion < 13) {
            configuration.set("menu.layout-version", 13);
            layoutVersion = 13;
        }
        if (layoutVersion < 14) {
            if (configuration.getString("message-color.material", "PAPER").equalsIgnoreCase("PAPER")) {
                configuration.set("message-color.material", "PLAYER_HEAD");
            }
            if (!configuration.contains("message-color.head.minecraft-heads")) {
                configuration.set("message-color.head.minecraft-heads", "");
            }
            if (!configuration.contains("message-color.head.value")) {
                configuration.set("message-color.head.value", "");
            }
            migrateMessageColorHead(configuration, "cotton_candy", "PINK_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmMxYjRjYjdmNmYxNjEyMjNiZjBiM2U2YjNkOGFhZDRjMTBhYmIyNGJhNTI1NGYwZWY0MDBjOTY3NGY5YTYzIn19fQ==");
            migrateMessageColorHead(configuration, "apricot_cloud", "ORANGE_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmM0ODg2ZWYzNjJiMmM4MjNhNmFhNjUyNDFjNWM3ZGU3MWM5NGQ4ZWM1ODIyYzUxZTk2OTc2NjQxZjUzZWEzNSJ9fX0=");
            migrateMessageColorHead(configuration, "frozen_lilac", "PURPLE_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTMyYWUyY2I4ZDJhZTYxNTE0MWQyYzY1ODkyZjM2NGZjYWRkZjczZmRlYzk5YmUxYWE2ODc0ODYzZWViNWMifX19");
            migrateMessageColorHead(configuration, "mint_cream", "LIME_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMDdjNzhmM2VlNzgzZmVlY2QyNjkyZWJhNTQ4NTFkYTVjNDMyMzA1NWViZDJmNjgzY2QzZTgzMDJmZWE3YyJ9fX0=");
            migrateMessageColorHead(configuration, "sunset_milk", "MAGENTA_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGNmMjgzNTE4MGNiZmVjM2IzMTdkNmE0NzQ5MWE3NGFlNzE0MzViYTE2OWE1NzkyNWI5MDk2ZWEyZjljNjFiNiJ9fX0=");
            migrateMessageColorHead(configuration, "electric_peach", "RED_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWZkZTNiZmNlMmQ4Y2I3MjRkZTg1NTZlNWVjMjFiN2YxNWY1ODQ2ODRhYjc4NTIxNGFkZDE2NGJlNzYyNGIifX19");
            migrateMessageColorHead(configuration, "cyber_mint", "CYAN_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMDdjNzhmM2VlNzgzZmVlY2QyNjkyZWJhNTQ4NTFkYTVjNDMyMzA1NWViZDJmNjgzY2QzZTgzMDJmZWE3YyJ9fX0=");
            migrateMessageColorHead(configuration, "orchid_flash", "MAGENTA_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZGNmMjgzNTE4MGNiZmVjM2IzMTdkNmE0NzQ5MWE3NGFlNzE0MzViYTE2OWE1NzkyNWI5MDk2ZWEyZjljNjFiNiJ9fX0=");
            migrateMessageColorHead(configuration, "acid_sky", "LIGHT_BLUE_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMzNmNzVjYzJiN2YzYjI0MTgyNDJlNDU0MTg3MTU2YzUxYjA1OGU0MzQyNTQ4OWE4MGE1NTY4NTQyYjgzYzk0In19fQ==");
            migrateMessageColorHead(configuration, "polar_light", "GLOW_INK_SAC", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMDdjNzhmM2VlNzgzZmVlY2QyNjkyZWJhNTQ4NTFkYTVjNDMyMzA1NWViZDJmNjgzY2QzZTgzMDJmZWE3YyJ9fX0=");
            migrateMessageColorHead(configuration, "cherry_soda", "PINK_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmMxYjRjYjdmNmYxNjEyMjNiZjBiM2U2YjNkOGFhZDRjMTBhYmIyNGJhNTI1NGYwZWY0MDBjOTY3NGY5YTYzIn19fQ==");
            migrateMessageColorHead(configuration, "cosmic_ice", "LAPIS_LAZULI", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjhhZmExNTU1ZTlmODc2NDgxZTNjNDI5OWVjNmU5MWQyMmI0MDc1ZTY3ZTU4ZWY4MGRjZDE5MGFjZTY1MTlmIn19fQ==");
            migrateMessageColorHead(configuration, "honey_lavender", "HONEYCOMB", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2Y4OTVmYjA3NWI4Njg5ZmEzY2NiM2QxMmM4NDExNjc1ODc4NGM4ZTdlYWUyYTI4MmEyYjQwYTYyOTc1Yzg0ZSJ9fX0=");
            migrateMessageColorHead(configuration, "sea_glass", "PRISMARINE_CRYSTALS", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMDdjNzhmM2VlNzgzZmVlY2QyNjkyZWJhNTQ4NTFkYTVjNDMyMzA1NWViZDJmNjgzY2QzZTgzMDJmZWE3YyJ9fX0=");
            migrateMessageColorHead(configuration, "velvet_dusk", "AMETHYST_SHARD", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYTMyYWUyY2I4ZDJhZTYxNTE0MWQyYzY1ODkyZjM2NGZjYWRkZjczZmRlYzk5YmUxYWE2ODc0ODYzZWViNWMifX19");
            migrateMessageColorHead(configuration, "neon_melon", "LIME_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvM2Y4OTVmYjA3NWI4Njg5ZmEzY2NiM2QxMmM4NDExNjc1ODc4NGM4ZTdlYWUyYTI4MmEyYjQwYTYyOTc1Yzg0ZSJ9fX0=");
            migrateMessageColorHead(configuration, "rose_quartz", "QUARTZ", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvZmMxYjRjYjdmNmYxNjEyMjNiZjBiM2U2YjNkOGFhZDRjMTBhYmIyNGJhNTI1NGYwZWY0MDBjOTY3NGY5YTYzIn19fQ==");
            migrateMessageColorHead(configuration, "blue_hour", "BLUE_DYE", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvYjhhZmExNTU1ZTlmODc2NDgxZTNjNDI5OWVjNmU5MWQyMmI0MDc1ZTY3ZTU4ZWY4MGRjZDE5MGFjZTY1MTlmIn19fQ==");
            migrateMessageColorHead(configuration, "aurora_coral", "HEART_OF_THE_SEA", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNWZkZTNiZmNlMmQ4Y2I3MjRkZTg1NTZlNWVjMjFiN2YxNWY1ODQ2ODRhYjc4NTIxNGFkZDE2NGJlNzYyNGIifX19");
            migrateMessageColorHead(configuration, "pixel_sherbet", "GLOWSTONE_DUST", "eyJ0ZXh0dXJlcyI6eyJTS0lOIjp7InVybCI6Imh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvMmM0ODg2ZWYzNjJiMmM4MjNhNmFhNjUyNDFjNWM3ZGU3MWM5NGQ4ZWM1ODIyYzUxZTk2OTc2NjQxZjUzZWEzNSJ9fX0=");
            configuration.set("menu.layout-version", 14);
        }
    }

    private void migrateNicknameColorMaterial(YamlConfiguration configuration, String id, String oldMaterial) {
        String path = "nickname-color-items." + id + ".material";
        if (configuration.getString(path, oldMaterial).equalsIgnoreCase(oldMaterial)) {
            configuration.set(path, "PLAYER_HEAD");
        }
    }

    private void migrateMessageColorHead(YamlConfiguration configuration, String id, String oldMaterial, String defaultValue) {
        String base = "message-color-items." + id;
        String materialPath = base + ".material";
        if (configuration.getString(materialPath, oldMaterial).equalsIgnoreCase(oldMaterial)) {
            configuration.set(materialPath, "PLAYER_HEAD");
        }
        if (!configuration.contains(base + ".head.minecraft-heads")) {
            configuration.set(base + ".head.minecraft-heads", "");
        }
        if (!configuration.contains(base + ".head.value")) {
            configuration.set(base + ".head.value", defaultValue);
        }
    }

    private boolean migrateBadgeGuiSettings() {
        ConfigurationSection section = badges.getConfigurationSection("badges");
        if (section == null) {
            return false;
        }
        boolean changed = false;
        for (String badgeId : section.getKeys(false)) {
            String sourcePath = "badges." + badgeId + ".gui";
            ConfigurationSection source = badges.getConfigurationSection(sourcePath);
            if (source == null) {
                continue;
            }
            String targetPath = "badges." + badgeId;
            if (!gui.contains(targetPath)) {
                copySection(source, gui, targetPath);
            }
            badges.set(sourcePath, null);
            changed = true;
        }
        return changed;
    }

    private void copySection(ConfigurationSection source, YamlConfiguration target, String targetPath) {
        for (String key : source.getKeys(true)) {
            Object value = source.get(key);
            if (!(value instanceof ConfigurationSection)) {
                target.set(targetPath + "." + key, value);
            }
        }
    }

    private void migratePath(YamlConfiguration configuration, String oldPath, String newPath) {
        if (!configuration.contains(oldPath)) {
            return;
        }
        if (!configuration.contains(newPath)) {
            configuration.set(newPath, configuration.get(oldPath));
        }
        configuration.set(oldPath, null);
    }

    public YamlConfiguration badges() {
        return badges;
    }

    public YamlConfiguration messages() {
        return messages;
    }

    public YamlConfiguration gui() {
        return gui;
    }

    public YamlConfiguration nicknameColors() {
        return nicknameColors;
    }

    public YamlConfiguration messageColors() {
        return messageColors;
    }
}
