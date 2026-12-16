package me.sparklee.LivesSMP.utils;

import me.sparklee.LivesSMP.LivesSMP;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import org.bukkit.configuration.file.FileConfiguration;

public final class MessageManager {

    private static volatile FileConfiguration config;

    private MessageManager() {
    }

    public static void load() {
        config = LivesSMP.getInstance().getConfig();
    }

    /** Returns the prefixed configured message, parsed as MiniMessage or legacy color codes. */
    public static Component get(String path, String fallback) {
        return getComponent(path, fallback);
    }

    /** Returns the configured prefix and message as a MiniMessage component. */
    public static Component getComponent(String path, String fallback) {
        FileConfiguration current = config;
        if (current == null) {
            load();
            current = config;
        }

        String prefix = current.getString("prefix", "&6[LivesSMP] &f");
        String value = current.getString("messages." + path, fallback);
        return Messages.component(prefix).append(Messages.component(value == null ? fallback : value));
    }

    public static Component formatPlaceholders(Component message, String player, String target, int lives) {
        return formatPlaceholders(message, player, target, lives, -1);
    }

    public static Component formatPlaceholders(Component message, String player, String target, int lives, int amount) {
        Component result = replace(message, "%player%", player == null ? "" : player)
                .replaceText(TextReplacementConfig.builder()
                        .matchLiteral("%lives%")
                        .replacement(String.valueOf(lives))
                        .build());
        result = replace(result, "%target%", target == null ? "" : target);
        if (amount >= 0) {
            result = replace(result, "%amount%", String.valueOf(amount));
        }
        return result;
    }

    /** Parses a standalone configured rich-text value such as an item name or lore line. */
    public static Component parse(String message) {
        return Messages.component(message);
    }

    public static Component replace(Component message, String placeholder, String value) {
        return message.replaceText(TextReplacementConfig.builder()
                .matchLiteral(placeholder)
                .replacement(value)
                .build());
    }

    public static Component replace(Component message, String placeholder, Component value) {
        return message.replaceText(TextReplacementConfig.builder()
                .matchLiteral(placeholder)
                .replacement(value)
                .build());
    }

}
