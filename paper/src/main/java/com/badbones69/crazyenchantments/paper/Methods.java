package com.badbones69.crazyenchantments.paper;

import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.builders.types.MenuManager;
import com.badbones69.crazyenchantments.paper.api.economy.Currency;
import com.badbones69.crazyenchantments.paper.api.enums.pdc.DataKeys;
import com.google.common.base.Function;
import com.google.common.base.Functions;
import com.google.common.collect.ImmutableMap;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.badbones69.crazyenchantments.paper.api.objects.enchants.EnchantmentType;
import com.badbones69.crazyenchantments.paper.api.utils.EventUtils;
import com.badbones69.crazyenchantments.paper.api.utils.NumberUtils;
import com.badbones69.crazyenchantments.paper.support.SupportUtils;
import com.google.gson.Gson;
import com.ryderbelserion.crazyenchantments.common.utils.ComponentUtils;
import com.ryderbelserion.crazyenchantments.common.utils.RandomUtils;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.folia.FoliaScheduler;
import com.ryderbelserion.fusion.paper.utils.ItemUtils;
import io.papermc.paper.datacomponent.DataComponentTypes;
import io.papermc.paper.datacomponent.item.ItemLore;
import net.kyori.adventure.text.Component;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.command.CommandSender;
import org.bukkit.craftbukkit.block.CraftBlock;
import org.bukkit.craftbukkit.inventory.CraftItemStack;
import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.FireworkMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.PluginManager;
import org.bukkit.util.Vector;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;

public class Methods {

    private static final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();
    
    private static final Server server = plugin.getServer();

    private static final PluginManager pluginManager = server.getPluginManager();

    private static final CrazyPlatform platform = plugin.getPlatform();

    private static final FusionPaper fusion = platform.getFusion();

    private static final SupportUtils support = platform.getSupport();

    public static EnchantmentType getFromName(String name) {
        for (EnchantmentType enchantmentType : MenuManager.getEnchantmentTypes()) {
            if (enchantmentType.getName().equalsIgnoreCase(name)) return enchantmentType;
        }

        return null;
    }

    public static List<Component> getLore(final ItemStack itemStack) {
        final List<Component> lines = new ArrayList<>();

        if (itemStack.hasData(DataComponentTypes.LORE)) {
            final ItemLore lore = itemStack.getData(DataComponentTypes.LORE);

            if (lore != null) {
                lines.addAll(lore.lines());
            }
        }

        return lines;
    }

    public static Component getName(final ItemStack itemStack) {
        Component component = Component.empty();

        if (itemStack.hasData(DataComponentTypes.ITEM_NAME)) {
            final Component index = itemStack.getData(DataComponentTypes.ITEM_NAME);

            if (index != null) {
                component = index;
            }
        } else if (itemStack.hasData(DataComponentTypes.CUSTOM_NAME)) {
            final Component index = itemStack.getData(DataComponentTypes.CUSTOM_NAME);

            if (index != null) {
                component = index;
            }
        }

        return component;
    }

    public static int getRandomNumber(final String range) {
        final String[] split = range.split("-");

        return getRandomNumber(StringUtils.tryParseInt(split[0]).orElse(1).intValue(), StringUtils.tryParseInt(split[1]).orElse(10).intValue());
    }

    public static int getRandomNumber(final int min, final int max) {
        return ThreadLocalRandom.current().nextInt(Math.max(1, min), max+1);
    }

    public static boolean hasPermission(CommandSender sender, String perm, boolean toggle) {
        if (sender instanceof Player player) {
            return hasPermission(player, perm, toggle);
        } else {
            return true;
        }
    }

    public static boolean hasPermission(Player player, String perm, boolean toggle) {
        if (player.hasPermission("crazyenchantments." + perm) || player.hasPermission("crazyenchantments.admin")) {
            return true;
        } else {
            if (toggle) {
                Messages.no_permission.sendMessage(player);
            }

            return false;
        }
    }

    @NotNull
    public static ItemStack getItemInHand(@NotNull Player player) {
        return player.getInventory().getItemInMainHand();
    }

    public static void setItemInHand(@NotNull Player player, @Nullable ItemStack item) {
        player.getInventory().setItemInMainHand(item);
    }

    @Nullable
    public static Player getPlayer(String name) {
        return server.getPlayer(name);
    }

