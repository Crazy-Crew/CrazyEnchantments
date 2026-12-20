package com.badbones69.crazyenchantments.paper.listeners;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.enums.Dust;
import com.badbones69.crazyenchantments.paper.api.utils.DyeUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DustData;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.EnchantedBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.google.gson.Gson;
import com.ryderbelserion.crazyenchantments.common.utils.RandomUtils;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

public class DustControlListener implements Listener {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final FusionPaper fusion = this.platform.getFusion();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    private void setBookLore(Player player, ItemStack item, int percent, String rate, CEnchantment enchantment, EnchantedBook data) {
        if (rate.equalsIgnoreCase("Success")) {
            data.setSuccessChance(percent);
        } else {
            data.setDestroyChance(percent);
        }

        final List<Component> lines = new ArrayList<>();

        final Map<String, String> placeholders = new HashMap<>();

        final String success = String.valueOf(data.getSuccessChance());
        final String failure = String.valueOf(data.getDestroyChance());

        placeholders.put("%success_rate%", success);
        placeholders.put("%destroy_rate%", failure);
        placeholders.put("%description%", StringUtils.toString(enchantment.getInfoDescription()));

        final List<String> info = enchantment.getInfoDescription();

        for (final String line : StringUtils.getStringList(Files.CONFIG.getConfiguration().node("Settings", "EnchantmentBookLore"))) {
            if (line.isEmpty()) {
                lines.add(Component.text(line));

                continue;
            }

            if (line.contains("%description%")) {
                lines.addAll(info.stream().map(id -> this.fusion.asComponent(player, id, placeholders)).toList());

                continue;
            }

            lines.add(this.fusion.asComponent(player, line, placeholders));
        }

        item.editPersistentDataContainer(container -> container.set(DataKeys.stored_enchantments.getNamespacedKey(), PersistentDataType.STRING, Methods.getGson().toJson(data)));

        item.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(lines).build());
    }

    @EventHandler(ignoreCancelled = true)
    public void onInventoryClick(InventoryClickEvent event) { // dust use
        if (event.getCurrentItem() == null) return;

        Player player = (Player) event.getWhoClicked();

        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        ItemStack book = event.getCurrentItem();
        ItemStack dust = event.getCursor();

        if (book.getAmount() > 1) return;

        final PersistentDataContainerView container = dust.getPersistentDataContainer();
        final PersistentDataContainerView bookContainer = book.getPersistentDataContainer();

        final Gson gson = Methods.getGson();

        final DustData dustData = gson.fromJson(container.get(DataKeys.dust.getNamespacedKey(), PersistentDataType.STRING), DustData.class);
        final EnchantedBook bookData = gson.fromJson(bookContainer.get(DataKeys.stored_enchantments.getNamespacedKey(), PersistentDataType.STRING), EnchantedBook.class); //Once Books have PDC

        if (bookData == null || dustData == null) return;

        boolean toggle = false;

        CEnchantment enchantment = null;

        for (CEnchantment en : this.bookSettings.getRegisteredEnchantments()) {
            if (en.getName().equalsIgnoreCase(bookData.getName())) {
                enchantment = en;
                toggle = true;
                break;
            }
        }

        if (!toggle) return;

        final String configName = dustData.getConfigName();

        if (configName.equalsIgnoreCase(Dust.SUCCESS_DUST.getConfigName())) {
            int percent = dustData.getChance();

            if (Methods.hasArgument("%success_rate%", StringUtils.getStringList(config.node("Settings", "EnchantmentBookLore")))) {
                int total = bookData.getSuccessChance();

                if (total >= 100) return;

                if (player.getGameMode() == GameMode.CREATIVE && dust.getAmount() > 1) {
                    Messages.need_to_unstack_item.sendMessage(player);

                    return;
                }

                percent += total;

                percent = Math.clamp(percent, 0, 100);

                event.setCancelled(true);

                setBookLore(player, book, percent, "Success", enchantment, bookData);

                player.setItemOnCursor(Methods.removeItem(dust));
            }

            return;
        }

        if (configName.equalsIgnoreCase(Dust.DESTROY_DUST.getConfigName())) {
            int percent = dustData.getChance();

            if (Methods.hasArgument("%destroy_rate%", StringUtils.getStringList(config.node("Settings", "EnchantmentBookLore")))) {
                int total = bookData.getDestroyChance();

                if (total <= 0) return;

                if (player.getGameMode() == GameMode.CREATIVE && dust.getAmount() > 1) {
                    Messages.need_to_unstack_item.sendMessage(player);

                    return;
                }

                percent = total - percent;

                percent = Math.clamp(percent, 0, 100);

                event.setCancelled(true);

                setBookLore(player, book, percent, "Destroy", enchantment, bookData);

                player.setItemOnCursor(Methods.removeItem(dust));
            }
        }
    }

    @EventHandler
    public void openDust(PlayerInteractEvent event) {
        Player player = event.getPlayer();

        if (event.getAction() != Action.RIGHT_CLICK_AIR && event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        if (openAnyHandDust(player, event, true)) return;

        openAnyHandDust(player, event, false);
    }

    private boolean openAnyHandDust(final Player player, final PlayerInteractEvent event, final boolean mainHand) {
        final PlayerInventory inventory = player.getInventory();

        final ItemStack item = mainHand ? inventory.getItemInMainHand() : inventory.getItemInOffHand();

        if (item.isEmpty()) return false;

        final DustData data = Methods.getGson().fromJson(item.getPersistentDataContainer().get(DataKeys.dust.getNamespacedKey(), PersistentDataType.STRING), DustData.class);

        if (data == null) return false;

        if (data.getConfigName().equals(Dust.SUCCESS_DUST.getConfigName())) {
            event.setCancelled(true);
        } else if (data.getConfigName().equals(Dust.DESTROY_DUST.getConfigName())) {
            event.setCancelled(true);
        } else if (data.getConfigName().equals(Dust.MYSTERY_DUST.getConfigName())) {
            event.setCancelled(true);

            if (Methods.isInventoryFull(player)) {
                Messages.inventory_full.sendMessage(player);

                return true;
            }

            if (mainHand) {
                inventory.setItemInMainHand(Methods.removeItem(item));
            } else {
                inventory.setItemInOffHand(Methods.removeItem(item));
            }

            ItemStack item2 = pickDust().getDust(player, RandomUtils.pickRandomNumber(data.getChance() + 1, 1), 1);

            inventory.addItem(item2);

            player.playSound(player.getLocation(), Sound.BLOCK_LAVA_POP, 1, 1);

            final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

            if (config.node("Settings", "Dust", "MysteryDust", "Firework", "Toggle").getBoolean(true)) {
                Methods.fireWork(player.getLocation().add(0, 1, 0), DyeUtils.color(config.node("Settings", "Dust", "MysteryDust", "Firework", "Colors").getString("Black, Gray, Lime")));
            }
        }

        return true;
    }

    private Dust pickDust() {
        List<Dust> dusts = new ArrayList<>();

        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        if (config.node("Settings", "Dust", "MysteryDust", "Dust-Toggle", "Success").getBoolean(true)) dusts.add(Dust.SUCCESS_DUST);

        if (config.node("Settings", "Dust", "MysteryDust", "Dust-Toggle", "Destroy").getBoolean(true)) dusts.add(Dust.DESTROY_DUST);

        if (config.node("Settings", "Dust", "MysteryDust", "Dust-Toggle", "Failed").getBoolean(true)) dusts.add(Dust.FAILED_DUST);

        return dusts.get(new Random().nextInt(dusts.size()));
    }
}