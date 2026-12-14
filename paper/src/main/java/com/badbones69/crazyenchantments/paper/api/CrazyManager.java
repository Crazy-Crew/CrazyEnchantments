package com.badbones69.crazyenchantments.paper.api;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.builders.types.MenuManager;
import com.badbones69.crazyenchantments.paper.api.builders.types.blacksmith.BlackSmithManager;
import com.badbones69.crazyenchantments.paper.api.builders.types.gkitz.KitsManager;
import com.badbones69.crazyenchantments.paper.api.economy.CurrencyAPI;
import com.badbones69.crazyenchantments.paper.api.economy.vault.VaultSupport;
import com.badbones69.crazyenchantments.paper.api.enums.CEnchantments;
import com.badbones69.crazyenchantments.paper.api.enums.Dust;
import com.badbones69.crazyenchantments.paper.api.enums.Scrolls;
import com.badbones69.crazyenchantments.paper.api.utils.BowUtils;
import com.badbones69.crazyenchantments.paper.api.utils.DyeUtils;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.badbones69.crazyenchantments.paper.api.managers.AllyManager;
import com.badbones69.crazyenchantments.paper.api.managers.ArmorEnchantmentManager;
import com.badbones69.crazyenchantments.paper.api.managers.BowEnchantmentManager;
import com.badbones69.crazyenchantments.paper.api.managers.ShopManager;
import com.badbones69.crazyenchantments.paper.api.managers.WingsManager;
import com.badbones69.crazyenchantments.paper.api.objects.CEBook;
import com.badbones69.crazyenchantments.paper.api.objects.CEPlayer;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.Category;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GkitCoolDown;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.badbones69.crazyenchantments.paper.api.utils.AttributeUtils;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import com.badbones69.crazyenchantments.paper.api.utils.WingsUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.badbones69.crazyenchantments.paper.controllers.settings.ProtectionCrystalSettings;
import com.ryderbelserion.crazyenchantments.common.utils.ConfigUtils;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.folia.FoliaScheduler;
import com.ryderbelserion.fusion.paper.builders.folia.Scheduler;
import io.papermc.paper.persistence.PersistentDataContainerView;
import org.bukkit.Material;
import org.bukkit.Server;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.permissions.PermissionAttachmentInfo;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class CrazyManager {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    private final FusionPaper fusion = this.platform.getFusion();

    private final Server server = this.plugin.getServer();

    // Arrays.
    private final Map<Dust, ItemBuilder> dusts = new HashMap<>();
    private final Map<String, GKitz> gkitz = new HashMap<>();
    private final Map<UUID, CEPlayer> players = new HashMap<>();
    private final List<Material> blockList = new ArrayList<>();
    private final Map<Material, Double> headMap = new HashMap<>();

    private int rageMaxLevel;
    private boolean gkitzToggle;
    private boolean useUnsafeEnchantments;
    private boolean breakRageOnDamage;
    private boolean useRageBossBar;

    private double rageIncrement;
    private boolean maxEnchantmentCheck;
    private boolean checkVanillaLimit;

    private boolean dropBlocksBlast;
    private boolean dropBlocksVeinMiner;
    private int defaultLimit;
    private int defaultBaseLimit;
    private boolean useEnchantmentLimiter;
    private boolean useConfigLimits;

    private int CESuccessOverride;
    private int CEFailureOverride;

    private ProtectionCrystalSettings protectionCrystalSettings;
    private ArmorEnchantmentManager armorEnchantmentManager;
    private BowEnchantmentManager bowEnchantmentManager;
    private VaultSupport vaultSupport;
    private WingsManager wingsManager;
    private CurrencyAPI currencyAPI;
    private AllyManager allyManager;
    private ShopManager shopManager;
    private BowUtils bowUtils;

    /**
     * Loads everything for the Crazy Enchantments plugin.
     * Do not use unless needed.
     */
    public void load() {
        this.protectionCrystalSettings = new ProtectionCrystalSettings();

        BlackSmithManager.load();
        KitsManager.load();

        MenuManager.load();

        this.currencyAPI = new CurrencyAPI();
        this.shopManager = new ShopManager();
        this.armorEnchantmentManager = new ArmorEnchantmentManager();
        this.bowEnchantmentManager = new BowEnchantmentManager();
        this.wingsManager = new WingsManager();
        this.allyManager = new AllyManager();

        this.bowUtils = new BowUtils();

        final CommentedConfigurationNode config = Files.CONFIG.getConfiguration();
        final CommentedConfigurationNode gkit = Files.GKITZ.getConfiguration();
        final CommentedConfigurationNode enchants = Files.ENCHANTMENTS.getConfiguration();

        final CommentedConfigurationNode blocks = Files.BLOCKLIST.getConfiguration();
        final CommentedConfigurationNode heads = Files.HEADMAP.getConfiguration();

        this.currencyAPI.loadCurrency();

        this.blockList.clear();
        this.headMap.clear();
        this.gkitz.clear();

        // Check if we should patch player health.
        final boolean isPatchingHealth = config.node("Settings", "Reset-Players-Max-Health").getBoolean(true);

        for (final Player player : this.server.getOnlinePlayers()) {
            loadCEPlayer(player);

            if (isPatchingHealth) {
                AttributeUtils.setHealth(player, 0);
            }

            new FoliaScheduler(this.plugin, Scheduler.global_scheduler, TimeUnit.MINUTES) {
                @Override
                public void run() {
                    backupCEPlayer(player);
                }
            }.runAtFixedRate(5, 5);
        }

        // Invalidate cached enchants.
        CEnchantments.invalidateCachedEnchants();

        StringUtils.getStringList(blocks.node("Block-List")).forEach(id -> {
            try {
                this.blockList.add(new ItemBuilder().setMaterial(id).getMaterial());
            } catch (final Exception ignored) {}
        });

        if (heads.hasChild("HeadOdds")) {
            final CommentedConfigurationNode section = heads.node("HeadOdds");

            section.childrenMap().forEach((object, child) -> {
                final double amount = child.node(object).getDouble(0.0);

                this.headMap.put(new ItemBuilder().setMaterial(object.toString()).getMaterial(), amount);
            });
        }

        Scrolls.getWhiteScrollProtectionName();

        this.useUnsafeEnchantments = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.UnSafe-Enchantments").getBoolean(true);
        this.maxEnchantmentCheck = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.MaxAmountOfEnchantmentsToggle").getBoolean(true);
        this.useConfigLimits = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Limit.Check-Perms").getBoolean(false);
        this.defaultLimit = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Limit.Default-Limit").getInt(0);
        this.defaultBaseLimit = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Limit.Default-Base-Limit").getInt(0);
        this.useEnchantmentLimiter = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Limit.Enable-SlotCrystal").getBoolean(true);
        this.checkVanillaLimit = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.IncludeVanillaEnchantments").getBoolean(false);
        this.gkitzToggle = !config.hasChild("Settings", "GKitz", "Enabled") || ConfigUtils.getNode(config, "Settings.GKitz.Enabled").getBoolean(true);
        this.rageMaxLevel = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.MaxRageLevel").getInt(4);
        this.breakRageOnDamage = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Break-Rage-On-Damage").getBoolean(true);
        this.useRageBossBar = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Rage-Boss-Bar").getBoolean(false);
        this.rageIncrement = ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Rage-Increase").getDouble(0.1);
        setDropBlocksBlast(ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Drop-Blocks-For-Blast").getBoolean(true));
        setDropBlocksVeinMiner(ConfigUtils.getNode(config, "Settings.EnchantmentOptions.Drop-Blocks-For-VeinMiner").getBoolean(true));

        this.CEFailureOverride = ConfigUtils.getNode(config, "Settings.CEFailureOverride").getInt(-1);
        this.CESuccessOverride = ConfigUtils.getNode(config, "Settings.CESuccessOverride").getInt(-1);

        for (CEnchantments cEnchantment : CEnchantments.values()) {
            final String name = cEnchantment.getName();

            if (!enchants.hasChild("Enchantments", name)) {
                continue;
            }

            final CEnchantment enchantment = new CEnchantment(name);

            final CommentedConfigurationNode section = enchants.node("Enchantments", name);

            final String displayName = section.node("Name").getString("");
            final boolean isEnabled = section.node("Enabled").getBoolean(true);
            final int maxPower = section.node("MaxPower").getInt(1);

            final String infoName = section.node("Info", "Name").getString("");
            final List<String> infoDescription = StringUtils.getStringList(section.node("Info", "Description"));

            final List<String> categories = StringUtils.getStringList(section.node("Categories"));

            final String sound = section.node("Sound").getString("");

            final List<String> conflicts = StringUtils.getStringList(section.node("Conflicts"));

            final int increase = cEnchantment.getChanceIncrease();
            final int chance = cEnchantment.getChance();

            enchantment.setCustomName(displayName)
                    .setActivated(isEnabled)
                    .setMaxLevel(maxPower)
                    .setInfoName(infoName)
                    .setInfoDescription(infoDescription)
                    .setCategories(categories)
                    .setChance(chance)
                    .setChanceIncrease(increase)
                    .setSound(sound)
                    .setConflicts(conflicts);

            if (section.hasChild("Enchantment-Type")) {
                enchantment.setEnchantmentType(Methods.getFromName(section.node("Enchantment-Type").getString("")));
            }

            if (cEnchantment.hasChanceSystem()) {
                final CommentedConfigurationNode chanceSystem = section.node("Chance-System");

                if (chanceSystem != null) {
                    if (chanceSystem.hasChild("Base")) {
                        enchantment.setChance(chanceSystem.node("Base").getInt(chance));
                    } else {
                        enchantment.setChance(chance);
                    }

                    if (chanceSystem.hasChild("Increase")) {
                        enchantment.setChanceIncrease(chanceSystem.node("Increase").getInt(increase));
                    } else {
                        enchantment.setChanceIncrease(increase);
                    }
                }
            }

            enchantment.registerEnchantment();
        }

        if (this.gkitzToggle) {
            if (!gkit.hasChild("GKitz")) {
                this.fusion.log(Level.warn, "The gkitz section cannot be found in gkitz.yml, It's possible the file is badly formatted!");
            } else {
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
                    final String time = child.node("Time").getString("");
                    final boolean isAutoEquip = child.node("Auto-Equip").getBoolean(false);

                    itemStacks.addAll(getInfoGKit(StringUtils.getStringList(child.node("Fake-Items"))));

                    this.gkitz.put(id.toString(), new GKitz(
                            id.toString(),
                            displaySlot,
                            time,
                            itemStack,
                            itemStacks,
                            commands,
                            items,
                            isAutoEquip
                    ));
                });
            }
        }

        // Load all scroll types.
        Scrolls.loadScrolls();
        // Load all dust types.
        loadDust();

        // Loads the protection crystals.
        this.protectionCrystalSettings.loadProtectionCrystal();

        // Loads the shop manager.
        this.shopManager.load();

        // Loads the settings for wings enchantment.
        this.wingsManager.load();

        // Loads the settings for the bow enchantments.
        this.bowEnchantmentManager.load();

        // Loads the settings for the armor enchantments.
        this.armorEnchantmentManager.load();

        // Loads the settings for the ally enchantments.
        this.allyManager.load();

        // Starts the wings task.
        WingsUtils.startWings();
    }

    public void loadDust() {
        final CommentedConfigurationNode configuration = Files.CONFIG.getConfiguration();

        this.dusts.clear();

        for (final Dust dust : Dust.values()) {
            addDust(configuration, dust);
        }
    }

    public ItemBuilder getDust(final Dust dust) {
        return this.dusts.get(dust);
    }

    public void addDust(final CommentedConfigurationNode configuration, final Dust dust) {
        final CommentedConfigurationNode section = configuration.node("Settings", "Dust", dust.getConfigName());

        final ItemBuilder itemBuilder = new ItemBuilder();

        itemBuilder.setName(section.node("Name").getString("The name option is missing from the dust section for %s".formatted(dust.getConfigName())));
        itemBuilder.lore(StringUtils.getStringList(section.node("Lore")));

        itemBuilder.setItemModel(
                section.node("Model", "Namespace").getString(""),
                section.node("Model", "Key").getString("")
        );

        itemBuilder.setMaterial(section.node("Item").getString("GLOWSTONE_DUST"));

        this.dusts.put(dust, itemBuilder);
    }

    /**
     * Only needs used when the player joins the server.
     * This plugin does it automatically, so there is no need to use it unless you have to.
     * @param player The player you wish to load.
     */
    public void loadCEPlayer(Player player) {
        final CommentedConfigurationNode data = Files.DATA.getConfiguration();
        final UUID uuid = player.getUniqueId();
        final String asString = uuid.toString();

        final Map<String, GkitCoolDown> cooldowns = new HashMap<>();

        final CommentedConfigurationNode section = data.node(asString, "GKitz");

        for (final GKitz kit : getGKitz()) {
            final CommentedConfigurationNode gkitz = section.node("GKitz");

            final String kitName = kit.getName();

            if (!gkitz.hasChild(kitName)) {
                continue;
            }

            final CommentedConfigurationNode type = gkitz.node(kitName);

            final Calendar calendar = Calendar.getInstance();

            calendar.setTimeInMillis(type.getLong());

            cooldowns.put(kitName.toLowerCase(), new GkitCoolDown(kit, calendar));
        }

        addCEPlayer(uuid, new CEPlayer(player.getName(), uuid, cooldowns));
    }

    /**
     * Only needs used when the player leaves the server.
     * This plugin removes the player automatically, so don't use this method unless needed for some reason.
     * @param player Player you wish to remove.
     */
    public void unloadCEPlayer(Player player) {
        final CommentedConfigurationNode data = Files.DATA.getConfiguration();

        final String playerName = player.getName();
        final UUID uuid = player.getUniqueId();

        final CommentedConfigurationNode section = data.node(uuid.toString(), "GKitz");

        getCEPlayer(uuid).ifPresent(cePlayer -> {
            for (final GkitCoolDown cooldown : cePlayer.getCoolDowns()) {
                final String kitName = cooldown.getGKitz().getName();

                try {
                    section.node(kitName).set(cooldown.getCoolDown().getTimeInMillis());
                } catch (final SerializationException exception) {
                    this.fusion.log(true, Level.error, "Failed to set cooldown for the kit %s for player %s", kitName, playerName);
                }
            }

            Files.DATA.save();

            removeCEPlayer(uuid);
        });
    }

    /**
     * This backup all the players data stored by this plugin.
     * @param player The player you wish to back up.
     */
    public void backupCEPlayer(Player player) {
        getCEPlayer(player).ifPresent(this::backupCEPlayer);
    }

    /**
     * This backup all the players data stored by this plugin.
     * @param cePlayer The player you wish to back up.
     */
    private void backupCEPlayer(CEPlayer cePlayer) {
        final CommentedConfigurationNode data = Files.DATA.getConfiguration();

        final String uuid = cePlayer.getUuid().toString();
        final String playerName = cePlayer.getPlayerName();
        final CommentedConfigurationNode section = data.node(uuid, "GKitz");

        for (final GkitCoolDown cooldown : cePlayer.getCoolDowns()) {
            final String kitName = cooldown.getGKitz().getName();

            try {
                section.node(kitName).set(cooldown.getCoolDown().getTimeInMillis());
            } catch (final SerializationException exception) {
                this.fusion.log(true, Level.error, "Failed to set cooldown for the kit %s for player %s", kitName, playerName);
            }
        }

        Files.DATA.save();
    }

    public boolean checkVanillaLimit() {
        return this.checkVanillaLimit;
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
    public GKitz getGKitFromName(String kitName) {
        return this.gkitz.getOrDefault(kitName, null);
    }

    /**
     * Get all loaded gkitz.
     * @return All the loaded gkitz.
     */
    public List<GKitz> getGKitz() {
        return this.gkitz.values().stream().toList();
    }

    /**
     * This converts a normal Player into a CEPlayer that is loaded.
     * @param player The player you want to get as a CEPlayer.
     * @return The player but as a CEPlayer. Will return null if not found.
     */
    public Optional<CEPlayer> getCEPlayer(Player player) {
        return getCEPlayer(player.getUniqueId());
    }

    public Optional<CEPlayer> getCEPlayer(UUID uuid) {
        return Optional.ofNullable(this.players.get(uuid));
    }

    /**
     * This gets all the CEPlayer's that are loaded.
     * @return All CEPlayer's that are loading and in a list.
     */
    public List<CEPlayer> getCEPlayers() {
        return this.players.values().stream().toList();
    }
    
    public CEBook getRandomEnchantmentBook(@NonNull final Category category) {
        try {
            final List<CEnchantment> enchantments = category.getEnabledEnchantments();

            final CEnchantment enchantment = enchantments.get(ThreadLocalRandom.current().nextInt(enchantments.size()));

            return new CEBook(enchantment, randomLevel(enchantment, category), 1, category);
        } catch (final Exception exception) {
            this.fusion.log(true, Level.error,
                    "The category %s has no enchantments. Please add enchantments to the category in the Enchantments.yml. " +
                            "If you do not wish to have the category feel free to delete it from the Config.yml.", category.getName());

            return null;
        }
    }

    /**
     *
     * @param itemStack The {@link ItemStack} of the item to change.
     * @param amount The amount to change the stored limiter by.
     * @return The altered {@link ItemStack}.
     */
    public ItemStack changeEnchantmentLimiter(@NotNull final ItemStack itemStack, final int amount) {
        final PersistentDataContainerView view = itemStack.getPersistentDataContainer();

        final int newAmount = view.getOrDefault(DataKeys.limit_reducer.getNamespacedKey(), PersistentDataType.INTEGER, 0) + amount;

        itemStack.editPersistentDataContainer(container -> {
            if (newAmount <= 0) {
                container.remove(DataKeys.limit_reducer.getNamespacedKey());

                return;
            }

            container.set(DataKeys.limit_reducer.getNamespacedKey(), PersistentDataType.INTEGER, newAmount);
        });

        return itemStack;
    }

    /**
     *
     * @param item The {@link ItemStack} to check.
     * @return The limit set on the item by slot crystals.
     */
    public int getEnchantmentLimiter(@NotNull ItemStack item) {
        if (!useEnchantmentLimiter) return 0;

        return item.getPersistentDataContainer().getOrDefault(DataKeys.limit_reducer.getNamespacedKey(), PersistentDataType.INTEGER, 0);
    }

    /**
     * Force an update of a players armor potion effects.
     * @param player The player you are updating the effects of.
     */
    public void updatePlayerEffects(Player player) { // TODO Remove this method.
        if (player == null) return;
        Set<CEnchantments> allEnchantPotionEffects = getEnchantmentPotions().keySet();

        for (ItemStack armor : player.getEquipment().getArmorContents()) {
            Map<CEnchantment, Integer> enchantments = this.bookSettings.getEnchantments(armor);

            for (CEnchantments ench : allEnchantPotionEffects) {
                if (!enchantments.containsKey(ench.getEnchantment())) continue;
                Map<PotionEffectType, Integer> effects = getUpdatedEffects(player, armor, new ItemStack(Material.AIR), ench);
                checkPotions(effects, player);
            }
        }
    }

    public void checkPotions(Map<PotionEffectType, Integer> effects, Player player) { //TODO Remove this Method
        for (Map.Entry<PotionEffectType, Integer> type : effects.entrySet()) {
            int value = type.getValue();
            PotionEffectType key = type.getKey();

            player.removePotionEffect(key);
            if (value == 0) continue; //TODO check usage with new addition of infinity.
            PotionEffect potionEffect = new PotionEffect(key, PotionEffect.INFINITE_DURATION, value);
            player.addPotionEffect(potionEffect);
        }
    }

    /**
     * @param player The player you are adding it to.
     * @param includedItem Include an item.
     * @param excludedItem Exclude an item.
     * @param enchantment The enchantment you want the max level effects from.
     * @return The list of all the max potion effects based on all the armor on the player.
     */
    public Map<PotionEffectType, Integer> getUpdatedEffects(Player player, ItemStack includedItem, ItemStack excludedItem, CEnchantments enchantment) { //TODO Remove this method.
        Map<PotionEffectType, Integer> effects = new HashMap<>();
        List<ItemStack> items = new ArrayList<>(Arrays.asList(player.getEquipment().getArmorContents()));

        if (includedItem == null) includedItem = new ItemStack(Material.AIR);

        if (excludedItem == null) excludedItem = new ItemStack(Material.AIR);

        if (excludedItem.isSimilar(includedItem)) excludedItem = new ItemStack(Material.AIR);

        items.add(includedItem);
        Map<CEnchantments, HashMap<PotionEffectType, Integer>> armorEffects = getEnchantmentPotions();

        for (ItemStack armor : items) {
            if (armor == null || armor.isSimilar(excludedItem)) continue;
            Map<CEnchantment, Integer> ench = this.bookSettings.getEnchantments(armor);
            for (Entry<CEnchantments, HashMap<PotionEffectType, Integer>> enchantments : armorEffects.entrySet()) {
                if (!ench.containsKey(enchantments.getKey().getEnchantment())) continue;
                int level = ench.get(enchantments.getKey().getEnchantment());
                if (!this.useUnsafeEnchantments && level > enchantments.getKey().getEnchantment().getMaxLevel()) level = enchantments.getKey().getEnchantment().getMaxLevel();

                for (PotionEffectType type : enchantments.getValue().keySet()) {
                    if (effects.containsKey(type)) {
                        int updated = effects.get(type);

                        if (updated < (level + enchantments.getValue().get(type))) effects.put(type, level + enchantments.getValue().get(type));
                    } else {
                        effects.put(type, level + enchantments.getValue().get(type));
                    }
                }
            }
        }

        for (PotionEffectType type : armorEffects.get(enchantment).keySet()) {
            if (!effects.containsKey(type)) effects.put(type, 0); // -1 is now Infinity.
        }

        return effects;
    }

    /**
     *
     * @return All the effects for each enchantment that needs it.
     */
    public Map<CEnchantments, HashMap<PotionEffectType, Integer>> getEnchantmentPotions() {
        Map<CEnchantments, HashMap<PotionEffectType, Integer>> enchants = new HashMap<>();

        enchants.put(CEnchantments.GLOWING, new HashMap<>());
        enchants.get(CEnchantments.GLOWING).put(PotionEffectType.NIGHT_VISION, -1);

        enchants.put(CEnchantments.MERMAID, new HashMap<>());
        enchants.get(CEnchantments.MERMAID).put(PotionEffectType.WATER_BREATHING, -1);

        enchants.put(CEnchantments.BURNSHIELD, new HashMap<>());
        enchants.get(CEnchantments.BURNSHIELD).put(PotionEffectType.FIRE_RESISTANCE, -1);

        enchants.put(CEnchantments.DRUNK, new HashMap<>());
        enchants.get(CEnchantments.DRUNK).put(PotionEffectType.STRENGTH, -1);
        enchants.get(CEnchantments.DRUNK).put(PotionEffectType.MINING_FATIGUE, -1);
        enchants.get(CEnchantments.DRUNK).put(PotionEffectType.SLOWNESS, -1);

        enchants.put(CEnchantments.HULK, new HashMap<>());
        enchants.get(CEnchantments.HULK).put(PotionEffectType.STRENGTH, -1);
        enchants.get(CEnchantments.HULK).put(PotionEffectType.RESISTANCE, -1);
        enchants.get(CEnchantments.HULK).put(PotionEffectType.SLOWNESS, -1);

        enchants.put(CEnchantments.VALOR, new HashMap<>());
        enchants.get(CEnchantments.VALOR).put(PotionEffectType.RESISTANCE, -1);

        enchants.put(CEnchantments.OVERLOAD, new HashMap<>());
        enchants.get(CEnchantments.OVERLOAD).put(PotionEffectType.HEALTH_BOOST, -1);

        enchants.put(CEnchantments.NINJA, new HashMap<>());
        enchants.get(CEnchantments.NINJA).put(PotionEffectType.HEALTH_BOOST, -1);
        enchants.get(CEnchantments.NINJA).put(PotionEffectType.SPEED, -1);

        enchants.put(CEnchantments.INSOMNIA, new HashMap<>());
        enchants.get(CEnchantments.INSOMNIA).put(PotionEffectType.NAUSEA, -1);
        enchants.get(CEnchantments.INSOMNIA).put(PotionEffectType.MINING_FATIGUE, -1);
        enchants.get(CEnchantments.INSOMNIA).put(PotionEffectType.SLOWNESS, -1);

        enchants.put(CEnchantments.ANTIGRAVITY, new HashMap<>());
        enchants.get(CEnchantments.ANTIGRAVITY).put(PotionEffectType.JUMP_BOOST, 1);

        enchants.put(CEnchantments.GEARS, new HashMap<>());
        enchants.get(CEnchantments.GEARS).put(PotionEffectType.SPEED, -1);

        enchants.put(CEnchantments.SPRINGS, new HashMap<>());
        enchants.get(CEnchantments.SPRINGS).put(PotionEffectType.JUMP_BOOST, -1);

        enchants.put(CEnchantments.CYBORG, new HashMap<>());
        enchants.get(CEnchantments.CYBORG).put(PotionEffectType.SPEED, -1);
        enchants.get(CEnchantments.CYBORG).put(PotionEffectType.STRENGTH, 0);
        enchants.get(CEnchantments.CYBORG).put(PotionEffectType.JUMP_BOOST, -1);

        return enchants;
    }

    /**
     *
     * @return true if the plugin uses limits listed in config.yml.
     */
    public boolean useConfigLimit() {
        return useConfigLimits;
    }

    /**
     * Get a players max amount of enchantments.
     * @param player The player you are checking.
     * @return The max amount of enchantments a player can have on an item.
     */
    public int getPlayerMaxEnchantments(Player player) {
        int limit = this.defaultLimit;

        if (this.useConfigLimits) return limit;

        for (PermissionAttachmentInfo Permission : player.getEffectivePermissions()) {
            String perm = Permission.getPermission().toLowerCase();

            if (perm.startsWith("crazyenchantments.limit.")) {
                perm = perm.replace("crazyenchantments.limit.", "");

                if (NumberUtils.isInt(perm) && limit < Integer.parseInt(perm)) limit = Integer.parseInt(perm);
            }
        }

        return limit;
    }

    /**
     * Based on config options, returns the base amount of enchants that the player can have on an.
     * @param player The {@link Player} to check.
     * @return The base amount of enchants the player can add to items.
     */
    public int getPlayerBaseEnchantments(@NotNull Player player) {
        int limit = defaultBaseLimit;

        if (useConfigLimits) return limit;

        for (PermissionAttachmentInfo Permission : player.getEffectivePermissions()) {
            String perm = Permission.getPermission().toLowerCase();

            if (perm.startsWith("crazyenchantments.base-limit.")) {
                perm = perm.replace("crazyenchantments.base-limit.", "");

                if (NumberUtils.isInt(perm) && limit < Integer.parseInt(perm)) limit = Integer.parseInt(perm);
            }
        }

        return limit;
    }

    /**
     * Checks if the player can add more enchants to the current item based on set limits.
     * @param player The {@link Player} that has the item.
     * @param item The {@link ItemStack} that they want to add the enchant to.
     * @return True if they are able to add more enchants.
     */
    public boolean canAddEnchantment(@NotNull Player player, @NotNull ItemStack item) {
        //todo() update permissions
        if (!this.maxEnchantmentCheck || player.hasPermission("crazyenchantments.bypass.limit")) return true;

        return this.bookSettings.getEnchantmentAmount(item, this.checkVanillaLimit) <
                Math.min(getPlayerBaseEnchantments(player) - getEnchantmentLimiter(item), getPlayerMaxEnchantments(player));
    }

    /**
     * Checks if the player can add more enchants to the current item based on set limits without the enchant limiter.
     * @param player The {@link Player} that has the item.
     * @param cEnchantments The amount of crazy enchants on the item.
     * @param vanillaEnchantments The amount of vanilla enchantments on the item.
     * @return True if they are able to add more enchants.
     */
    public boolean canAddEnchantment(@NotNull Player player, int cEnchantments, int vanillaEnchantments) {
        if (!this.maxEnchantmentCheck || player.hasPermission("crazyenchantments.bypass.limit")) return true;

        int enchantAmount = cEnchantments;
        if (this.checkVanillaLimit) enchantAmount += vanillaEnchantments;

        return enchantAmount < getPlayerMaxEnchantments(player);
    }

    public int randomLevel(CEnchantment enchantment, Category category) {
        int enchantmentMax = enchantment.getMaxLevel(); // Max set by the enchantment.
        int randomLevel = 1 + new Random().nextInt(enchantmentMax);

        if (category.useMaxLevel()) {
            if (randomLevel > category.getMaxLevel()) randomLevel = 1 + new Random().nextInt(category.getMaxLevel());

            if (randomLevel < category.getMinLevel()) randomLevel = category.getMinLevel();

            if (randomLevel > enchantmentMax) randomLevel = enchantmentMax;
        }

        return randomLevel;
    }

    /**
     * @return The head multiplier map for decapitation and headless.
     */
    public Map<Material, Double> getDecapitationHeadMap() {
        return this.headMap;
    }

    /**
     * @return The block list for blast.
     */
    public List<Material> getBlastBlockList() {
        return this.blockList;
    }

    /**
     * @return If the blast enchantment drops blocks.
     */
    public boolean isDropBlocksBlast() {
        return this.dropBlocksBlast;
    }

    /**
     * @return If the vein-miner enchantment drops blocks.
     */
    public boolean isDropBlocksVeinMiner() {
        return this.dropBlocksVeinMiner;
    }

    /**
     * @param dropBlocksBlast If the blast enchantment drops blocks.
     */
    public void setDropBlocksBlast(boolean dropBlocksBlast) {
        this.dropBlocksBlast = dropBlocksBlast;
    }

    /**
     * @param dropBlocksVeinMiner If the vein-miner enchantment drops blocks.
     */
    public void setDropBlocksVeinMiner(boolean dropBlocksVeinMiner) {
        this.dropBlocksVeinMiner = dropBlocksVeinMiner;
    }

    /**
     * @return The max rage stack level.
     */
    public int getRageMaxLevel() {
        return this.rageMaxLevel;
    }

    /**
     * Check if players lose their current rage stack on damage.
     * @return True if they do and false if not.
     */
    public boolean isBreakRageOnDamageOn() {
        return this.breakRageOnDamage;
    }

    /**
     * @return True if a boss bar will be used to display rage notifications.
     */
    public boolean useRageBossBar() {
        return this.useRageBossBar;
    }

    public double getRageIncrement() {
        return this.rageIncrement;
    }

    private void addCEPlayer(UUID uuid, CEPlayer player) {
        this.players.put(uuid, player);
    }

    private void removeCEPlayer(UUID uuid) {
        this.players.remove(uuid);
    }

    private List<ItemStack> getInfoGKit(List<String> itemStrings) {
        List<ItemStack> items = new ArrayList<>();

        for (String itemString : itemStrings) {
            // This is used to convert old v1.7- gkit files to use newer way.
            itemString = getNewItemString(itemString);

            ItemBuilder itemBuilder = ItemBuilder.convertString(itemString);
            List<String> customEnchantments = new ArrayList<>();
            HashMap<Enchantment, Integer> enchantments = new HashMap<>();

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

            items.add(itemBuilder.addKey(DataKeys.random_number.getNamespacedKey(), String.valueOf(Methods.getRandomNumber(0, Integer.MAX_VALUE))).build());
            // This is done so items do not stack if there are multiple of the same.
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

    public int pickLevel(int min, int max) {
        return min + new Random().nextInt((max + 1) - min);
    }

    /** Gets the success override from the config. Default -1 means no override should be used */
    public int getCESuccessOverride() { return CESuccessOverride; }

    /** Gets the failure override from the config. Default -1 means no override should be used */
    public int getCEFailureOverride() { return CEFailureOverride; }

    public ProtectionCrystalSettings getProtectionCrystalSettings() {
        return this.protectionCrystalSettings;
    }

    public VaultSupport getVaultSupport() {
        return this.vaultSupport;
    }

    public void setVaultSupport(@NonNull final VaultSupport vaultSupport) {
        this.vaultSupport = vaultSupport;
        this.vaultSupport.loadVault();
    }

    public CurrencyAPI getCurrencyAPI() {
        return this.currencyAPI;
    }

    public ArmorEnchantmentManager getArmorEnchantmentManager() {
        return this.armorEnchantmentManager;
    }

    public BowEnchantmentManager getBowEnchantmentManager() {
        return this.bowEnchantmentManager;
    }

    public WingsManager getWingsManager() {
        return this.wingsManager;
    }

    public AllyManager getAllyManager() {
        return this.allyManager;
    }

    public ShopManager getShopManager() {
        return this.shopManager;
    }

    public BowUtils getBowUtils() {
        return this.bowUtils;
    }
}