    public static void removeItem(@NotNull ItemStack item, @NotNull Player player) {
        removeItem(item, player, 1);
    }

    public static void removeItem(@NotNull ItemStack item, @NotNull Player player, int amount) {
        try {
            boolean found = false;

            if (player.getInventory().contains(item)) {
                if (item.getAmount() <= amount) {
                    player.getInventory().removeItem(item);
                    found = true;
                } else {
                    found = true;
                    item.setAmount(item.getAmount() - amount);
                }
            }

            if (!found) {
                ItemStack offHand = player.getEquipment().getItemInOffHand();

                if (offHand.isSimilar(item)) {
                    if ((amount - offHand.getAmount()) >= 0) {
                        player.getEquipment().setItemInOffHand(new ItemStack(Material.AIR, 1));
                    } else {
                        item.setAmount(offHand.getAmount() - amount);
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    @Nullable
    public static ItemStack removeItem(@NotNull ItemStack item) {
        return removeItem(item, 1);
    }

    @Nullable
    public static ItemStack removeItem(@NotNull ItemStack item, int amount) {
        ItemStack itemStack = item.clone();

        if (item.getAmount() <= amount) {
            itemStack = null;
        } else {
            itemStack.setAmount(item.getAmount() - amount);
        }

        return itemStack;
    }

    @NotNull
    public static ItemStack addLore(@NotNull ItemStack item, final String line) {
        final List<Component> lines = getLore(item);

        lines.add(fusion.asComponent(line));

        item.setData(DataComponentTypes.LORE, ItemLore.lore().lines(lines).build());

        return item;
    }

    public static boolean hasArgument(@NotNull String arg, @NotNull List<String> message) {
        for (final String line : message) {
            final String text = ComponentUtils.plain(fusion.asComponent(line));

            if (text.contains(arg.toLowerCase(Locale.ROOT))) {
                return true;
            }
        }

        return false;
    }

    /**
     *
     * @param player The {@link Player} who's inventory should be checked.
     * @return Returns if the player's inventory is full while letting them know.
     */
    public static boolean isInventoryFull(@NotNull Player player) {
        if (player.getInventory().firstEmpty() != -1) return false;

        Messages.inventory_full.sendMessage(player);

        return true;
    }

    /**
     *
     * @param player The {@link Player} to give items to.
     * @param item The {@link ItemStack} to give to the player.
     */
    public static void addItemToInventory(@NotNull Player player, @NotNull ItemStack item) {
        player.getInventory().addItem(item).values().forEach(x -> player.getWorld().dropItem(player.getLocation(), x));
    }

    public static void addItemToInventory(@NotNull Player player, @NotNull List<Item> itemList) {
        itemList.forEach(x -> addItemToInventory(player, x.getItemStack()));
    }

    @NotNull
    public static List<LivingEntity> getNearbyLivingEntities(double radius, @NotNull Entity entity) {
        List<Entity> out = entity.getNearbyEntities(radius, radius, radius);
        List<LivingEntity> entities = new ArrayList<>();

        for (Entity en : out) {
            if (en instanceof LivingEntity) entities.add((LivingEntity) en);
        }

        return entities;
    }

    @NotNull
    public static List<Entity> getNearbyEntities(double radius, @NotNull Entity entity) {
        return entity.getNearbyEntities(radius, radius, radius);
    }

    public static void fireWork(@NotNull Location loc, @NotNull List<Color> colors) {
        fireWork(loc, new ArrayList<>(colors));
    }

    public static void fireWork(@NotNull Location loc, @NotNull ArrayList<Color> colors) {
        Firework firework = loc.getWorld().spawn(loc, Firework.class);
        FireworkMeta fireworkMeta = firework.getFireworkMeta();
        fireworkMeta.addEffects(FireworkEffect.builder().with(FireworkEffect.Type.BALL_LARGE)
                .withColor(colors)
                .trail(false)
                .flicker(false)
                .build());

        fireworkMeta.setPower(0);
        firework.setFireworkMeta(fireworkMeta);

        addFirework(firework);

        new FoliaScheduler(plugin, loc) {
            @Override
            public void run() {
                firework.detonate();
            }
        }.runDelayed(2);
    }

    public static void addFirework(Entity firework) {
        PersistentDataContainer container = firework.getPersistentDataContainer();

        container.set(DataKeys.no_firework_damage.getNamespacedKey(), PersistentDataType.BOOLEAN, true);
    }

    public static Optional<Enchantment> getEnchantment(@NotNull String enchantmentName) {
        return ItemUtils.getEnchantment(enchantmentName);
    }

    public static int getMaxDurability(@NotNull ItemStack item) {
        int durability = item.getType().getMaxDurability();

        if (item.hasData(DataComponentTypes.MAX_DAMAGE)) {
            @Nullable final Integer damage = item.getData(DataComponentTypes.MAX_DAMAGE);

            if (damage != null) {
                durability = damage;
            }
        }

        return durability;
    }

    public static int getDurability(@NotNull ItemStack item) {
        int durability = 0;

        if (item.hasData(DataComponentTypes.DAMAGE)) {
            @Nullable final Integer damage = item.getData(DataComponentTypes.DAMAGE);

            if (damage != null) {
                durability = damage;
            }
        }

        return durability;
    }

    public static void setDurability(@NotNull ItemStack item, int newDamage) {
        newDamage = Math.max(newDamage, 0);

        item.setData(DataComponentTypes.DAMAGE, newDamage);
    }

    public static void removeDurability(@NotNull ItemStack item, @NotNull Player player) {
        final int maxDurability = getMaxDurability(item);
        final int durability = getDurability(item);

        if (maxDurability == 0 || item.hasData(DataComponentTypes.UNBREAKABLE)) return;

        if (item.hasData(DataComponentTypes.ENCHANTMENTS)) {
            final boolean hasUnbreaking = item.getEnchantments().containsKey(Enchantment.UNBREAKING);

            if (hasUnbreaking) {
                final int level = item.getEnchantmentLevel(Enchantment.UNBREAKING);

                if (RandomUtils.isChanceLess(1, 1 + level)) {
                    if (durability > maxDurability) {
                        player.getInventory().remove(item);
                    } else {
                        setDurability(item, durability + 1);
                    }
                }

                return;
            }
        }

        if (durability > maxDurability) {
            player.getInventory().remove(item);
        } else {
            setDurability(item, durability + 1);
        }
    }

    public static void explode(@NotNull final Player player) {
        final Location location = player.getLocation();
        final Vector vector = location.toVector();

        spawnExplodeParticles(player.getWorld(), location);

        final UUID uuid = player.getUniqueId();

        for (final Entity entity : getNearbyEntities(3D, player)) {
            final Location entityLocation = entity.getLocation();

            if (!support.isCombatEnabled(entityLocation)) continue;

            if (entity.getType() == EntityType.ITEM) { //todo() why?
                entity.remove();

                continue;
            }

            if (!(entity instanceof LivingEntity livingEntity)) continue;

            if (support.isFriendly(player, livingEntity)) continue;

            final UUID entityUUID = entity.getUniqueId();

            if (uuid.equals(entityUUID)) continue;

            livingEntity.damage(5D);

            livingEntity.setVelocity(livingEntity.getLocation().toVector().subtract(vector).normalize().multiply(1).setY(.5));
        }
    }

    private static final Gson gson = new Gson();

    public static Gson getGson() {
        return gson;
    }

    private static void spawnExplodeParticles(@NotNull World world, @NotNull Location location) {
        world.spawnParticle(Particle.FLAME, location, 200);
        world.spawnParticle(Particle.CLOUD, location, 30, .4F, .5F, .4F);
        world.spawnParticle(Particle.EXPLOSION, location, 2);

        world.playSound(location, Sound.ENTITY_GENERIC_EXPLODE, 1, 1);
    }

    public static void explode(@NotNull Entity shooter, @NotNull Entity arrow) {
        final Location location = arrow.getLocation();
        final Vector vector = location.toVector();

        spawnExplodeParticles(shooter.getWorld(), location);

        for (final Entity entity : getNearbyEntities(3D, arrow)) {
            final Location entityLocation = entity.getLocation();

            if (!support.isCombatEnabled(entityLocation)) continue;

            if (entity.getType() == EntityType.ITEM) { //todo() why?
                entity.remove();

                continue;
            }

            if (!(entity instanceof LivingEntity livingEntity)) continue;

            if (support.isFriendly(shooter, livingEntity)) continue;

            final EntityDamageEvent event = new EntityDamageEvent(livingEntity, EntityDamageEvent.DamageCause.ENTITY_EXPLOSION, DamageSource.builder(DamageType.EXPLOSION)
                    .withCausingEntity(shooter).withDirectEntity(arrow).build(), new EnumMap<>(ImmutableMap.of(EntityDamageEvent.DamageModifier.BASE, 5D)), new EnumMap<>(ImmutableMap.of(EntityDamageEvent.DamageModifier.BASE, Functions.constant(-0.0))));

            pluginManager.callEvent(event); //todo() don't even think we need this anymore idk yet, still thinking.

            if (event.isCancelled()) continue;

            livingEntity.damage(5D);

            livingEntity.setVelocity(livingEntity.getLocation().toVector().subtract(vector).normalize().multiply(1).setY(.5));
        }
    }

    @NotNull
    public static Set<Block> getEnchantBlocks(@NotNull Location loc, @NotNull Location loc2) {
        Set<Block> blockList = new HashSet<>();

        int topBlockX = (Math.max(loc.getBlockX(), loc2.getBlockX()));
        int bottomBlockX = (Math.min(loc.getBlockX(), loc2.getBlockX()));
        int topBlockY = (Math.max(loc.getBlockY(), loc2.getBlockY()));
        int bottomBlockY = (Math.min(loc.getBlockY(), loc2.getBlockY()));
        int topBlockZ = (Math.max(loc.getBlockZ(), loc2.getBlockZ()));
        int bottomBlockZ = (Math.min(loc.getBlockZ(), loc2.getBlockZ()));

        for (int x = bottomBlockX; x <= topBlockX; x++) {
            for (int z = bottomBlockZ; z <= topBlockZ; z++) {
                for (int y = bottomBlockY; y <= topBlockY; y++) {
                    if (loc.getWorld() != null) blockList.add(loc.getWorld().getBlockAt(x, y, z));
                }
            }
        }

        return blockList;
    }

    public static void entityEvent(@NotNull Player damager, @NotNull LivingEntity entity, @NotNull EntityDamageEvent damageByEntityEvent) {
        EventUtils.addIgnoredEvent(damageByEntityEvent);
        EventUtils.addIgnoredUUID(damager.getUniqueId());

        pluginManager.callEvent(damageByEntityEvent);

        final boolean isCancelled = damageByEntityEvent.isCancelled();

        final Location location = entity.getLocation();

        if (!isCancelled && support.isCombatEnabled(location) && !support.isFriendly(damager, entity)) {
            entity.damage(5D);
        }

        EventUtils.removeIgnoredEvent(damageByEntityEvent);
        EventUtils.removeIgnoredUUID(damager.getUniqueId());
    }

    public static Entity lightning(@NotNull LivingEntity entity) {
        Location loc = entity.getLocation();

        Entity lightning = null;

        final World world = loc.getWorld();

        if (world != null) {
            lightning = world.strikeLightning(loc);

            final int lightningSoundRange = Files.CONFIG.getConfiguration().node("Settings", "EnchantmentOptions", "Lightning-Sound-Range").getInt(160);

            try {
                world.playSound(loc, Sound.ENTITY_LIGHTNING_BOLT_IMPACT, (float) lightningSoundRange / 16f, 1);
            } catch (final Exception ignored) {}
        }

        return lightning;
    }

    public static void switchCurrency(@NotNull Player player, @NotNull Currency option, @NotNull String one, @NotNull String two, @NotNull String cost) {
        final Map<String, String> placeholders = new HashMap<>();

        placeholders.put(one, cost);
        placeholders.put(two, cost);

        switch (option) {
            case VAULT -> Messages.need_more_money.sendMessage(player, placeholders);
            case XP_LEVEL -> Messages.need_more_xp_levels.sendMessage(player, placeholders);
            case XP_TOTAL -> Messages.need_more_total_xp.sendMessage(player, placeholders);
        }
    }

    /**
     *
     * @param event The event to check.
     * @return True if the event is cancelled.
     */
    public static boolean isEventCancelled(@NotNull Event event) {
        return !event.callEvent();
    }

    /**
     * Checks if the player is in creative mode and lets them know that they should not be.
     * @param player The {@link Player} whom to check.
     * @return True if the player is in creative mode.
     */
    public static boolean inCreativeMode(@NotNull Player player) {
        if (player.getGameMode() != GameMode.CREATIVE) return false;

        Messages.player_is_in_creative_mode.sendMessage(player);

        return true;
    }

    /**
     * Plays item break sound and effect.
     * @param player The {@link Player} who's item broke.
     */
    public static void playItemBreak(@NotNull Player player, @NotNull ItemStack item) {
        player.playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1, 1);

        player.getWorld().spawnParticle(Particle.ITEM, player.getEyeLocation(), 10, 0.3, 0.5, 0.3, 0, item);
    }

    /**
     * Imitates all the events called when a player breaks a block.
     * Only calls #BlockDropItemEvent if the event isn't cancelled,
     * and there are drops.
     * @param player The player that will "break" the block.
     * @param block The block that was broken.
     * @param tool ItemStack used to break the block.
     * @return If the event was cancelled.
     */
    public static boolean playerBreakBlock(@NotNull Player player, @NotNull Block block, @NotNull ItemStack tool, boolean hasDrops) {
        // My favorite chain of methods I created. Feel free to ask if there are problems. -TDL
        BlockBreakEvent blockBreak = new BlockBreakEvent(block, player);
        Collection<ItemStack> dropItems = !tool.isEmpty() ? block.getDrops(tool, player) : block.getDrops();
        if (dropItems.isEmpty()) blockBreak.setDropItems(false);
        blockBreak.setExpToDrop(getXPThroughNMS(block, tool));

        EventUtils.addIgnoredEvent(blockBreak);
        pluginManager.callEvent(blockBreak);
        EventUtils.removeIgnoredEvent(blockBreak);

        if (blockBreak.isCancelled()) return true;

        if (blockBreak.isDropItems() && hasDrops) blockDropItems(player, block, dropItems);
        dropXP(block, blockBreak.getExpToDrop()); //This will always try to drop xp when the event is not cancelled, as apposed to relying on isDropItems().

        player.incrementStatistic(Statistic.MINE_BLOCK, block.getType()); //Run before setting to air to capture type.

        block.setType(Material.AIR);

        return false;
    }


    /**
     * Used to drop XP.
     * @param block The block that is dropping xp.
     * @param expToDrop The amount of xp it should drop.
     */
    private static void dropXP(@NotNull Block block, int expToDrop) {
        if (expToDrop < 1) return;

        ExperienceOrb exp = block.getWorld().spawn(block.getLocation(), ExperienceOrb.class);
        exp.setExperience(expToDrop);
    }

    /**
     * Imitates the blockDropItemEvent usage.
     * @param player The player that broke the block.
     * @param block The block that was broken.
     * @param items The items that will be dropped from the broken block.
     */
    private static void blockDropItems(@NotNull Player player, @NotNull Block block, @NotNull Collection<ItemStack> items) {
        List<Item> dropItems = new ArrayList<>();

        items.forEach(item -> dropItems.add(block.getWorld().dropItemNaturally(block.getLocation(), item)));

        BlockDropItemEvent event = new BlockDropItemEvent(block, block.getState(), player, dropItems);

        pluginManager.callEvent(event);

        // If cancelled, removes the blocks as they should have never been there.
        // This mimics the method that the base server uses.
        if (event.isCancelled()) dropItems.forEach(Entity::remove);
    }

    /**
     *
     * @param block The {@link Block} to get xp of when broken.
     * @param item The {@link ItemStack} used to break the block.
     * @return The amount of xp the block would drop when broken by that item.
     */
    private static int getXPThroughNMS(@NotNull Block block, @NotNull ItemStack item) { // When it breaks, you can not blame me as I was left unsupervised. -TDL
        CraftBlock cb = (CraftBlock) block;

        net.minecraft.world.level.block.state.BlockState iWorldblockdata = cb.getBlockState();
        net.minecraft.world.level.block.Block worldBlock = iWorldblockdata.getBlock();
        net.minecraft.world.item.ItemStack nmsItem = CraftItemStack.asNMSCopy(item);

        return worldBlock.getExpDrop(iWorldblockdata, cb.getLevel().getMinecraftWorld(), cb.getPosition(), nmsItem, true);
    }
}