package com.badbones69.crazyenchantments.paper.controllers;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.folia.FoliaScheduler;
import net.kyori.adventure.bossbar.BossBar;
import org.bukkit.entity.Player;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class BossBarController { //todo() this shit sucks lol

    private final HashMap<UUID, BossBar> bossBars;
    private final CrazyEnchantments plugin;

    private final FusionPaper fusion = (FusionPaper) FusionProvider.api();

    public BossBarController(CrazyEnchantments plugin) {
        this.bossBars = new HashMap<>();
        this.plugin = plugin;
    }

    /**
     *
     * @param player {@link Player}
     * @return true if the player currently has a boss bar.
     */
    public boolean hasBossBar(Player player) {
        return bossBars.containsKey(player.getUniqueId());
    }

    /**
     *
     * @param player the {@link Player} whose boss bar you want to get
     * @return the current boss bar or null.
     */
    public BossBar getBossBar(Player player) {
        return bossBars.get(player.getUniqueId());
    }

    private void createBossBars(Player player, String displayText, float progress) {
        if (hasBossBar(player)) return;
        BossBar bossBar = BossBar.bossBar(this.fusion.asComponent(player, displayText), progress, BossBar.Color.RED, BossBar.Overlay.PROGRESS);
        bossBars.put(player.getUniqueId(), bossBar);
        player.showBossBar(bossBar);

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                removeBossBar(player);
            }
        }.runDelayed(600L);

    }

    /**
     * Updates the current boss bar or creates a
     * new one if the player does not have one yet
     * @param player {@link Player} whose boss bar you want to update
     * @param text the message that you want to be displayed by the boss bar
     * @param progress value between 0f and 1f of how much the progress bar should be filled
     */
    public void updateBossBar(Player player, String text, float progress) {
        if (!hasBossBar(player)) {
            createBossBars(player, text, progress);
        } else {
            bossBars.replace(player.getUniqueId(), getBossBar(player).name(this.fusion.asComponent(player, text)).progress(progress));
        }
        player.showBossBar(getBossBar(player));
    }

    /**
     * Removes the players boss bar
     * @param player the {@link Player} whose boss bar you wish to remove
     */
    public void removeBossBar(Player player) {
        if (!hasBossBar(player)) return;
        player.hideBossBar(getBossBar(player));
        bossBars.remove(player.getUniqueId());
    }

    /**
     * Deletes all boss bars.
     */
    public void removeAllBossBars() {

        if (bossBars.isEmpty()) return;

        for (Map.Entry<UUID, BossBar> entry : bossBars.entrySet()) {
            Player player = plugin.getServer().getPlayer(entry.getKey());
            assert player != null;
            player.hideBossBar(entry.getValue());
        }
        bossBars.clear();
    }
}
