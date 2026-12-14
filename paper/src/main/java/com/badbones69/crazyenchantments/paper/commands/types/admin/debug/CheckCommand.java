package com.badbones69.crazyenchantments.paper.commands.types.admin.debug;

import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.badbones69.crazyenchantments.paper.commands.BaseEnchantCommand;
import dev.triumphteam.cmd.bukkit.annotation.Permission;
import dev.triumphteam.cmd.core.annotations.Command;
import dev.triumphteam.cmd.core.annotations.Suggestion;
import dev.triumphteam.cmd.core.annotations.Syntax;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionDefault;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class CheckCommand extends BaseEnchantCommand {

    @Command(value = "check", alias = "checkenchants")
    @Permission(value = "crazyenchantments.check", def = PermissionDefault.OP)
    @Syntax("/crazyenchantments check [player]")
    public void execute(final CommandSender sender, @Suggestion("players") final Player player) {
        final List<ItemStack> equipment = Arrays.stream(player.getEquipment().getArmorContents()).filter(Objects::nonNull)
                .filter(ItemStack::isEmpty)
                .filter(item -> item.getPersistentDataContainer().has(DataKeys.enchantments.getNamespacedKey()))
                .toList();

        if (equipment.isEmpty()) {
            sender.sendRichMessage(Messages.armor_equipment_empty.getMessage(player, Map.of("%player%", player.getName())));

            return;
        }

        equipment.forEach(item -> {
            final StringBuilder builder = new StringBuilder();

            final String main = Messages.main_update_enchants.getMessage(player, Map.of(
                    "%item%", item.getType().toString()
            ));

            this.bookSettings.getEnchantments(item).forEach((enchantment, level) -> {
                final Map<String, String> placeholders = new HashMap<>();

                placeholders.put("%enchant%", enchantment.getName());
                placeholders.put("%level%", String.valueOf(level));

                builder.append(Messages.base_update_enchants.getMessage(player, placeholders));
            });

            sender.sendMessage(this.fusion.replacePlaceholders(main, Map.of("%itemEnchants%", builder.toString())));
        });
    }
}