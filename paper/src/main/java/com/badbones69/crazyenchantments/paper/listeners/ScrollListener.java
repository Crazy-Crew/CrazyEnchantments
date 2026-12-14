package com.badbones69.crazyenchantments.paper.listeners;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyItems;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.builders.types.MenuManager;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.badbones69.crazyenchantments.paper.api.enums.Scrolls;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.Enchant;
import com.badbones69.crazyenchantments.paper.api.objects.CEBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.enchants.EnchantmentType;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.badbones69.crazyenchantments.paper.controllers.settings.ProtectionCrystalSettings;
import com.ryderbelserion.crazyenchantments.common.utils.ComponentUtils;
import com.ryderbelserion.crazyenchantments.common.utils.RandomUtils;
import com.ryderbelserion.fusion.api.utils.AdvUtils;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.*;
import java.util.concurrent.ThreadLocalRandom;

public class ScrollListener implements Listener {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final FusionPaper fusion = this.platform.getFusion();

    private final CrazyItems items = this.platform.getCrazyItems();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    @EventHandler(ignoreCancelled = true)
    public void onScrollUse(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;

        final ItemStack item = event.getCurrentItem();
        final ItemStack scroll = event.getCursor();

        if (item == null || item.getType().isAir() || scroll.getType().isAir()) return;

        final InventoryType.SlotType slotType = event.getSlotType();

        if (slotType != InventoryType.SlotType.ARMOR && slotType != InventoryType.SlotType.CONTAINER && slotType != InventoryType.SlotType.QUICKBAR) return;

        final Scrolls type = Scrolls.getFromPDC(scroll);
        if (type == null) return;

        if (scroll.getAmount() > 1) {
            Messages.need_to_unstack_item.sendMessage(player);

            return;
        }

        switch (type.getConfigName()) {
            case "BlackScroll" -> {
                if (Methods.isInventoryFull(player)) return;

                final List<CEnchantment> enchantments = this.bookSettings.getEnchantmentsOnItem(item);
                if (!enchantments.isEmpty()) { // Item has enchantments
                    event.setCancelled(true);
                    player.setItemOnCursor(Methods.removeItem(scroll));

                    if (this.items.isBlackScrollChanceToggle() && !RandomUtils.isChanceLess(this.items.getBlackScrollChance(), 100)) {
                        Messages.black_scroll_unsuccessful.sendMessage(player);

                        return;
                    }

                    final CEnchantment enchantment = enchantments.get(ThreadLocalRandom.current().nextInt(enchantments.size()));

                    player.getInventory().addItem(new CEBook(enchantment, this.bookSettings.getLevel(item, enchantment), 1).buildBook(player));
                    event.setCurrentItem(this.bookSettings.removeEnchantment(item, enchantment));
                }
            }

            case "WhiteScroll" -> {
                if (Scrolls.hasWhiteScrollProtection(item)) return;

                for (EnchantmentType enchantmentType : MenuManager.getEnchantmentTypes()) {
                    if (enchantmentType.getEnchantableMaterials().contains(item.getType())) {
                        event.setCancelled(true);

                        event.setCurrentItem(Scrolls.addWhiteScrollProtection(item));

                        player.setItemOnCursor(Methods.removeItem(scroll));

                        return;
                    }
                }
            }

            case "TransmogScroll" -> {
                if (this.bookSettings.getEnchantments(item).isEmpty()) return;
                if (item.lore() == null) return;

                final ItemStack itemStack = populate(item.clone());

                if (item.isSimilar(itemStack)) {
                    return;
                }

                event.setCancelled(true);

                event.setCurrentItem(itemStack);

                player.setItemOnCursor(Methods.removeItem(scroll));
            }
        }
    }

    @EventHandler()
    public void onScrollClick(PlayerInteractEvent event) {
        final Player player = event.getPlayer();
        final PlayerInventory inventory = player.getInventory();

        if (checkScroll(inventory.getItemInMainHand(), player, event)) return;

        checkScroll(inventory.getItemInOffHand(), player, event);
    }

