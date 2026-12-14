package com.badbones69.crazyenchantments.paper.tasks.processors;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.enums.CEnchantments;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.utils.EnchantUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.badbones69.crazyenchantments.paper.support.SupportUtils;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.paper.FusionPaper;
import com.ryderbelserion.fusion.paper.builders.folia.FoliaScheduler;
import org.bukkit.Server;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import java.util.*;

public class ArmorProcessor extends PoolProcessor {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final Server server = this.plugin.getServer();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    private final FusionPaper fusion = this.platform.getFusion();

    private final SupportUtils support = this.platform.getSupport();

    public ArmorProcessor() {}

    public void add(final UUID id) {
        add(() -> {
            try {
                process(id);
            } catch (final Exception exception) {
                this.fusion.log(true, Level.warn, "Failed to process the movement enchantments of %s", exception, id);
            }
        });
    }

    public void process(final UUID playerId) {
        final Player player = this.server.getPlayer(playerId);

        if (player == null) {
            return;
        }

        // Every damaged worn and held item whose HellForged chance passed this move, with its level.
        final Map<ItemStack, Integer> repairs = new IdentityHashMap<>();

        for (final ItemStack armor : Objects.requireNonNull(player.getEquipment()).getArmorContents()) {
            Map<CEnchantment, Integer> enchantments = this.bookSettings.getEnchantments(armor);

            if (enchantments.isEmpty()) continue;

            final Optional<AttributeInstance> instance = Optional.ofNullable(player.getAttribute(Attribute.MAX_HEALTH));

            final double health = player.getHealth();

            instance.ifPresentOrElse(action -> {
                final double attribute = action.getValue();

                if (attribute > health && health > 0) {
                    checkNursery(armor, player, enchantments, 1, attribute);
                }
            }, () -> this.fusion.log(Level.warn, "Player %s did not have the MAX_HEALTH attribute!", player.getName()));

            if (player.getFoodLevel() < 20) {
                checkImplants(armor, player, enchantments);
            }

            checkCommander(armor, player, enchantments);

            checkAngel(armor, player, enchantments);

            addHellForgeRepair(player, armor, enchantments, repairs);
        }

        PlayerInventory inv = player.getInventory();

        for (final ItemStack held : List.of(inv.getItemInMainHand(), inv.getItemInOffHand())) {
            addHellForgeRepair(player, held, this.bookSettings.getEnchantments(held), repairs);
        }

        useHellForge(player, repairs);
    }

    private void checkCommander(ItemStack armor, Player player, Map<CEnchantment, Integer> enchantments) {
        if (!EnchantUtils.isMoveEventActive(CEnchantments.COMMANDER, player, enchantments)) return;

        int radius = 4 + enchantments.get(CEnchantments.COMMANDER.getEnchantment());

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                if (EnchantUtils.normalEnchantEvent(CEnchantments.COMMANDER, player, armor)) {
                    final PotionEffect fastDigging = new PotionEffect(PotionEffectType.HASTE, 3 * 20, 1);

                    for (final Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                        new FoliaScheduler(plugin, null, entity) {
                            @Override
                            public void run() {
                                if (entity instanceof Player otherPlayer && support.isFriendly(player, otherPlayer)) {
                                    otherPlayer.addPotionEffect(fastDigging);
                                }
                            }
                        }.runNextTick();
                    }
                }
            }
        }.runNextTick();

    }

    private void checkAngel(ItemStack armor, Player player, Map<CEnchantment, Integer> enchantments) {
        if (!EnchantUtils.isMoveEventActive(CEnchantments.ANGEL, player, enchantments)) return;

        final int radius = 4 + enchantments.get(CEnchantments.ANGEL.getEnchantment());

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                if (!EnchantUtils.normalEnchantEvent(CEnchantments.ANGEL, player, armor)) return;

                final List<Player> players = new ArrayList<>();

                for (final Entity entity : player.getNearbyEntities(radius, radius, radius)) {
                    new FoliaScheduler(plugin, null, entity) {
                        @Override
                        public void run() {
                            if (entity instanceof Player otherPlayer && support.isFriendly(player, otherPlayer)) {
                                players.add(otherPlayer);
                            }
                        }
                    }.runNextTick();
                }

                if (players.isEmpty()) return;

                final PotionEffect regeneration = new PotionEffect(PotionEffectType.REGENERATION, 3 * 20, 0);

                for (final Player target : players) {
                    new FoliaScheduler(plugin, null, target) {
                        @Override
                        public void run() {
                            target.addPotionEffect(regeneration);
                        }
                    }.runNextTick();
                }
            }
        }.runNextTick();
    }

    private void checkImplants(ItemStack armor, Player player, Map<CEnchantment, Integer> enchantments) {
        if (!EnchantUtils.isMoveEventActive(CEnchantments.IMPLANTS, player, enchantments)) return;

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                if (EnchantUtils.normalEnchantEvent(CEnchantments.IMPLANTS, player, armor)) {
                    player.setFoodLevel(Math.min(20, player.getFoodLevel() + enchantments.get(CEnchantments.IMPLANTS.getEnchantment())));
                }
            }
        }.runNextTick();
    }

    private void checkNursery(ItemStack armor, Player player, Map<CEnchantment, Integer> enchantments, int heal, double maxHealth) {
        if (!EnchantUtils.isMoveEventActive(CEnchantments.NURSERY, player, enchantments)) return;

        final double health = player.getHealth();

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                if (EnchantUtils.normalEnchantEvent(CEnchantments.NURSERY, player, armor)) {
                    if (health + heal <= maxHealth) {
                        player.setHealth(health + heal);
                    }

                    if (health + heal >= maxHealth) {
                        player.setHealth(maxHealth);
                    }
                }
            }
        }.runNextTick();
    }

    /** Adds {@code item} with its HellForged level to {@code repairs} if it is damaged and its chance passes. */
    private void addHellForgeRepair(Player player, ItemStack item, Map<CEnchantment, Integer> enchantments,
                                    Map<ItemStack, Integer> repairs) {
        if (enchantments.isEmpty() || Methods.getDurability(item) <= 0) return;

        if (EnchantUtils.isMoveEventChance(CEnchantments.HELLFORGED, player, enchantments)) {
            repairs.put(item, enchantments.get(CEnchantments.HELLFORGED.getEnchantment()));
        }
    }

    /**
     * Repairs every item in {@code repairs} by its HellForged level. The player's HellForged cooldown is taken once
     * for all of them.
     */
    private void useHellForge(Player player, Map<ItemStack, Integer> repairs) {
        if (repairs.isEmpty() || !EnchantUtils.isMoveEventOffCooldown(CEnchantments.HELLFORGED, player)) return;

        new FoliaScheduler(this.plugin, null, player) {
            @Override
            public void run() {
                repairs.forEach((item, level) -> {
                    final int damage = Methods.getDurability(item);

                    if (damage <= 0) return;

                    if (!EnchantUtils.normalEnchantEvent(CEnchantments.HELLFORGED, player, item)) return;

                    Methods.setDurability(item, damage - level);
                });
            }
        }.runNextTick();
    }
}