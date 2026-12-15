package com.ryderbelserion.crazyenchantments.common.api.objects;

import java.util.UUID;

public abstract class AbstractPlayer {

    protected final UUID uuid;

    public AbstractPlayer(final UUID uuid) {
        this.uuid = uuid;
    }
}