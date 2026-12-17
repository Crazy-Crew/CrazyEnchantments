package com.badbones69.crazyenchantments.paper.commands.types;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.builders.types.gkitz.KitsMenu;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.paper.FusionPaper;
import dev.triumphteam.cmd.bukkit.annotation.Permission;
import dev.triumphteam.cmd.core.annotations.Command;
import dev.triumphteam.cmd.core.annotations.Suggestion;
import dev.triumphteam.cmd.core.annotations.Syntax;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.permissions.PermissionDefault;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Command(value = "gkitz")
public class KitCommand {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final FusionPaper fusion = FusionProvider.api();

    private final CrazyManager crazyManager = this.plugin.getCrazyManager();

    @Command
    @Permission(value = "crazyenchantments.gkitz", def = PermissionDefault.TRUE)
    @Syntax("/gkitz")
    public void execute(final Player player) {
        if (!this.crazyManager.isGkitzEnabled()) {
            Messages.gkit_not_enabled.sendMessage(player);

            return;
        }

        final CommentedConfigurationNode gkitz = Files.GKITZ.getConfiguration();

        player.openInventory(new KitsMenu(player, gkitz
                .node("Settings", "GUI-Size")
                .getInt(27), gkitz
                .node("Settings", "Inventory-Name")
                .getString("<dark_gray>List of all GKitz")).build().getInventory());
    }

    @Command("reset")
    @Permission(value = "crazyenchantments.gkitz.reset", def = PermissionDefault.OP)
    @Syntax("/gkitz reset <kit> [player]")
    public void reset(final CommandSender sender, @Suggestion("kits") final String kit, final Player player) {
        Optional.ofNullable(this.crazyManager.getGKitFromName(kit)).ifPresentOrElse(gkit -> {
            final String name = gkit.getName();

            this.crazyManager.getCEPlayer(player.getUniqueId()).ifPresent(cePlayer -> {
                cePlayer.removeCooldown(gkit);

                final Map<String, String> placeholders = new HashMap<>();

                placeholders.put("%Player%", player.getName());
                placeholders.put("%Gkit%", name);
                placeholders.put("%Kit%", name);

                Messages.reset_gkit.sendMessage(sender, placeholders);
            });
        }, () -> {
            final Map<String, String> placeholders = new HashMap<>();

            placeholders.put("%Kit%", kit);
            placeholders.put("%Gkit%", kit);

            Messages.not_a_gkit.sendMessage(sender, placeholders);
        });
    }

    @Command("give")
    @Permission(value = "crazyenchantments.gkitz.use", def = PermissionDefault.OP)
    @Syntax("/gkitz give <kit> [player]")
    public void give(final CommandSender sender, @Suggestion("kits") final String kit, @dev.triumphteam.cmd.core.annotations.Optional final Player target) {
        if (!this.crazyManager.isGkitzEnabled()) {
            Messages.gkit_not_enabled.sendMessage(sender);

            return;
        }

        final Player safePlayer = target != null ? target : sender instanceof Player player ? player : null;

        if (safePlayer == null) {
            return;
        }

        final boolean ignoreCooldown = safePlayer.hasPermission("crazyenchantments.gkitz.give");

        Optional.ofNullable(this.crazyManager.getGKitFromName(kit)).ifPresentOrElse(gkit -> {
            final String name = gkit.getName();

            this.crazyManager.getCEPlayer(safePlayer.getUniqueId()).ifPresent(cePlayer -> {
                final Map<String, String> placeholders = new HashMap<>();

                placeholders.put("%Player%", safePlayer.getName());
                placeholders.put("%Gkit%", name);
                placeholders.put("%Kit%", name);

                placeholders.putAll(cePlayer.getCooldown(gkit).getDisplay());

                if (!cePlayer.hasGkitPermission(gkit)) {
                    Messages.no_gkit_permission.sendMessage(sender, placeholders);

                    return;
                }

                if (!cePlayer.isExpired(safePlayer, gkit)) {
                    final Map<String, String> clone = new HashMap<>(placeholders);

                    clone.putAll(cePlayer.getCooldown(gkit).getDisplay());

                    clone.put("%cooldown%", this.fusion.replacePlaceholders(gkit.getCooldownFormat(), clone));

                    Messages.still_in_cooldown.sendMessage(sender, clone);

                    return;
                } else {
                    cePlayer.removeCooldown(gkit); // remove cooldown if present for whatever reason, i.e. if the interval task didn't run yet.
                }

                if (ignoreCooldown) {
                    Messages.given_gkit.sendMessage(sender, placeholders);
                }

                cePlayer.giveGKit(gkit);
                cePlayer.addCooldown(gkit);

                Messages.received_gkit.sendMessage(safePlayer, placeholders);
            });
        }, () -> {
            final Map<String, String> placeholders = new HashMap<>();

            placeholders.put("%Kit%", kit);
            placeholders.put("%Gkit%", kit);

            Messages.not_a_gkit.sendMessage(sender, placeholders);
        });
    }
}