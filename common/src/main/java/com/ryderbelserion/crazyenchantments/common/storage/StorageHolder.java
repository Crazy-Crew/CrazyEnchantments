package com.ryderbelserion.crazyenchantments.common.storage;

import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import com.ryderbelserion.crazyenchantments.common.api.storage.AbstractStorageHolder;
import com.ryderbelserion.crazyenchantments.common.api.storage.AbstractUserHolder;
import com.ryderbelserion.crazyenchantments.common.storage.impl.ConnectionFactory;
import java.util.Map;
import java.util.UUID;

public class StorageHolder implements AbstractUserHolder, AbstractStorageHolder {

    private final ConnectionFactory factory;

    public StorageHolder(final ConnectionFactory factory) {
        this.factory = factory;
    }

    @Override
    public void addKitCooldown(final UUID uuid, final AbstractKit kit) {
        this.factory.addKitCooldown(uuid, kit);
    }

    @Override
    public boolean hasKitCooldown(final UUID uuid, final AbstractKit kit) {
        return this.factory.hasKitCooldown(uuid, kit);
    }

    @Override
    public boolean isKitCooldownExpired(final UUID uuid, final AbstractKit kit) {
        return this.factory.isKitCooldownExpired(uuid, kit);
    }

    @Override
    public <T extends AbstractCooldown> T getKitCooldown(final UUID uuid, final AbstractKit kit) {
        return this.factory.getKitCooldown(uuid, kit);
    }

    @Override
    public void removeKitCooldown(final UUID uuid, final AbstractKit kit) {
        this.factory.removeKitCooldown(uuid, kit);
    }

    @Override
    public Map<String, AbstractCooldown> getKitCooldowns(final UUID uuid) {
        return this.factory.getKitCooldowns(uuid);
    }

    @Override
    public void stop() {
        this.factory.stop();
    }

    @Override
    public StorageHolder init() {
        this.factory.init();

        return this;
    }
}