package com.ryderbelserion.crazyenchantments.common.api.storage;

import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import java.util.Map;
import java.util.UUID;

public interface AbstractUserHolder {

    void addKitCooldown(final UUID uuid, final AbstractKit kit);

    boolean hasKitCooldown(final UUID uuid, final AbstractKit kit);

    boolean isKitCooldownExpired(final UUID uuid, final AbstractKit kit);

    <T extends AbstractCooldown> T getKitCooldown(final UUID uuid, final AbstractKit kit);

    void removeKitCooldown(final UUID uuid, final AbstractKit kit);

    Map<String, AbstractCooldown> getKitCooldowns(final UUID uuid);

}