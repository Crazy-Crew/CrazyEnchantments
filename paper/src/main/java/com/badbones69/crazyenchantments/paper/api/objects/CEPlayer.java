package com.badbones69.crazyenchantments.paper.api.objects;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.enums.CEnchantments;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GkitCoolDown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractPlayer;
import com.ryderbelserion.crazyenchantments.common.storage.StorageHolder;
import com.ryderbelserion.crazyenchantments.common.storage.cache.CacheManager;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.folia.Scheduler;
import com.ryderbelserion.fusion.paper.builders.folia.FoliaScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Server;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EntityEquipment;
import org.bukkit.inventory.ItemStack;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

//todo() register gkit permissions
public class CEPlayer extends AbstractPlayer {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final FusionPaper fusion = FusionProvider.api();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final StorageHolder holder = this.platform.getHolder();

    private final CacheManager cacheManager = this.platform.getCacheManager();

    private final Server server = this.plugin.getServer();

    private final Set<CEnchantments> onCooldown = ConcurrentHashMap.newKeySet();
    private final String playerName;
    private Double rageMultiplier;
    private boolean hasRage;
    private int rageLevel;
    private ScheduledTask rageTask;
    
    /**
     * Used to make a new CEPlayer.
     * @param uuid The player uuid.
     */
    public CEPlayer(final String player, final UUID uuid) {
        super(uuid);

        this.hasRage = false;
        this.rageLevel = 0;
        this.rageMultiplier = 0.0;
        this.rageTask = null;
        this.playerName = player;
    }

    public CEPlayer(final UUID uuid) {
        this("N/A", uuid);
    }

    @Override
    public void clean() {
        this.cacheManager.purgeCooldown(this.uuid);
    }

    @Override
    public void init() {
        final Map<String, AbstractCooldown> cooldowns = this.holder.getKitCooldowns(this.uuid);

        if (cooldowns.isEmpty()) {
            return;
        }

        for (final Map.Entry<String, AbstractCooldown> entries : cooldowns.entrySet()) {
            final String kit = entries.getKey();

            final GKitz gkit = this.platform.mapKit(kit);

            if (gkit == null) {
                continue;
            }

            final AbstractCooldown cooldown = entries.getValue();

            if (cooldown.isExpired()) {
                this.holder.removeKitCooldown(this.uuid, gkit);

                continue;
            }

            this.cacheManager.addCooldown(this.uuid, gkit, cooldown);
        }
    }

    /**
     * Get the player from the CEPlayer.
     * @return Player from the CEPlayer.
     */
    public Optional<Player> getPlayer() {
        return Optional.ofNullable(this.server.getPlayer(this.uuid));
    }

    public String getPlayerName() {
        return this.playerName;
    }

    public UUID getUuid() {
        return this.uuid;
    }

    /**
     * Give a player a gkit.
     * @param kit The gkit you wish to give them.
     */
    public void giveGKit(GKitz kit) {
        getPlayer().ifPresent(player -> {
            final EntityEquipment equipment = player.getEquipment();

            for (final ItemStack item : kit.getKitItems(player)) {
                if (item.isEmpty()) {
                    continue;
                }

                final String itemType = item.getType().toString();

                if (kit.canAutoEquip()) {
                    switch (itemType.contains("_") ? itemType.toLowerCase().split("_")[1] : "No") {
                        case "helmet" -> {
                            if (equipment.getHelmet().isEmpty()) break;

                            equipment.setHelmet(item);

                            continue;
                        }

                        case "chestplate" -> {
                            if (equipment.getChestplate().isEmpty()) break;

                            equipment.setChestplate(item);

                            continue;
                        }

                        case "leggings" -> {
                            if (equipment.getLeggings().isEmpty()) break;

                            equipment.setLeggings(item);

                            continue;
                        }

                        case "boots" -> {
                            if (equipment.getBoots().isEmpty()) break;

                            equipment.setBoots(item);

                            continue;
                        }
                    }
                }

                Methods.addItemToInventory(player, item);
            }

            new FoliaScheduler(this.plugin, Scheduler.global_scheduler) {
                @Override
                public void run() {
                    final String name = player.getName();

                    final ConsoleCommandSender sender = server.getConsoleSender();

                    for (final String cmd : kit.getCommands()) {
                        server.dispatchCommand(sender, fusion.replacePlaceholders(cmd, Map.of("%Player%", name)));
                    }
                }
            }.runNow();
        });
    }
    
