package me.sparklee.LivesSMP.utils;

import me.sparklee.LivesSMP.LivesSMP;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.serializer.legacy.LegacyComponentSerializer;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class Messages {

    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static final LegacyComponentSerializer LEGACY_SECTION = LegacyComponentSerializer.legacySection();
    private static final Pattern LEGACY_CODES = Pattern.compile("(?i)&#([0-9a-f]{6})|&([0-9a-fk-or])");
    private static final Pattern COMMAND_ARGUMENT = Pattern.compile("<(player|amount)>");
    private static final Map<Character, String> LEGACY_TAGS = Map.ofEntries(
            Map.entry('0', "black"), Map.entry('1', "dark_blue"), Map.entry('2', "dark_green"),
            Map.entry('3', "dark_aqua"), Map.entry('4', "dark_red"), Map.entry('5', "dark_purple"),
            Map.entry('6', "gold"), Map.entry('7', "gray"), Map.entry('8', "dark_gray"),
            Map.entry('9', "blue"), Map.entry('a', "green"), Map.entry('b', "aqua"),
            Map.entry('c', "red"), Map.entry('d', "light_purple"), Map.entry('e', "yellow"),
            Map.entry('f', "white"), Map.entry('k', "obfuscated"), Map.entry('l', "bold"),
            Map.entry('m', "strikethrough"), Map.entry('n', "underlined"),
            Map.entry('o', "italic"), Map.entry('r', "reset")
    );

    private Messages() {
    }

    /**
     * Parses MiniMessage tags and also translates legacy ampersand and hex color codes.
     * Both formats can be mixed within the same message.
     */
    public static Component component(String message) {
        if (message == null || message.isEmpty()) return Component.empty();

        Matcher matcher = LEGACY_CODES.matcher(message);
        StringBuffer normalized = new StringBuffer();
        while (matcher.find()) {
            String replacement;
            if (matcher.group(1) != null) {
                replacement = "<#" + matcher.group(1) + ">";
            } else {
                replacement = "<" + LEGACY_TAGS.get(Character.toLowerCase(matcher.group(2).charAt(0))) + ">";
            }
            matcher.appendReplacement(normalized, Matcher.quoteReplacement(replacement));
        }
        matcher.appendTail(normalized);
        Matcher argumentMatcher = COMMAND_ARGUMENT.matcher(normalized.toString());
        StringBuffer escapedArguments = new StringBuffer();
        while (argumentMatcher.find()) {
            argumentMatcher.appendReplacement(
                    escapedArguments,
                    Matcher.quoteReplacement("\\<" + argumentMatcher.group(1) + ">")
            );
        }
        argumentMatcher.appendTail(escapedArguments);
        return MINI_MESSAGE.deserialize(escapedArguments.toString());
    }

    /**
     * Compatibility helper for code paths that still require a legacy string.
     * Prefer {@link #component(String)} when sending or displaying rich text.
     */
    public static String color(String message) {
        return LEGACY_SECTION.serialize(component(message));
    }

    /** Removes formatting from a message, for use in plain-text contexts such as ban reasons. */
    public static String strip(String message) {
        if (message == null) return "";
        return PlainTextComponentSerializer.plainText().serialize(component(message));
    }

    public static String strip(Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }

    public static String prefix() {
        LivesSMP plugin = LivesSMP.getInstance();
        String rawPrefix = plugin == null
                ? "<gold>[LivesSMP] <white>"
                : plugin.getConfig().getString("prefix", "<gold>[LivesSMP] <white>");
        return color(rawPrefix);
    }

    /** Formats a message with the configured prefix. */
    public static String format(String message) {
        return LEGACY_SECTION.serialize(prefixedComponent(message));
    }

    public static Component prefixedComponent(String message) {
        LivesSMP plugin = LivesSMP.getInstance();
        String rawPrefix = plugin == null
                ? "<gold>[LivesSMP] <white>"
                : plugin.getConfig().getString("prefix", "<gold>[LivesSMP] <white>");
        return component(rawPrefix).append(component(message));
    }

    /** Returns a colored heart display for the given number of lives. */
    public static Component hearts(int lives) {
        if (lives <= 0) return Component.text("☠").color(net.kyori.adventure.text.format.NamedTextColor.GRAY);
        if (lives == 1) return Component.text("❤").color(net.kyori.adventure.text.format.NamedTextColor.RED);
        if (lives == 2) return Component.text("❤❤").color(net.kyori.adventure.text.format.NamedTextColor.YELLOW);
        if (lives == 3) return Component.text("❤❤❤").color(net.kyori.adventure.text.format.NamedTextColor.GREEN);
        return Component.text("❤ x" + lives).color(net.kyori.adventure.text.format.NamedTextColor.GREEN);
    }

}
