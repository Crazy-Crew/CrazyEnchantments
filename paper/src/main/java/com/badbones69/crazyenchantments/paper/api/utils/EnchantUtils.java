package com.badbones69.crazyenchantments.paper.api.utils;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.enums.CEnchantments;
import com.badbones69.crazyenchantments.paper.api.events.EnchantmentUseEvent;
import com.badbones69.crazyenchantments.paper.api.objects.CEPlayer;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.objects.Category;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import java.util.Map;
import java.util.Optional;

public class EnchantUtils {

    private final static CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final static Server server = plugin.getServer();

    private final static PluginManager pluginManager = server.getPluginManager();

    private final static CrazyManager crazyManager = plugin.getCrazyManager();

    /**
     * Get the highest category rarity the enchantment is in.
     * @param enchantment The enchantment you are checking.
     * @return The highest category based on the rarities.
     */
    public static Category getHighestEnchantmentCategory(CEnchantment enchantment) {
        Category topCategory = null;
        int rarity = 0;

        for (Category category : enchantment.getCategories()) {
            if (category.getRarity() >= rarity) {
                rarity = category.getRarity();
                topCategory = category;
            }
        }

        return topCategory;
    }

    public static boolean isEventActive(CEnchantments enchant, Entity damager, ItemStack item, Map<CEnchantment, Integer> enchants) {
        return isEventActive(enchant, damager, item, enchants, 1.0);
    }

    public static boolean isEventActive(CEnchantments enchant, Entity damager, ItemStack item, Map<CEnchantment, Integer> enchants, double multiplier) {
        return isActive((Player) damager, enchant, enchants, multiplier) && normalEnchantEvent(enchant, damager, item);
    }

    public static boolean isMassBlockBreakActive(Player player, CEnchantments enchant, Map<CEnchantment, Integer> enchants) {
        return isActive(player, enchant, enchants, 1.0);
    }


    private static boolean isActive(Player player, CEnchantments enchant, Map<CEnchantment, Integer> enchants) {
        return isActive(player, enchant, enchants, 1.0);
    }

    /**
     * Main Event used to validate that all enchants can work.
     * Global method that should be used before every enchantment is activated.
     *
     * @param player the player
     * @param enchant the enchant to use
     * @param enchants the map of enchants
     * @param multiplier the multiplier of enchant.
     * @return True if the enchant is active and can be used if the event is passed.
     */
    private static boolean isActive(final Player player, final CEnchantments enchant, final Map<CEnchantment, Integer> enchants, final double multiplier) {
        if (!enchants.containsKey(enchant.getEnchantment())) {
            return false;
        }

        if (player.isOp()) {
            return true;
        }

        if (!player.hasPermission("crazyenchantments.%s.deny".formatted(enchant.getName()))) {
            return false;
        }

        if (!enchant.hasChanceSystem()) {
            return true;
        }

        return enchant.chanceSuccessful(enchants.get(enchant.getEnchantment()), multiplier);
    }

    public static boolean normalEnchantEvent(CEnchantments enchant, Entity damager, ItemStack item) {
        EnchantmentUseEvent useEvent = new EnchantmentUseEvent((Player) damager, enchant.getEnchantment(), item);

        pluginManager.callEvent(useEvent);

        return !useEvent.isCancelled();
    }

    public static boolean isAuraActive(Player player, CEnchantments enchant, Map<CEnchantment, Integer> enchants) {
        final Optional<CEPlayer> cePlayer = crazyManager.getCEPlayer(player.getUniqueId());

        if (cePlayer.isPresent() && cePlayer.get().onEnchantCooldown(enchant, 20*3)) {
            return false;
        }

        return isActive(player, enchant, enchants);
    }

    public static boolean isArmorEventActive(Player player, CEnchantments enchant, ItemStack item) {
        if (player.isOp()) return true;

        if (player.hasPermission("crazyenchantments.%s.deny".formatted(enchant.getName()))) return false;

        return normalEnchantEvent(enchant, player, item);
    }

    public static boolean isMoveEventActive(CEnchantments enchant, Player player, Map<CEnchantment, Integer> enchants) {
        return isMoveEventChance(enchant, player, enchants) && isMoveEventOffCooldown(enchant, player);
    }

    /**
     * Checks everything {@link #isMoveEventActive} does except the player's cooldown.
     */
    public static boolean isMoveEventChance(CEnchantments enchant, Player player, Map<CEnchantment, Integer> enchants) {
        return isActive(player, enchant, enchants);
    }

    /**
     * Starts the player's one-second cooldown for the enchant.
     *
     * @return true if the enchant was not already on cooldown
     */
    public static boolean isMoveEventOffCooldown(CEnchantments enchant, Player player) {
        final Optional<CEPlayer> cePlayer = crazyManager.getCEPlayer(player.getUniqueId());

        return cePlayer.filter(value -> !value.onEnchantCooldown(enchant, 20)).isPresent();
    }
}