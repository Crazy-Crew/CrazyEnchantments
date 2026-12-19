package com.badbones69.crazyenchantments.paper.api;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.adapters.PaperSenderAdapter;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.badbones69.crazyenchantments.paper.api.economy.Currency;
import com.badbones69.crazyenchantments.paper.api.enums.ShopOption;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.objects.CEOption;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GkitCoolDown;
import com.badbones69.crazyenchantments.paper.api.utils.DyeUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.badbones69.crazyenchantments.paper.support.placeholders.PlaceholderAPISupport;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.support.SupportUtils;
import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.utils.ConfigUtils;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.core.registry.mods.ModSupport;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.files.enums.FileType;
import com.ryderbelserion.fusion.paper.FusionPaper;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Stream;

public class CrazyPlatform extends CrazyEnchantmentsPlugin<Component, Audience, FusionPaper> {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final Server server = this.plugin.getServer();

    private EnchantmentBookSettings bookSettings;
    private PaperSenderAdapter senderAdapter;
    private SupportUtils support;

    public CrazyPlatform(@NonNull final FusionPaper fusion, @NonNull final Path path) {
        super(fusion, path);
    }

    private final Map<String, CEOption> shopOptions = new HashMap<>();
    private final Map<String, GKitz> gkitz = new HashMap<>();

    private CrazyItems crazyItems;
    private boolean gkitzToggle;

    @Override
    public void init() {
        super.init();

        for (final Files key : Files.values()) {
            key.load();
        }

        this.senderAdapter = new PaperSenderAdapter();

        loadMessages();

        this.support = new SupportUtils();
        this.support.init();

        this.bookSettings = new EnchantmentBookSettings();
        this.bookSettings.load();

        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        loadShopOptions(config); // load shop options
        loadKits(config); // load kits

        this.crazyItems = new CrazyItems();
        this.crazyItems.init();

        loadExamples();

        if (this.fusion.isModReady(ModSupport.placeholder_api)) {
            new PlaceholderAPISupport().register();
        }
    }

    @Override
    public void reload() {
        super.reload();

        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();

        loadShopOptions(config); // load shop options
        loadKits(config); // load kits

        loadExamples();
    }

    @Override
    public @NonNull final PaperSenderAdapter getSenderAdapter() {
        return this.senderAdapter;
    }

    @Override
    public GkitCoolDown mapCooldown(final long timestamp) {
        return new GkitCoolDown(timestamp);
    }

    @Override
    public GKitz mapKit(final String name) {
        return this.gkitz.getOrDefault(name, null);
    }

    public void loadExamples() {
        final Path examples = this.path.resolve("examples");

        if (java.nio.file.Files.exists(examples)) {
            try (final Stream<Path> values = java.nio.file.Files.walk(examples)) {
                values.sorted(Comparator.reverseOrder()).forEach(path -> { // sorted in reverse order, to ensure the directories are empty first.
                    try {
                        this.fusion.log(Level.info, "Successfully deleted path %s, re-generating the examples later.", path);

                        java.nio.file.Files.delete(path);
                    } catch (final IOException exception) {
                        this.fusion.log(true, Level.error, "Failed to delete %s in loop.", exception, path);
                    }
                });
            } catch (final Exception exception) {
                this.fusion.log(true, Level.error, "Failed to delete %s.", exception, examples);
            }
        }

        try {
            java.nio.file.Files.createDirectory(examples);
        } catch (final IOException exception) {
            this.fusion.log(true, Level.error, "Failed to create directory %s.", exception, examples);
        }

        List.of(
                "config.yml",
                "Enchantment-Types.yml",
                "Enchantments.yml",
                "GKitz.yml",
                "HeadMap.yml",
                "Messages.yml",
                "Tinker.yml"
        ).forEach(file -> this.fileManager.extractFile(file, examples.resolve(file)));

        this.fileManager.extractFolder("blocks", FileType.YAML, examples.resolve("blocks"));
    }

