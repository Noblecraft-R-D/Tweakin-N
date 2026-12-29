package com.github.sachin.tweakin;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.regex.Pattern;
import org.bukkit.configuration.file.YamlConfiguration;

/** Run directly against the packaged plugin and Paper libraries. No server or network needed. */
public final class LanguageCheck {
    private static YamlConfiguration read(String file) {
        var stream = Objects.requireNonNull(Language.class.getResourceAsStream("/" + file + ".yml"), file);
        return YamlConfiguration.loadConfiguration(new InputStreamReader(stream, StandardCharsets.UTF_8));
    }

    private static void check(boolean result, String reason) {
        if (!result) throw new AssertionError(reason);
    }

    private static List<String> placeholders(Object value) {
        return Pattern.compile("%[a-zA-Z_-]+%").matcher(value.toString()).results()
                .map(m -> m.group()).sorted().toList();
    }

    public static void main(String[] args) {
        var config = read("config");
        var zh = read("lang/zh_CN");
        check(config.getString("language").equals("en_US"), "default language");
        check(Language.select("en_US") && Language.name("jumpy-boats").equals("jumpy-boats"), "English");
        check(Language.select("zh-CN") && Language.changed(), "switch");
        check(Language.select("zh_CN") && !Language.changed(), "stable locale");
        int count = 0;
        for (var id : config.getKeys(false)) {
            if (!config.isBoolean(id + ".enabled")) continue;
            count++;
            check(!config.getBoolean(id + ".enabled"), id);
            check(!Language.name(id).equals(id) && Language.label(id).contains(id), id);
            check(!Language.text("tweaks." + id + ".description", "").isBlank(), id);
            var section = config.getConfigurationSection(id);
            for (String key : section.getKeys(true)) {
                if (key.equals("enabled")) continue;
                if (section.isInt(key) || section.isDouble(key) || section.isBoolean(key))
                    check(!Language.setting(key).equals(key), id + "." + key);
            }
        }
        check(count == 57 && zh.getConfigurationSection("tweaks").getKeys(false).size() == count, "tweak count");
        check(Language.name("jumpy-boats").equals("船只跳跃"), "boat");
        check(Language.name("future-tweak").equals("future-tweak"), "missing key");
        check(Language.help("tweakin.command.toggle", "").contains("菜单"), "help");
        check(Language.pose("walking", "&aWalking").equals("&a行走") && Language.pose("walking", "My pose").equals("My pose"), "poses");
        for (String id : zh.getConfigurationSection("poses").getKeys(false)) {
            String original = zh.getString("poses." + id + ".original");
            check(!Language.pose(id, original).equals(original), id);
        }
        for (var file : List.of("messages", "items", "config", "mini-blocks/mini-blocks", "mob-heads/heads")) {
            var base = read(file);
            var live = read(file);
            var translations = zh.getConfigurationSection(file);
            Language.translateDefaults(live, file);
            for (String key : translations.getKeys(true)) {
                if (translations.isConfigurationSection(key)) continue;
                String context = file + "." + key;
                check(base.contains(key), context);
                check(Objects.equals(translations.get(key), live.get(key)), context);
                check(placeholders(base.get(key)).equals(placeholders(live.get(key))), context + " placeholders");
                check(base.isList(key) == live.isList(key), context + " type");
                if (file.equals("config")) check(base.isString(key) || base.isList(key), context);
            }
            for (String key : base.getKeys(true)) {
                if (file.equals("messages") || key.endsWith(".display") && !key.equals("fillar-glass.display")
                        || file.equals("items") && key.endsWith(".lore")) check(translations.contains(key), file + "." + key);
                if (!translations.contains(key) && !base.isConfigurationSection(key))
                    check(Objects.equals(base.get(key), live.get(key)), file + "." + key + " modified");
            }
            System.out.println(file + " OK (" + translations.getKeys(false).size() + ")");
        }
        var items = read("items");
        items.set("trowel.display", "Custom");
        items.set("enabled-button.lore", List.of("custom lore"));
        Language.translateDefaults(items, "items");
        check(items.getString("trowel.display").equals("Custom"), "custom name");
        check(items.getStringList("enabled-button.lore").equals(List.of("custom lore")), "custom lore");
        var messages = read("messages");
        messages.set("prefix", "Custom");
        Language.translateDefaults(messages, "messages");
        check(messages.getString("prefix").equals("Custom") && messages.getString("invalid-tweak").contains("功能"), "custom messages");
        check(Language.select("en_US") && Language.changed(), "switch back");
        var english = read("items");
        Language.translateDefaults(english, "items");
        check(english.getStringList("enabled-button.lore").equals(List.of("&aEnabled")), "English buttons");
        check(!Language.select("xx") && Language.name("jumpy-boats").equals("jumpy-boats"), "fallback");
        System.out.println("PASS: " + count + " disabled tweaks, settings, placeholders, overrides, locale switching");
    }
}
