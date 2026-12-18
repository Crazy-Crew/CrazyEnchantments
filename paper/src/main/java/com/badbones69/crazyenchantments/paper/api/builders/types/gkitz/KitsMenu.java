package com.badbones69.crazyenchantments.paper.api.builders.types.gkitz;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.builders.InventoryBuilder;
import com.badbones69.crazyenchantments.paper.api.builders.types.MenuManager;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GkitCoolDown;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class KitsMenu extends InventoryBuilder {

    public KitsMenu(Player player, int size, String title) {
        super(player, size, title);
    }

    @Override
    public InventoryBuilder build() {
        final CommentedConfigurationNode configuration = Files.GKITZ.getConfiguration();
        final Inventory inventory = getInventory();
        final Player player = getPlayer();

        for (final String value : StringUtils.getStringList(configuration.node("Settings", "GUI-Customization"))) {
            int slot = 0;

            for (final String option : value.split(", ")) {
                if (option.contains("Slot:")) {
                    slot = Integer.parseInt(option.replace("Slot:", ""));

                    break;
                }
            }

            slot--;

            inventory.setItem(slot, ItemBuilder.convertString(value).build(player));
        }

        this.crazyManager.getCEPlayer(player).ifPresent(cePlayer -> {
            for (final GKitz kit : this.crazyManager.getGKitz()) {
                final ItemStack displayItem = kit.getDisplayItem().clone();
                final GkitCoolDown cooldown = cePlayer.hasGkitPermission(kit) ? cePlayer.getCooldown(kit) : new GkitCoolDown();

                final List<Component> components = new ArrayList<>();

                final Map<String, String> placeholders = new HashMap<>(cooldown.getDisplay());

                placeholders.put("%cooldown%", this.fusion.replacePlaceholders(kit.getCooldownFormat(), placeholders));

                for (final String line : kit.getLore()) {
                    if (line.isBlank()) {
                        components.add(Component.text(line));

                        continue;
                    }

                    components.add(this.fusion.asComponent(player, line, placeholders));
                }

                displayItem.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(components).build());

                inventory.setItem(kit.getSlot() - 1, displayItem);
            }
        });

        return this;
    }

    public static class KitsListener implements Listener {

        private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

        private final FusionPaper fusion = FusionProvider.api();

        private final CrazyManager crazyManager = this.plugin.getCrazyManager();

        @EventHandler(ignoreCancelled = true)
        public void onPreviewClick(InventoryClickEvent event) {
            if (!(event.getInventory().getHolder(false) instanceof KitsPreviewMenu holder)) return;

            event.setCancelled(true);

            if (event.getClickedInventory() != holder.getInventoryView().getTopInventory()) return;

            final ItemStack currentItem = event.getCurrentItem();

            if (currentItem == null) return;

            if (!currentItem.isSimilar(KitsManager.getBackRight())) return;

            MenuManager.openKitsMenu(holder.getPlayer());
        }

        @EventHandler(ignoreCancelled = true)
        public void onInventoryClick(InventoryClickEvent event) {
            if (!(event.getInventory().getHolder(false) instanceof KitsMenu holder)) return;

            event.setCancelled(true);

            final Player player = holder.getPlayer();

            final ItemStack itemStack = event.getCurrentItem();

            if (itemStack == null || itemStack.isEmpty()) return;

            this.crazyManager.getCEPlayer(player.getUniqueId()).ifPresent(cePlayer -> {
                if (event.getClickedInventory() != holder.getInventoryView().getTopInventory()) return;

                final PersistentDataContainerView container = itemStack.getPersistentDataContainer();

                if (!container.has(DataKeys.gkit_type.getNamespacedKey())) return;

                final String kitName = container.get(DataKeys.gkit_type.getNamespacedKey(), PersistentDataType.STRING);

                if (kitName == null) {
                    return;
                }

                final GKitz kit = this.crazyManager.getGKitFromName(kitName);

                if (kit == null) {
                    //todo() logging

                    return;
                }

                if (event.getAction() == InventoryAction.PICKUP_HALF) {
                    final int amountOfItems = kit.getPreviewItems().size() + 1; // Add 1 to account for the back button.
                    final int slots = Math.min(((amountOfItems / 9) + (amountOfItems % 9 > 0 ? 1 : 0)) * 9, 54);

                    MenuManager.openKitsPreviewMenu(player, slots, kit);

                    return;
                }

                final Map<String, String> placeholders = new HashMap<>();
                final String name = kit.getName();

                placeholders.put("%Kit%", name);

                if (!cePlayer.hasGkitPermission(kit)) {
                    Messages.no_gkit_permission.sendMessage(player, placeholders);

                    return;
                }

                final AbstractCooldown cooldown = cePlayer.getCooldown(kit);

                if (!cooldown.isExpired()) {
                    final Map<String, String> clone = new HashMap<>(placeholders);

                    clone.putAll(cooldown.getDisplay());

                    clone.put("%cooldown%", this.fusion.replacePlaceholders(kit.getCooldownFormat(), clone));

                    Messages.still_in_cooldown.sendMessage(player, clone);

                    return;
                } else {
                    cePlayer.removeCooldown(kit); // remove cooldown if present for whatever reason, i.e. if the interval task didn't run yet.
                }

                cePlayer.giveGKit(kit);
                cePlayer.addCooldown(kit);

                player.updateInventory();

                Messages.received_gkit.sendMessage(player, placeholders);
            });
        }
    }
}