    private boolean checkScroll(final ItemStack scroll, final Player player, final PlayerInteractEvent event) {
        if (scroll.isEmpty()) return false;

        final PersistentDataContainerView container = scroll.getPersistentDataContainer();

        if (!container.has(DataKeys.scroll.getNamespacedKey())) return false;

        final String data = container.get(DataKeys.scroll.getNamespacedKey(), PersistentDataType.STRING);

        if (data == null) return false;

        if (data.equalsIgnoreCase(Scrolls.BLACK_SCROLL.getConfigName())) {
            event.setCancelled(true);

            Messages.right_click_black_scroll.sendMessage(player);

            return true;
        } else if (data.equalsIgnoreCase(Scrolls.WHITE_SCROLL.getConfigName()) || data.equalsIgnoreCase(Scrolls.TRANSMOG_SCROLL.getConfigName())) {
            event.setCancelled(true);

            return true;
        }

        return false;
    }

    private ItemStack populate(final ItemStack item) {
        final CommentedConfigurationNode configuration = Files.CONFIG.getConfiguration();

        final List<Component> currentLore = Methods.getLore(item);

        final PersistentDataContainerView container = item.getPersistentDataContainer();

        if (!container.has(DataKeys.enchantments.getNamespacedKey())) {
            return item;
        }

        final Enchant data = Methods.getGson().fromJson(container.get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING), Enchant.class);

        if (data == null) {
            return item; // Only order if it has CE_Enchants
        }

        final boolean hasBlankLine = configuration.node("Settings", "TransmogScroll", "Add-Blank-Lines").getBoolean(true);

        final Map<String, CEnchantment> types = new HashMap<>();

        final Map<CEnchantment, Integer> enchantments = new HashMap<>();

        List<String> order = StringUtils.getStringList(configuration.node("Settings", "TransmogScroll", "Lore-Order"), List.of("CE_Enchantments", "Protection", "Normal_Lore"));

        if (order.isEmpty()) {
            order = Arrays.asList("CE_Enchantments", "Protection", "Normal_Lore");
        }

        for (final CEnchantment enchantment : this.bookSettings.getRegisteredEnchantments()) {
            final String name = enchantment.getName();

            if (!data.hasEnchantment(name)) continue;

            final String customName = enchantment.getCustomName();
            final String level = NumberUtils.toRoman(data.getLevel(name));

            enchantments.putIfAbsent(enchantment, "%s %s".formatted(customName, level).length());

            types.putIfAbsent(name, enchantment);
        }

        final List<CEnchantment> list = new ArrayList<>(types.values().stream().toList());

        orderInts(list, enchantments); // Order Enchantments by length.

        final List<Component> enchantLore = list.stream().map(enchant -> {
            final String customName = enchant.getCustomName();
            final String name = enchant.getName();

            final String level = NumberUtils.toRoman(data.getLevel(name));

            return this.fusion.asComponent("%s %s".formatted(customName, level));
        }).toList();

        final List<Component> strippedLore = stripLore(currentLore, list);

        final List<Component> protectionLore = getProtectionLore(currentLore, container);

        final List<Component> lore = new ArrayList<>();

        boolean wasEmpty = true;

        final Component empty = Component.empty();

        for (final String selection : order) {
            switch (selection) {
                case "CE_Enchantments" -> { // fine
                    final boolean isEmpty = enchantLore.isEmpty();

                    if (hasBlankLine && !wasEmpty && !isEmpty) {
                        lore.add(empty);
                    }

                    lore.addAll(enchantLore);

                    wasEmpty = isEmpty;
                }

                case "Protection" -> {
                    final boolean isEmpty = protectionLore.isEmpty();

                    if (hasBlankLine && !wasEmpty && !isEmpty) {
                        lore.add(empty);
                    }

                    lore.addAll(protectionLore);

                    wasEmpty = isEmpty;
                }

                case "Normal_Lore" -> {
                    final boolean isEmpty = strippedLore.isEmpty();

                    if (hasBlankLine && !wasEmpty && !isEmpty) {
                        lore.add(empty);
                    }

                    lore.addAll(strippedLore);

                    wasEmpty = isEmpty;
                }
            }
        }

