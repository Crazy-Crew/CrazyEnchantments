package com.ryderbelserion.crazyenchantments.common.api.objects;

import java.time.Duration;
import java.time.Instant;
import java.util.Locale;

public abstract class AbstractKit {

    protected final String kitName;
    protected final String cooldown;

    public AbstractKit(final String kitName, final String cooldown) {
        this.cooldown = cooldown;
        this.kitName = kitName;
    }

    public String getTinyName() {
        return getName().toLowerCase();
    }

    public long getCooldown() { // gets epoch version of cooldown from gkit file.
        return parse(this.cooldown);
    }

    public String getName() {
        return this.kitName;
    }

    private long parse(final String cooldown) {
        final String lowercase = cooldown.toLowerCase(Locale.ROOT);
        final String uppercase = cooldown.toUpperCase(Locale.ROOT);

        final String format = lowercase.endsWith("d") ? "P%s".formatted(uppercase) : "PT%s".formatted(uppercase);

        return Instant.now().plus(Duration.parse(format)).toEpochMilli();
    }
}