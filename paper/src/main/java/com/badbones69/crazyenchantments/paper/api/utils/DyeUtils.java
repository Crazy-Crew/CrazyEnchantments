package com.badbones69.crazyenchantments.paper.api.utils;

import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.ryderbelserion.fusion.paper.utils.ColorUtils;
import org.bukkit.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public class DyeUtils {

    public static List<Color> color(final String index) {
        final List<Color> colors = new ArrayList<>();

        if (index.contains(", ")) {
            for (final String key : index.split(", ")) {
                final Color color = ColorUtils.getColor(key);

                colors.add(color);
            }
        } else {
            colors.add(ColorUtils.getColor(index));
        }

        return colors;
    }

    public static Color getColor(final String index) {
        return ColorUtils.getColor(index);
    }

    public static ItemBuilder getRandomPaneColor() {
        final List<String> panes = Arrays.asList(
                "WHITE_STAINED_GLASS_PANE",
                "ORANGE_STAINED_GLASS_PANE",
                "MAGENTA_STAINED_GLASS_PANE",
                "LIGHT_BLUE_STAINED_GLASS_PANE",
                "YELLOW_STAINED_GLASS_PANE",
                "LIME_STAINED_GLASS_PANE",
                "PINK_STAINED_GLASS_PANE",
                "GRAY_STAINED_GLASS_PANE",
                // Skipped 8 due to it being basically invisible in a GUI.
                "CYAN_STAINED_GLASS_PANE",
                "PURPLE_STAINED_GLASS_PANE",
                "BLUE_STAINED_GLASS_PANE",
                "BROWN_STAINED_GLASS_PANE",
                "GREEN_STAINED_GLASS_PANE",
                "RED_STAINED_GLASS_PANE",
                "BLACK_STAINED_GLASS_PANE");

        return new ItemBuilder().setMaterial(panes.get(ThreadLocalRandom.current().nextInt(panes.size())));
    }
}