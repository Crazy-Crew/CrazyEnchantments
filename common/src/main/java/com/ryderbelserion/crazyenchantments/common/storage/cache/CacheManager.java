package com.ryderbelserion.crazyenchantments.common.storage.cache;

import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class CacheManager {

    private final Map<UUID, Map<String, AbstractCooldown>> cooldowns = new ConcurrentHashMap<>();

    private final CrazyEnchantmentsPlugin plugin;

    public CacheManager(final CrazyEnchantmentsPlugin plugin) {
        this.plugin = plugin;
    }

    public void addCooldown(final UUID uuid, final AbstractKit kit, final AbstractCooldown cooldown) {
        this.cooldowns.computeIfAbsent(uuid, _ -> new ConcurrentHashMap<>()).putIfAbsent(kit.getTinyName(), cooldown);
    }

    public void removeCooldown(final UUID uuid, final AbstractKit kit) {
        final Map<String, AbstractCooldown> values = this.cooldowns.computeIfPresent(uuid, (_, cooldown) -> {
            cooldown.remove(kit.getTinyName());

            return cooldown.isEmpty() ? new ConcurrentHashMap<>() : cooldown;
        });

        if (values == null) {
            this.cooldowns.remove(uuid);

            return;
        }

        if (values.isEmpty()) {
            this.cooldowns.remove(uuid);
        }
    }

    public boolean isExpired(final UUID uuid, final AbstractKit kit) {
        if (!hasCooldown(uuid)) {
            return false;
        }

        final Map<String, AbstractCooldown> cooldowns = this.cooldowns.get(uuid);

        final String tinyName = kit.getTinyName();

        if (!cooldowns.containsKey(tinyName)) {
            return false;
        }

        return cooldowns.get(tinyName).isExpired();
    }

    public AbstractCooldown getCooldown(final UUID uuid, final AbstractKit kit) {
        return this.cooldowns.computeIfAbsent(uuid, _ -> new ConcurrentHashMap<>()).getOrDefault(kit.getTinyName(), this.plugin.mapCooldown(0L));
    }

    public boolean hasCooldown(final UUID uuid, final AbstractKit kit) {
        if (!hasCooldown(uuid)) {
            return false;
        }

        final Map<String, AbstractCooldown> cooldowns = this.cooldowns.get(uuid);

        return cooldowns.containsKey(kit.getTinyName());
    }

    public boolean hasCooldown(final UUID uuid) {
        return this.cooldowns.containsKey(uuid);
    }

    public void purgeCooldown(final UUID uuid) { // deletes it all on player quit.
        this.cooldowns.remove(uuid);
    }

    public Map<String, AbstractCooldown> getCooldowns(final UUID uuid) {
        return this.cooldowns.getOrDefault(uuid, new ConcurrentHashMap<>());
    }

    public int size(final UUID uuid) {
        return this.cooldowns.getOrDefault(uuid, new ConcurrentHashMap<>()).size();
    }

    public int size() {
        return this.cooldowns.size();
    }
}