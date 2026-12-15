package com.ryderbelserion.crazyenchantments.common.api.objects;

import java.util.Map;

public abstract class AbstractCooldown {

    public abstract long getCooldown();

    public abstract boolean isExpired();

    public abstract Map<String, String> getDisplay();

}