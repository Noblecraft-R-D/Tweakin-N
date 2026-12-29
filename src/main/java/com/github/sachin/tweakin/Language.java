package com.github.sachin.tweakin;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;
import java.util.Objects;

/** Server-wide display strings. Never use translated text for command arguments or item IDs. */
public final class Language {
    private static YamlConfiguration strings = new YamlConfiguration();
    private static boolean chinese;
    private static boolean changed;

    public static boolean changed() {
        return changed;
    }

    private Language() {}

    public static void reload(Tweakin plugin) {
        String locale = plugin.getConfig().getString("language", "en_US").trim();
        if (!select(locale)) {
            plugin.getLogger().warning("Unknown language '" + locale + "'. Using en_US.");
        }
        translateDefaults(plugin.getConfig(), "config");
    }

    static boolean select(String locale) {
        locale = locale.replace('-', '_').toLowerCase(Locale.ROOT);
        boolean previous = chinese;
        chinese = locale.equals("zh_cn") || locale.equals("zh");
        changed = previous != chinese;
        if (changed) strings = chinese ? resource("lang/zh_CN.yml") : new YamlConfiguration();
        return chinese || locale.equals("en_us") || locale.equals("en");
    }

    private static YamlConfiguration resource(String path) {
        var stream = Objects.requireNonNull(Language.class.getResourceAsStream("/" + path), path);
        return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    // Overlay only stock text in memory. Never write translations into server-owned YAML.
    public static void translateDefaults(ConfigurationSection live, String section) {
        var translations = strings.getConfigurationSection(section);
        if (translations == null) return;
        var defaults = resource(section + ".yml");
        for (String key : translations.getKeys(true)) {
            if (translations.isConfigurationSection(key) || !defaults.contains(key)) continue;
            if (!live.contains(key) || Objects.equals(live.get(key), defaults.get(key))) {
                live.set(key, translations.get(key));
            }
        }
    }

    public static String text(String key, String fallback) {
        return strings.getString(key, fallback);
    }

    public static String name(String id) {
        return text("tweaks." + id + ".name", id);
    }

    public static String label(String id) {
        return withId(name(id), id);
    }

    public static String setting(String key) {
        return withId(text("settings." + key.replace('.', '-'), key), key);
    }

    private static String withId(String translated, String id) {
        return translated.equals(id) ? id : translated + " (" + id + ")";
    }

    public static String help(String permission, String description) {
        return text("help." + permission.substring(permission.lastIndexOf('.') + 1), description);
    }

    public static String pose(String id, String display) {
        String key = "poses." + id;
        if (!display.equals(text(key + ".original", ""))) return display;
        return text(key + ".display", display);
    }
}
