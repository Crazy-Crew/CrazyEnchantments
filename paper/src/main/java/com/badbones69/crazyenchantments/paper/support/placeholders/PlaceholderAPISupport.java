package com.badbones69.crazyenchantments.paper.support.placeholders;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.support.placeholders.types.SimplePlaceholder;
import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.storage.StorageHolder;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import java.util.UUID;

public class PlaceholderAPISupport extends PlaceholderExpansion {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyEnchantmentsPlugin platform = this.plugin.getPlatform();

    private final StorageHolder holder = this.platform.getHolder();

    @Override
    public @NotNull final String onPlaceholderRequest(final Player player, @NotNull final String placeholder) {
        if (player == null || placeholder.isEmpty()) return "N/A";

        final UUID uuid = player.getUniqueId();

        return new SimplePlaceholder(uuid).get(placeholder).orElse("N/A");
    }
    
    @Override
    public final boolean persist() {
        return true;
    }

    @Override
    public final boolean canRegister() {
        return true;
    }

    @Override
    public @NotNull final String getIdentifier() {
        return this.plugin.getName().toLowerCase();
    }
    
    @Override
    public @NotNull final String getAuthor() {
        return "ryderbelserion";
    }
    
    @Override
    public @NotNull final String getVersion() {
        return this.plugin.getPluginMeta().getVersion();
    }
}