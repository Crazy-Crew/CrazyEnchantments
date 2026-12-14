package com.badbones69.crazyenchantments.paper.controllers.settings;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.economy.Currency;
import com.badbones69.crazyenchantments.paper.api.utils.DyeUtils;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.Enchant;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.EnchantedBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.Category;
import com.badbones69.crazyenchantments.paper.api.objects.LostBook;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.badbones69.crazyenchantments.paper.api.utils.EnchantUtils;
import com.google.common.collect.Lists;
import com.ryderbelserion.crazyenchantments.common.utils.ComponentUtils;
import com.ryderbelserion.crazyenchantments.common.utils.ConfigUtils;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import io.papermc.paper.persistence.PersistentDataContainerView;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.Color;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EnchantmentBookSettings {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final FusionPaper fusion = this.platform.getFusion();

    private final List<CEnchantment> registeredEnchantments = Lists.newArrayList();
    private final List<Category> categories = Lists.newArrayList();
    private ItemBuilder enchantmentBook;

    public void load() {
        this.registeredEnchantments.clear();
        this.categories.clear();

        setEnchantmentBook(new ItemBuilder().setMaterial(ConfigUtils.getNode(Files.CONFIG.getConfiguration(), "Settings.Enchantment-Book-Item").getString("BOOK")));

        populateMaps();
    }

    /**
     * Get a CEnchantment enchantment from the name.
     * @param enchant The name of the enchantment.
     * @return The enchantment as a CEnchantment but if not found will be null.
     */
    public CEnchantment getEnchantmentFromName(@NotNull final String enchant) {
        CEnchantment value = null;

        for (final CEnchantment enchantment : getRegisteredEnchantments()) {
            if (enchantment.getName().equalsIgnoreCase(enchant)) {
                value = enchantment;

                break;
            }
        }

        return value;
    }

    /**
     * Register a new enchantment into the plugin.
     * @param enchantment The enchantment you wish to register.
     */
    public void registerEnchantment(CEnchantment enchantment) {
        getRegisteredEnchantments().add(enchantment);
    }

    /**
     * Unregister an enchantment that is registered into plugin.
     * @param enchantment The enchantment you wish to unregister.
     */
    public void unregisterEnchantment(CEnchantment enchantment) {
        getRegisteredEnchantments().remove(enchantment);
    }

    public void addEnchantment(final ItemStack item, final CEnchantment enchantment, final int level) {
        final Map<CEnchantment, Integer> enchantments = new HashMap<>();

        enchantments.put(enchantment, level);

        addEnchantments(item, enchantments);
    }

    /**
     * @param itemStack The meta you want to add the enchantment to.
     * @param enchantments The enchantments to be added.
     */
    public void addEnchantments(final ItemStack itemStack, final Map<CEnchantment, Integer> enchantments) {
        final Map<CEnchantment, Integer> currentEnchantments = getEnchantments(itemStack);

        removeEnchantments(itemStack, enchantments.keySet().stream().filter(currentEnchantments::containsKey).toList());

        final String data = itemStack.getPersistentDataContainer().get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING);
        final Enchant enchantData = data != null ? Methods.getGson().fromJson(data, Enchant.class) : new Enchant(new HashMap<>());

        final List<Component> lines = new ArrayList<>();

        for (final Map.Entry<CEnchantment, Integer> entries : enchantments.entrySet()) {
            final CEnchantment enchantment = entries.getKey();
            final int level = entries.getValue();

            final String line = "%s %s".formatted(enchantment.getCustomName(), NumberUtils.convertLevelString(level));

            lines.add(this.fusion.asComponent(line));

            for (final Map.Entry<CEnchantment, Integer> index  : enchantments.entrySet()) {
                enchantData.addEnchantment(index.getKey().getName(), index.getValue());
            }
        }

        if (itemStack.hasData(DataComponentTypes.LORE)) {
            final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);

            if (itemLore != null) {
                lines.addAll(itemLore.lines());
            }
        }

        itemStack.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(lines).build());

        itemStack.editPersistentDataContainer(container -> container.set(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING, Methods.getGson().toJson(enchantData)));
    }

    /**
     *
     * @return True if unsafe enchantments are enabled.
     */
    public boolean useUnsafeEnchantments() {
        return Files.CONFIG.getConfiguration().node("Settings", "EnchantmentOptions", "UnSafe-Enchantments").getBoolean(true);
    }

    /**
     * This method converts an ItemStack into a CEBook.
     * @param book The ItemStack you are converting.
     * @return If the book is a CEBook it will return the CEBook object and if not it will return null.
     */
    @Nullable
    public CEBook getCEBook(final ItemStack book) {
        final PersistentDataContainerView view = book.getPersistentDataContainer();

        if (!view.has(DataKeys.stored_enchantments.getNamespacedKey())) return null;

        EnchantedBook data = Methods.getGson().fromJson(view.get(DataKeys.stored_enchantments.getNamespacedKey(), PersistentDataType.STRING), EnchantedBook.class);

        CEnchantment enchantment = null;

        for (final CEnchantment enchant : getRegisteredEnchantments()) {
            if (enchant.getName().equalsIgnoreCase(data.getName())) {
                enchantment = enchant;

                break;
            }
        }

        return new CEBook(enchantment, data.getLevel(), book.getAmount()).setSuccessRate(data.getSuccessChance()).setDestroyRate(data.getDestroyChance());
    }

    /**
     * Get a new book that has been scrambled.
     * @param book The old book.
     * @return A new scrambled book.
     */
    @Nullable
    public ItemStack getNewScrambledBook(final Audience player, final ItemStack book) {
        final PersistentDataContainerView view = book.getPersistentDataContainer();

        final EnchantedBook data = Methods.getGson().fromJson(view.get(DataKeys.stored_enchantments.getNamespacedKey(), PersistentDataType.STRING), EnchantedBook.class);

        CEnchantment enchantment = null;

        int bookLevel = 0;

        for (final CEnchantment enchantment1 : getRegisteredEnchantments()) {
            if (!enchantment1.getName().equalsIgnoreCase(data.getName())) continue;

            enchantment = enchantment1;

            bookLevel = data.getLevel();
        }

        if (enchantment == null) return null;

        return new CEBook(enchantment, bookLevel, EnchantUtils.getHighestEnchantmentCategory(enchantment)).buildBook(player);
    }

    /**
     * Check if an itemstack is an enchantment book.
     * @param book The item you are checking.
     * @return True if it is and false if not.
     */
    public boolean isEnchantmentBook(final ItemStack book) {
        if (book == null) return false;

        final PersistentDataContainerView view = book.getPersistentDataContainer();

        if (!view.has(DataKeys.stored_enchantments.getNamespacedKey())) return false;

        final String dataString = view.get(DataKeys.stored_enchantments.getNamespacedKey(), PersistentDataType.STRING);
        final EnchantedBook data = Methods.getGson().fromJson(dataString, EnchantedBook.class);

        for (final CEnchantment enchantment : getRegisteredEnchantments()) {
            if (enchantment.getName().equalsIgnoreCase(data.getName())) return true;
        }

        return false;
    }

    /**
     *
     * @return A list of all active enchantments.
     */
    @NotNull
    public List<CEnchantment> getRegisteredEnchantments() {
        return this.registeredEnchantments;
    }

    /**
     *
     * @return itemBuilder for an enchanted book.
     */
    public ItemBuilder getNormalBook() {
        return new ItemBuilder(this.enchantmentBook);
    }

    /**
     * @return the itemstack of the enchantment book.
     */
    @NotNull
    public ItemStack getEnchantmentBookItem(final Audience player) {
        return new ItemBuilder(this.enchantmentBook).build(player);
    }

    /**
     *
     * @param enchantmentBook The book data to use for the itemBuilder.
     */
    public void setEnchantmentBook(@NotNull ItemBuilder enchantmentBook) {
        this.enchantmentBook = enchantmentBook;
    }

    /**
     * Note: If the enchantment is not active it will not be added to the Map.
     * @param item Item you want to get the enchantments from.
     * @return A Map of all enchantments and their levels on the item.
     */
    @NotNull
    public Map<CEnchantment, Integer> getEnchantments(@Nullable final ItemStack item) {
        return getEnchantments(item, false);
    }

    /**
     * Note: If the enchantment is not active it will not be added to the Map.
     * @param item Item you want to get the enchantments from.
     * @param fetchAll Fetches all enchants regardless if enabled or not
     * @return A Map of all enchantments and their levels on the item.
     */
    @NotNull
    public Map<CEnchantment, Integer> getEnchantments(@Nullable final ItemStack item, final boolean fetchAll) {
        if (item == null) {
            return Collections.emptyMap();
        }

        final PersistentDataContainerView view = item.getPersistentDataContainer();

        final Map<CEnchantment, Integer> enchantments = new HashMap<>();

        final String data = view.get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING);

        if (data == null) {
            return Collections.emptyMap();
        }

        final Enchant enchants = Methods.getGson().fromJson(data, Enchant.class);

        if (enchants.isEmpty()) {
            return Collections.emptyMap();
        }

        for (final CEnchantment enchantment : getRegisteredEnchantments()) {
            final String name = enchantment.getName();

            if (!fetchAll && !enchantment.isActivated()) { // if fetch all is false, and the enchant is not activated. continue
                continue;
            }

            if (enchants.hasEnchantment(name)) {
                enchantments.put(enchantment, enchants.getLevel(name));
            }
        }

        return enchantments;
    }

    public List<CEnchantment> getEnchantmentsOnItem(final ItemStack item) {
        return new ArrayList<>(getEnchantments(item).keySet());
    }

    /**
     *
     * @param item to check.
     * @return Amount of enchantments on the item.
     */
    public int getEnchantmentAmount(@NotNull ItemStack item, boolean includeVanillaEnchantments) {
        int amount = getEnchantments(item).size();

        if (includeVanillaEnchantments && item.hasData(DataComponentTypes.ENCHANTMENTS)) {
            amount += item.getEnchantments().size();
        }

        return amount;
    }

    /**
     * Get all the categories that can be used.
     * @return List of all the categories.
     */
    @NotNull
    public List<Category> getCategories() {
        return this.categories;
    }

    /**
     * Loads in all config options.
     */
    public void populateMaps() {
        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        final CommentedConfigurationNode section = config.node("Categories");

        if (section == null) {
            this.fusion.log(Level.warn, "The categories section cannot be found in config.yml, It's possible the file is badly formatted!");

            return;
        }

        section.childrenMap().forEach((id, category) -> {
            final LostBook lostBook = new LostBook(
                    category.node("LostBook", "Slot").getInt(-1),
                    category.node("LostBook", "InGUI").getBoolean(false),
                    new ItemBuilder()
                            .setMaterial(category.node("LostBook", "Item").getString("BOOK"))
                            .setItemModel(category.node("LostBook", "Model", "Namespace")
                                    .getString(""), category.node("LostBook", "Model", "Key")
                                    .getString(""))
                            .setPlayerName(category.node("LostBook", "Player").getString(""))
                            .setName(category.node("LostBook", "Name").getString("<red>Error getting name for LostBook."))
                            .lore(StringUtils.getStringList(category.node("LostBook", "Lore")))
                            .setGlow(category.node("LostBook", "Glowing").getBoolean(true)),
                    category.node("LostBook", "Cost").getInt(100),
                    Currency.getCurrency(category.node("LostBook", "Currency").getString("XP_TOTAL")),
                    category.node("LostBook", "FireworkToggle").getBoolean(false),
                    getColors(category.node("LostBook", "FireworkColors").getString("Red, White, Blue")),
                    category.node("LostBook", "Sound-Toggle").getBoolean(false),
                    category.node("LostBook", "Sound").getString("BLOCK_ANVIL_PLACE")
            );

            final Category item = new Category(
                    id.toString(),
                    category.node("Slot").getInt(-1),
                    category.node("InGUI").getBoolean(true),
                    new ItemBuilder()
                            .setName(category.node("Name").getString("<red>Error getting name for %s".formatted(id)))
                            .setMaterial(category.node("Item").getString(DyeUtils.getRandomPaneColor().getName()))
                            .setItemModel(category.node("Model", "Namespace").getString(""), category.node("Model", "Key").getString(""))
                            .setPlayerName(category.node("Player").getString(""))
                            .lore(StringUtils.getStringList(category.node("Lore")))
                            .setGlow(category.node("Glowing").getBoolean(false)),
                    category.node("Cost").getInt(100),
                    Currency.getCurrency(category.node("Currency").getString("XP_TOTAL")),
                    category.node("Rarity").getInt(),
                    lostBook,
                    category.node("EnchOptions", "SuccessPercent", "Max").getInt(-1),
                    category.node("EnchOptions", "SuccessPercent", "Min").getInt(-1),
                    category.node("EnchOptions", "DestroyPercent", "Max").getInt(-1),
                    category.node("EnchOptions", "DestroyPercent", "Min").getInt(-1),
                    category.node("EnchOptions", "MaxLvlToggle").getBoolean(false),
                    category.node("EnchOptions", "LvlRange", "Max").getInt(-1),
                    category.node("EnchOptions", "LvlRange", "Min").getInt(-1)
            );

            this.categories.add(item);
        });
    }

    /**
     * @param name The name of the category you want.
     * @return The category object.
     */
    @Nullable
    public Category getCategory(String name) {
        for (final Category category : this.categories) {
            if (category.getName().equalsIgnoreCase(name)) return category;
        }

        return null;
    }

    private List<Color> getColors(final String index) {
        return DyeUtils.color(index);
    }

    /**
     * @param item Item you are getting the level from.
     * @param enchant The enchantment you want the level from.
     * @return The level the enchantment has.
     */
    public int getLevel(@NotNull final ItemStack item, @NotNull final CEnchantment enchant) {
        final String data = item.getPersistentDataContainer().get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING);

        int level = data == null ? 0 : Methods.getGson().fromJson(data, Enchant.class).getLevel(enchant.getName());

        if (!useUnsafeEnchantments() && level > enchant.getMaxLevel()) level = enchant.getMaxLevel();

        return level;
    }

    /**
     * @param itemStack Item you want to remove the enchantment from.
     * @param enchant Enchantment you want removed.
     * @return Item without the enchantment.
     */
    public @NotNull ItemStack removeEnchantment(@NotNull final ItemStack itemStack, @NotNull final CEnchantment enchant) {
        final PersistentDataContainerView view = itemStack.getPersistentDataContainer();

        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);

        if (itemLore != null) {
            final List<Component> components = new ArrayList<>(itemLore.lines());

            components.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(this.fusion.asComponent(enchant.getCustomName()))));

            itemStack.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(components).build());
        }

        Enchant data;

        if (view.has(DataKeys.enchantments.getNamespacedKey())) {
            data = Methods.getGson().fromJson(view.get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING), Enchant.class);
        } else {
            data = new Enchant(new HashMap<>());
        }

        data.removeEnchantment(enchant.getName());

        if (data.isEmpty() && view.has(DataKeys.enchantments.getNamespacedKey())) {
            itemStack.editPersistentDataContainer(container -> {
                container.remove(DataKeys.enchantments.getNamespacedKey());
            });
        } else {
            itemStack.editPersistentDataContainer(container -> {
                container.set(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING, Methods.getGson().toJson(data));
            });
        }

        return itemStack;
    }

    public void removeEnchantments(@NotNull ItemStack itemStack, @NotNull List<CEnchantment> enchants) {
        final PersistentDataContainerView view = itemStack.getPersistentDataContainer();

        final ItemLore itemLore = itemStack.getData(DataComponentTypes.LORE);

        if (itemLore != null) {
            for (final CEnchantment enchant : enchants) {
                final List<Component> components = new ArrayList<>(itemLore.lines());

                components.removeIf(component -> ComponentUtils.plain(component).contains(ComponentUtils.plain(this.fusion.asComponent(enchant.getCustomName()))));

                itemStack.setData(DataComponentTypes.LORE, ItemLore.lore().addLines(components).build());
            }
        }

        Enchant data;

        if (view.has(DataKeys.enchantments.getNamespacedKey())) {
            data = Methods.getGson().fromJson(view.get(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING), Enchant.class);
        } else {
            data = new Enchant(new HashMap<>());
        }

        enchants.forEach(enchant -> data.removeEnchantment(enchant.getName()));

        if (data.isEmpty() && view.has(DataKeys.enchantments.getNamespacedKey())) {
            itemStack.editPersistentDataContainer(container -> container.remove(DataKeys.enchantments.getNamespacedKey()));
        } else {
            itemStack.editPersistentDataContainer(container -> container.set(DataKeys.enchantments.getNamespacedKey(), PersistentDataType.STRING, Methods.getGson().toJson(data)));
        }
    }
}