    /**
     * If the player has permission to use the gkit.
     * @param kit The gkit you are checking.
     * @return True if they can use it and false if they can't.
     */
    public boolean hasGkitPermission(GKitz kit) {
        final Optional<Player> optional = getPlayer();

        if (optional.isEmpty()) {
            return true;
        }

        final Player player = optional.get();

        return player.hasPermission("crazyenchantments.bypass.gkitz") || player.hasPermission("crazyenchantments.gkitz." + kit.getTinyName());
    }
    
    /**
     * If the player can use the gkit. Checks their cool-downs and permissions.
     * @param kit The gkit you want to check.
     * @return True if they don't have a cool-down, and they have permission.
     */
    public boolean isExpired(final Player player, final GKitz kit) {
        if (player.hasPermission("crazyenchantments.bypass.gkitz")) {
            return false; // if they have permission, they don't have a cooldown
        }

        return this.holder.isKitCooldownExpired(this.uuid, kit);
    }
    
    /**
     * Get a cool-down of a gkit.
     *
     * @param kit The gkit you are checking.
     * @return The cool-down object the player has.
     */
    public GkitCoolDown getCooldown(final GKitz kit) {
        return this.holder.getKitCooldown(this.uuid, kit);
    }
    
    /**
     * Add a cool-down of a gkit to a player.
     * @param kit The gkit you want to get the cool-down for.
     */
    public void addCooldown(final GKitz kit) {
        this.holder.addKitCooldown(this.uuid, kit);
    }
    
    /**
     * Remove a cool-down from a player.
     * @param kit The gkit cool-down you want to remove.
     */
    public void removeCooldown(final GKitz kit) {
        this.holder.removeKitCooldown(this.uuid, kit);
    }
    
    /**
     * Get the player's rage damage multiplier.
     */
    public Double getRageMultiplier() {
        return this.rageMultiplier;
    }
    
    /**
     * Set the player's rage damage multiplier.
     * @param rageMultiplier The player's new rage damage multiplier.
     */
    public void setRageMultiplier(final double rageMultiplier) {
        this.rageMultiplier = rageMultiplier;
    }
    
    /**
     * Check if the player is in rage.
     */
    public boolean hasRage() {
        return this.hasRage;
    }
    
    /**
     * Toggle on/off the player's rage.
     * @param hasRage If the player has rage.
     */
    public void setRage(boolean hasRage) {
        this.hasRage = hasRage;
    }
    
    /**
     * Get the level of rage the player is in.
     */
    public int getRageLevel() {
        return this.rageLevel;
    }
    
    /**
     * Set the level of rage the player is in.
     * @param rageLevel The player's new rage level.
     */
    public void setRageLevel(int rageLevel) {
        this.rageLevel = rageLevel;
    }
    
    /**
     * Get the cooldown task the player's rage has till they calm down.
     */
    public ScheduledTask getRageTask() {
        return this.rageTask;
    }
    
    /**
     * Set the new cooldown task for the player's rage.
     * @param rageTask The new cooldown task for the player.
     */
    public void setRageTask(ScheduledTask rageTask) {
        this.rageTask = rageTask;
    }

    /**
     * Checks if the player currently has the specified enchant on cooldown.
     * If not on cooldown, adds one to the player for the specified enchant.
     * @param enchant {@link CEnchantments} to check for.
     * @param delay Delay in ticks to add a cooldown for.
     * @return True if they already had a cooldown.
     */
    public boolean onEnchantCooldown(final CEnchantments enchant, final int delay) {
        if (this.onCooldown.contains(enchant)) return true;

        this.onCooldown.add(enchant);

        // Limit players to using each enchant only once per second.
        new FoliaScheduler(this.plugin, Scheduler.async_scheduler, TimeUnit.MILLISECONDS) {
            @Override
            public void run() {
                onCooldown.remove(enchant);
            }
        }.runDelayed(delay * 50L);

        return false;
    }
}