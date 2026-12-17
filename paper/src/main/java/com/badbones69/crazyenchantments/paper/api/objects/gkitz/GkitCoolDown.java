package com.badbones69.crazyenchantments.paper.api.objects.gkitz;

import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

public class GkitCoolDown extends AbstractCooldown {

    private final long epochTimestamp;

    public GkitCoolDown() {
        this.epochTimestamp = 0L;
    }
    
    /**
     * @param epochTimeStamp When the cool-down ends.
     */
    public GkitCoolDown(final long epochTimeStamp) {
        this.epochTimestamp = epochTimeStamp;
    }

    @Override
    public long getCooldown() {
        return this.epochTimestamp;
    }

    @Override
    public boolean isExpired() {
        if (this.epochTimestamp <= 0) { // yes, expired.
            return true;
        }

        return Instant.now().isAfter(Instant.ofEpochMilli(this.epochTimestamp));
    }

    @Override
    public Map<String, String> getDisplay() {
        final Map<String, String> placeholders = new HashMap<>();

        placeholders.put("%day%", "0");
        placeholders.put("%hour%", "0");
        placeholders.put("%minute%", "0");
        placeholders.put("%second%", "0");

        if (this.epochTimestamp <= 0) {
            return placeholders;
        }

        final Instant now = Instant.now();
        final Instant later = Instant.ofEpochMilli(this.epochTimestamp);

        if (now.isAfter(later)) {
            return placeholders;
        }

        final Duration duration = Duration.between(now, later);

        placeholders.put("%day%", String.valueOf(duration.toDays()));
        placeholders.put("%hour%", String.valueOf(duration.toHoursPart()));
        placeholders.put("%minute%", String.valueOf(duration.toMinutesPart()));
        placeholders.put("%second%", String.valueOf(duration.toSecondsPart()));

        return placeholders;
    }
}