        populate(item, list);

        item.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(lore).build());

        return item;
    }

    private List<Component> getProtectionLore(final List<Component> currentLore, @NotNull PersistentDataContainerView container) {
        final List<Component> lore = new ArrayList<>();

        final CommentedConfigurationNode configuration = Files.CONFIG.getConfiguration();

        if (Scrolls.hasWhiteScrollProtection(container)) {
            final Component component = this.fusion.asComponent(configuration.node("Settings", "WhiteScroll", "ProtectedName").getString("<aqua><bold>PROTECTED"));

            if (currentLore.stream().anyMatch(index -> ComponentUtils.plain(component).equalsIgnoreCase(ComponentUtils.plain(index)))) {
                return lore;
            }

            lore.add(component);
        }

        if (ProtectionCrystalSettings.isProtected(container)) {
            final Component component = this.fusion.asComponent(configuration.node("Settings", "ProtectionCrystal", "Protected").getString("<gold>Ancient Protection"));

            if (currentLore.stream().anyMatch(index -> ComponentUtils.plain(component).equalsIgnoreCase(ComponentUtils.plain(index)))) {
                return lore;
            }

            lore.add(component);
        }

        return lore;
    }

    private List<Component> stripLore(final List<Component> lore, final List<CEnchantment> enchantments) {
        lore.removeIf(component -> Component.text(ComponentUtils.plain(component).replace(" ", "")).equals(Component.empty())); // remove blank lines

        enchantments.forEach(enchant -> lore.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(this.fusion.asComponent(enchant.getCustomName()))))); // remove ce lore

        lore.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(this.fusion.asComponent(Scrolls.getWhiteScrollProtectionName())))); // remove protection lore

        // remove crystal lore
        lore.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(this.fusion.asComponent(Files.CONFIG.getConfiguration().node("Settings", "ProtectionCrystal", "Protected").getString("<gold>Ancient Protection")))));

        return lore;
    }

    private void populate(final ItemStack item, final List<CEnchantment> enchantments) {
        if (!this.items.isUseSuffix()) {
            return;
        }

        final Component index = Optional.ofNullable(item.getData(DataComponentTypes.ITEM_NAME)).orElse(this.fusion.asComponent("<aqua>%s".formatted(item.getType().toString().replace("-", " ")))); // gets display name

        final int size = this.items.isCountVanillaEnchantments() ? enchantments.size() + item.getEnchantments().size() : enchantments.size(); // gets current enchantment size
        final String amount = String.valueOf(size); // turns into a placeholder

        final Map<String, String> placeholders = new HashMap<>(); // creates hashmap.

        placeholders.putIfAbsent("%Amount%", amount); // adds values
        placeholders.putIfAbsent("%amount%", amount); // adds values

        final Component builtSuffix = this.fusion.asComponent(this.items.getSuffix(), placeholders); // build suffix

        final PersistentDataContainerView container = item.getPersistentDataContainer();
        final DataKeys transmog = DataKeys.transmog_suffix;
        final NamespacedKey key = transmog.getNamespacedKey();

        final String plainSuffix = AdvUtils.fromComponent(builtSuffix).replace("<!italic> ", "");

        if (container.has(key)) {
            final String data = container.get(key, PersistentDataType.STRING); // returns the current suffix

            if (data != null) {
                item.editPersistentDataContainer(op -> op.set(key, PersistentDataType.STRING, plainSuffix)); // add text for pdc to identify it.

                item.setData(DataComponentTypes.ITEM_NAME, this.fusion.asComponent(AdvUtils.fromComponent(index).replace(data, plainSuffix))); //reset
            }

            return;
        }

        item.editPersistentDataContainer(op -> op.set(key, PersistentDataType.STRING, plainSuffix)); // add text for pdc to identify it.

        item.setData(DataComponentTypes.ITEM_NAME, index.append(builtSuffix));
    }

    private void orderInts(List<CEnchantment> list, final Map<CEnchantment, Integer> map) {
        list.sort((a1, a2) -> map.get(a2).compareTo(map.get(a1)));
    }
}