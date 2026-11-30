package com.ryderbelserion.common.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class ComponentUtils {

    public static String plain(final Component component) {
        return PlainTextComponentSerializer.plainText().serialize(component);
    }
}