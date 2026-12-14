package com.badbones69.crazyenchantments.paper.api.enums;

import com.badbones69.crazyenchantments.paper.Methods;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.ryderbelserion.crazyenchantments.common.utils.ComponentUtils;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public enum Scrolls {
    
    BLACK_SCROLL("Black-Scroll", "BlackScroll", Arrays.asList("b", "black", "blackscroll")),
    WHITE_SCROLL("White-Scroll", "WhiteScroll", Arrays.asList("w", "white", "whitescroll")),
    TRANSMOG_SCROLL("Transmog-Scroll", "TransmogScroll", Arrays.asList("t", "transmog", "transmogscroll"));

    private static final FusionPaper fusion = (FusionPaper) FusionProvider.api();

    private static final Map<Scrolls, ItemBuilder> itemBuilderScrolls = new HashMap<>();
    private final String name;
    private final String configName;
    private final List<String> knownNames;
    
    Scrolls(String name, String configName, List<String> knowNames) {
        this.name = name;
        this.knownNames = knowNames;
        this.configName = configName;
    }
    
    public static void loadScrolls() {
        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        final CommentedConfigurationNode section = config.node("Settings");

        itemBuilderScrolls.clear();

        for (Scrolls scroll : values()) {
            final String name = scroll.getConfigName();

            final CommentedConfigurationNode index = section.node(name);

            final ItemBuilder builder = new ItemBuilder()
                    .setName(index.node("Name").getString("<red>Error getting name for %s".formatted(name)))
                    .lore(StringUtils.getStringList(index.node("Item-Lore")))
                    .setItemModel(index.node("Model", "Namespace").getString(""), index.node("Model", "Key").getString(""))
                    .setMaterial(index.node("Item").getString("BOOK"))
                    .setGlow(index.node("Glowing").getBoolean(false));

            itemBuilderScrolls.put(scroll, builder);
        }
    }
    
    public static Scrolls getFromName(String nameString) {
        for (Scrolls scroll : Scrolls.values()) {
            if (scroll.getKnownNames().contains(nameString.toLowerCase())) return scroll;
        }

        return null;
    }
    
    public String getName() {
        return this.name;
    }
    
    public List<String> getKnownNames() {
        return this.knownNames;
    }

    /**
     *
     * @return The name that is stored on the item, and defines that the item is in fact a Scroll.
     */
    public String getConfigName() {
        return this.configName;
    }

    private static final NamespacedKey scroll = DataKeys.scroll.getNamespacedKey();

    public static Scrolls getFromPDC(final ItemStack item) {
        final PersistentDataContainerView data = item.getPersistentDataContainer();

        if (!data.has(scroll)) return null;

        return getFromName(data.get(scroll, PersistentDataType.STRING));
    }

    public ItemStack getScroll(final Audience player) {
        final ItemStack item = itemBuilderScrolls.get(this).build(player);

        item.editPersistentDataContainer(container -> container.set(scroll, PersistentDataType.STRING, this.configName));

        return item;
    }

    public ItemStack getScroll(final Audience player, final int amount) {
        final ItemStack item = itemBuilderScrolls.get(this).setAmount(amount).build(player);

        item.editPersistentDataContainer(container -> container.set(scroll, PersistentDataType.STRING, this.configName));

        return item;
    }

    private static final NamespacedKey whiteScrollProtectionKey = DataKeys.white_scroll_protection.getNamespacedKey();

    public static String getWhiteScrollProtectionName() {
        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        return config.node("Settings", "WhiteScroll", "ProtectedName").getString("<aqua><bold>PROTECTED");
    }

    public static boolean hasWhiteScrollProtection(@NotNull final ItemStack item) {
        return hasWhiteScrollProtection(item.getPersistentDataContainer());
    }

    public static boolean hasWhiteScrollProtection(@NotNull final PersistentDataContainerView data) {
        return data.has(whiteScrollProtectionKey);
    }

    public static ItemStack addWhiteScrollProtection(@NotNull final ItemStack item) {
        final String protectionName = getWhiteScrollProtectionName();

        if (protectionName.isEmpty()) {
            item.editPersistentDataContainer(container -> container.set(whiteScrollProtectionKey, PersistentDataType.BOOLEAN, true));

            return item;
        }

        final List<Component> lines = new ArrayList<>(Methods.getLore(item));

        lines.add(fusion.asComponent(protectionName));

        item.editPersistentDataContainer(container -> container.set(whiteScrollProtectionKey, PersistentDataType.BOOLEAN, true));

        item.setData(DataComponentTypes.LORE, ItemLore.lore().lines(lines).build());

        return item;
    }

    public static ItemStack removeWhiteScrollProtection(@NotNull final ItemStack item) {
        if (item.getPersistentDataContainer().has(whiteScrollProtectionKey, PersistentDataType.BOOLEAN)) {
            item.editPersistentDataContainer(container -> container.remove(whiteScrollProtectionKey));
        }

        final List<Component> lines = new ArrayList<>(Methods.getLore(item));

        if (lines.isEmpty()) {
            return item;
        }

        lines.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(fusion.asComponent(getWhiteScrollProtectionName()))));

        item.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(lines).build());

        return item;
    }
}