    public void loadKits(final CommentedConfigurationNode config) {
        final CommentedConfigurationNode gkit = Files.GKITZ.getConfiguration();

        this.gkitzToggle = !config.hasChild("Settings", "GKitz", "Enabled") || ConfigUtils.getNode(config, "Settings.GKitz.Enabled").getBoolean(true);

        this.gkitz.clear();

        if (!this.gkitzToggle) {
            return;
        }

        if (!gkit.hasChild("GKitz")) {
            this.fusion.log(Level.warn, "The gkitz section cannot be found in gkitz.yml, It's possible the file is badly formatted!");

            return;
        }

        final CommentedConfigurationNode gkitz = gkit.node("GKitz");

        gkitz.childrenMap().forEach((id, child) -> {
            final CommentedConfigurationNode display = child.node("Display");

            final int displaySlot = display.node("Slot").getInt(-1);
            final String displayItem = display.node("Item").getString(DyeUtils.getRandomPaneColor().getName());

            final List<String> displayLore = StringUtils.getStringList(display.node("Lore"));
            final String displayName = display.node("Name").getString("<red>Error fetching name for %s".formatted(id));

            final String displayNamespace = display.node("Display", "Model", "Namespace").getString("");
            final String displayKey = display.node("Display", "Model", "Key").getString("");

            final boolean isGlowing = display.node("Glowing").getBoolean(false);

            final ItemStack itemStack = new ItemBuilder().setMaterial(displayItem)
                    .setName(displayName)
                    .lore(displayLore)
                    .setGlow(isGlowing)
                    .setItemModel(displayNamespace, displayKey)
                    .addKey(DataKeys.gkit_type.getNamespacedKey(), id.toString()).build();

            final List<String> commands = StringUtils.getStringList(child.node("Commands"));
            final List<String> items = StringUtils.getStringList(child.node("Items"));
            final List<ItemStack> itemStacks = getInfoGKit(items);
            final String cooldownFormat = child.node("Cooldown-Format").getString("%day%d, %hour%h, %minute%m, %second%s");
            final String time = child.node("Cooldown").getString("");
            final boolean isAutoEquip = child.node("Auto-Equip").getBoolean(false);

            itemStacks.addAll(getInfoGKit(StringUtils.getStringList(child.node("Fake-Items"))));

            this.gkitz.put(id.toString(), new GKitz(
                    id.toString(),
                    displaySlot,
                    displayLore,
                    cooldownFormat,
                    time,
                    itemStack,
                    itemStacks,
                    commands,
                    items,
                    isAutoEquip
            ));
        });
    }

    public void loadShopOptions(final CommentedConfigurationNode config) {
        //this.shopOptions.clear();

        final CommentedConfigurationNode section = config.node("Settings");

        if (section == null) {
            this.fusion.log(Level.warn, "Failed to find the Settings configuration section in config.yml");

            return;
        }

        for (final ShopOption option : ShopOption.values()) {
            final String path = option.getPath();

            CommentedConfigurationNode itemNode = section.node(path);

            if (itemNode == null) {
                this.fusion.log(Level.warn, "Failed to find %s in the config.yml", path);

                continue;
            }

            if (option == ShopOption.SUCCESS_DUST || option == ShopOption.DESTROY_DUST) {
                final CommentedConfigurationNode dust = section.node("Dust", path);

                if (dust != null) {
                    itemNode = dust;
                }
            }

            final CommentedConfigurationNode costNode = section.node("Costs", path);

            addShopOption(option, itemNode, costNode, option.getNamePath(), option.getLorePath());
        }
    }

    public void addShopOption(final ShopOption shopOption, final CommentedConfigurationNode itemNode, final CommentedConfigurationNode costNode, final String namePath, final String lorePath) {
        try {
            final CEOption option = new CEOption(
                    new ItemBuilder().setMaterial(itemNode.node("Item").getString("CHEST")).setName(itemNode.node(namePath).getString(shopOption.getDefaultName()))
                            .lore(StringUtils.getStringList(itemNode.node(lorePath), shopOption.getDefaultLore()))
                            .setPlayerName(itemNode.node("Player").getString(""))
                            .setGlow(itemNode.node("Glowing").getBoolean(false)),
                    itemNode.node("Slot").getInt(-1)-1,
                    itemNode.node("InGUI").getBoolean(true),
                    costNode.node("Cost").getInt(100),
                    Currency.getCurrency(costNode.node("Currency").getString("XP_LEVEL"))
            );

            this.shopOptions.put(shopOption.getPath(), option);
        } catch (final Exception exception) {
            this.fusion.log(true, Level.error, "The option %s has failed to load for reason %s.", shopOption.getPath(), exception.getMessage());
        }
    }

