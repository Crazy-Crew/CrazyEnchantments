package com.badbones69.crazyenchantments.paper.api.utils;

import org.jspecify.annotations.NonNull;
import java.util.Map;

/** Converts legacy color codes to MiniMessage tags. */
public final class LegacyColors {

    private static final Map<Character, String> COLORS = Map.ofEntries(
            Map.entry('0', "black"), Map.entry('1', "dark_blue"), Map.entry('2', "dark_green"),
            Map.entry('3', "dark_aqua"), Map.entry('4', "dark_red"), Map.entry('5', "dark_purple"),
            Map.entry('6', "gold"), Map.entry('7', "gray"), Map.entry('8', "dark_gray"),
            Map.entry('9', "blue"), Map.entry('a', "green"), Map.entry('b', "aqua"),
            Map.entry('c', "red"), Map.entry('d', "light_purple"), Map.entry('e', "yellow"),
            Map.entry('f', "white")
    );

    private static final Map<Character, String> DECORATIONS = Map.of(
            'k', "obf", 'l', "b", 'm', "st", 'n', "u", 'o', "i"
    );

    private LegacyColors() {}

    /**
     * Replaces every legacy code in {@code input} with its MiniMessage tag: {@code &} or the section sign followed by
     * 0-9, a-f, k-o or r in either case, {@code &#RRGGBB}, {@code &x&R&R&G&G&B&B} and a bare {@code #RRGGBB}.
     * A legacy color code also ends the decorations before it, so a color that follows a decoration is written
     * after a {@code <reset>}.
     *
     * <p>Left as they are: text without legacy codes, a code inside an existing MiniMessage tag such as
     * {@code <gradient:#RRGGBB:#RRGGBB>} or {@code <click:open_url:'...'>}, and a {@code #} in the {@code Item:}
     * part of an item string, where it separates the material from its custom model data.
     */
    public static @NonNull String toMiniMessage(@NonNull final String input) {
        final StringBuilder output = new StringBuilder(input.length() + 16);
        final int length = input.length();

        boolean decorated = false;
        int index = 0;

        while (index < length) {
            final char current = input.charAt(index);

            if (current == '#' && isBareHex(input, index)) {
                decorated = color(output, input.substring(index, index + 7), decorated);
                index += 7;

                continue;
            }

            if ((current != '&' && current != '\u00A7') || index + 1 >= length || inArgumentTag(input, index)) {
                output.append(current);
                index++;

                continue;
            }

            final char code = Character.toLowerCase(input.charAt(index + 1));

            if (code == '#' && isHex(input, index + 2, 6)) {
                decorated = color(output, input.substring(index + 1, index + 8), decorated);
                index += 8;
            } else if (code == 'x' && isSpigotHex(input, index)) {
                final StringBuilder hex = new StringBuilder("#");

                for (int digit = 0; digit < 6; digit++) {
                    hex.append(input.charAt(index + 3 + digit * 2));
                }

                decorated = color(output, hex.toString(), decorated);
                index += 14;
            } else if (COLORS.containsKey(code)) {
                decorated = color(output, COLORS.get(code), decorated);
                index += 2;
            } else if (DECORATIONS.containsKey(code)) {
                output.append('<').append(DECORATIONS.get(code)).append('>');
                decorated = true;
                index += 2;
            } else if (code == 'r') {
                output.append("<reset>");
                decorated = false;
                index += 2;
            } else {
                output.append(current);
                index++;
            }
        }

        return output.toString();
    }

    private static boolean color(final StringBuilder output, final String name, final boolean decorated) {
        if (decorated) {
            output.append("<reset>");
        }

        output.append('<').append(name).append('>');

        return false;
    }

    private static boolean isHex(final String input, final int start, final int count) {
        if (start + count > input.length()) return false;

        for (int index = start; index < start + count; index++) {
            if (Character.digit(input.charAt(index), 16) < 0) return false;
        }

        return true;
    }

    private static boolean isBareHex(final String input, final int index) {
        if (!isHex(input, index + 1, 6)) return false;

        if (index > 0 && (input.charAt(index - 1) == '&' || input.charAt(index - 1) == '\u00A7')) return false;

        return !inTag(input, index) && !inItemOption(input, index);
    }

    /** Whether {@code index} lies between a {@code <} and its {@code >} with only tag characters before it. */
    private static boolean inTag(final String input, final int index) {
        final int open = input.lastIndexOf('<', index - 1);

        if (open < 0 || input.indexOf('>', index) < 0) return false;

        for (int position = open + 1; position < index; position++) {
            final char current = input.charAt(position);

            if (!Character.isLetterOrDigit(current) && "_:#/!?.-".indexOf(current) < 0) return false;
        }

        return true;
    }

    /** Whether {@code index} lies inside a tag that has arguments, such as {@code <click:open_url:'...'>}. */
    private static boolean inArgumentTag(final String input, final int index) {
        final int open = input.lastIndexOf('<', index - 1);

        if (open < 0 || input.indexOf('>', index) < 0 || input.lastIndexOf('>', index - 1) > open) return false;

        int position = open + 1;

        while (position < index && (Character.isLetter(input.charAt(position)) || input.charAt(position) == '_')) {
            position++;
        }

        return position > open + 1 && position < index && input.charAt(position) == ':';
    }

    /** Whether {@code index} lies in the {@code Item:} option of an item string, whose options are split by commas. */
    private static boolean inItemOption(final String input, final int index) {
        int start = input.lastIndexOf(',', index - 1) + 1;

        while (start < index && " '\"".indexOf(input.charAt(start)) >= 0) {
            start++;
        }

        return input.regionMatches(true, start, "Item:", 0, 5);
    }

    private static boolean isSpigotHex(final String input, final int index) {
        if (index + 14 > input.length()) return false;

        for (int digit = 0; digit < 6; digit++) {
            final char marker = input.charAt(index + 2 + digit * 2);

            if ((marker != '&' && marker != '\u00A7') || Character.digit(input.charAt(index + 3 + digit * 2), 16) < 0) {
                return false;
            }
        }

        return true;
    }
}