    public @NonNull final Optional<CEOption> getOption(@NonNull final String option) {
        return Optional.of(this.shopOptions.get(option));
    }

    public @NonNull final Map<String, CEOption> getShopOptions() {
        return Collections.unmodifiableMap(this.shopOptions);
    }

    public @NonNull final Optional<Player> getPlayer(@NonNull final String name) {
        return Optional.ofNullable(this.server.getPlayer(name));
    }

    public @NonNull final EnchantmentBookSettings getBookSettings() {
        return this.bookSettings;
    }

    public @NonNull final SupportUtils getSupport() {
        return this.support;
    }

    @Override
    public @NonNull final FusionPaper getFusion() {
        return this.fusion;
    }

    public @NonNull final CrazyItems getCrazyItems() {
        return this.crazyItems;
    }

    /**
     * Check if the gkitz option is enabled.
     * @return True if it is on and false if it is off.
     */
    public boolean isGkitzEnabled() {
        return this.gkitzToggle;
    }

    /**
     * Get a GKit from its name.
     * @param kitName The kit you wish to get.
     * @return The kit as a GKitz object.
     */
    public GKitz getGKitFromName(final String kitName) {
        return this.gkitz.getOrDefault(kitName, null);
    }

    /**
     * Get all loaded gkitz.
     * @return All the loaded gkitz.
     */
    public List<GKitz> getGKitz() {
        return this.gkitz.values().stream().toList();
    }

    private List<ItemStack> getInfoGKit(List<String> itemStrings) {
        final List<ItemStack> items = new ArrayList<>();

        for (String itemString : itemStrings) {
            // This is used to convert old v1.7- gkit files to use newer way.
            itemString = getNewItemString(itemString);

            final ItemBuilder itemBuilder = ItemBuilder.convertString(itemString);

            final List<String> customEnchantments = new ArrayList<>();

            final Map<Enchantment, Integer> enchantments = new HashMap<>();

            for (String option : itemString.split(", ")) {
                try {
                    Optional<Enchantment> enchantment = Methods.getEnchantment(option.split(":")[0]);

                    CEnchantment cEnchantment = this.bookSettings.getEnchantmentFromName(option.split(":")[0]);

                    String level = option.split(":")[1];

                    if (enchantment.isPresent()) {
                        if (level.contains("-")) {
                            customEnchantments.add("<gray>" + option.split(":")[0] + " " + level);
                        } else {
                            enchantments.put(enchantment.get(), Integer.parseInt(level));
                        }
                    } else if (cEnchantment != null) {
                        customEnchantments.add(cEnchantment.getCustomName() + " " + level);
                    }
                } catch (final Exception ignored) {}
            }

            itemBuilder.lore(customEnchantments.stream().toList());

            itemBuilder.setEnchantments(enchantments);

            // This is done so items do not stack if there are multiple of the same.
            items.add(itemBuilder.addKey(DataKeys.random_uuid.getNamespacedKey(), UUID.randomUUID().toString()).build());
        }

        return items;
    }

    public String getNewItemString(String itemString) {
        StringBuilder newItemString = new StringBuilder();

        for (String option : itemString.split(", ")) {
            if (option.toLowerCase().startsWith("enchantments:") || option.toLowerCase().startsWith("customenchantments:")) {
                StringBuilder newOption = new StringBuilder();

                for (String enchantment : option.toLowerCase().replace("customenchantments:", "").replace("enchantments:", "").split(",")) {
                    newOption.append(enchantment).append(", ");
                }

                option = newOption.substring(0, newOption.length() - 2);
            }

            newItemString.append(option).append(", ");
        }

        if (!newItemString.isEmpty()) itemString = newItemString.substring(0, newItemString.length() - 2);

        return itemString;
    }
}