package com.badbones69.crazyenchantments.paper.enchantments;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.Methods;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.enums.CEnchantments;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.utils.EnchantUtils;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.badbones69.crazyenchantments.paper.support.SupportUtils;
import com.badbones69.crazyenchantments.paper.support.api.interfaces.CropSupport;
import com.ryderbelserion.crazyenchantments.common.api.enums.Files;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Particle;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class HoeEnchantments implements Listener {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    private final SupportUtils support = this.platform.getSupport();

    private final CropSupport cropSupport = this.support.getCropSupport();

    private final Map<UUID, Map<BlockState, BlockFace>> blocks = new HashMap<>();

    private static final Map<Material, Material> planterSeeds = Map.of(
            Material.WHEAT_SEEDS, Material.WHEAT,
            Material.BEETROOT_SEEDS, Material.BEETROOTS,
            Material.POTATO, Material.POTATOES,
            Material.CARROT, Material.CARROTS,
            Material.NETHER_WART, Material.NETHER_WART,
            Material.MELON_SEEDS, Material.MELON_STEM,
            Material.PUMPKIN_SEEDS, Material.PUMPKIN_STEM
    );

    private static final List<String> soil = List.of(
            Material.GRASS_BLOCK.getKey().getKey(),
            Material.SOUL_SAND.getKey().getKey(),
            Material.FARMLAND.getKey().getKey(),
            Material.DIRT.getKey().getKey()
    );

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onInteract(PlayerInteractEvent event) {
        final Player player = event.getPlayer();

        final EquipmentSlot slot = event.getHand();

        if (slot != EquipmentSlot.HAND) {
            return;
        }

        final ItemStack itemStack = Methods.getItemInHand(player);

        if (itemStack.isEmpty()) {
            return;
        }

        final Block block = event.getClickedBlock();

        if (block == null || block.isEmpty()) {
            return;
        }

        final Map<CEnchantment, Integer> enchantments = this.bookSettings.getEnchantments(itemStack);

        if (enchantments.isEmpty()) {
            return;
        }

        final GameMode gamemode = player.getGameMode();

        switch (event.getAction()) {
            case RIGHT_CLICK_BLOCK -> {
                final CommentedConfigurationNode configuration = Files.crops.getConfiguration();

                final List<String> seeds = StringUtils.getStringList(configuration.node("seeds"), List.of());

                final Material material = block.getType();
                final String asString = material.getKey().getKey();

                final BlockState state = block.getState(false);

                final boolean isActive = EnchantUtils.isEventActive(CEnchantments.GREENTHUMB, player, itemStack, enchantments);

                if (seeds.contains(asString) && !this.cropSupport.isCropGrown(state) && isActive) {
                    fullyGrowPlant(block);

                    if (gamemode != GameMode.CREATIVE) {
                        Methods.removeDurability(itemStack, player);
                    }
                }

                if (!soil.contains(asString)) {
                    return;
                }

                if (EnchantUtils.isEventActive(CEnchantments.TILLER, player, itemStack, enchantments)) {
                    for (final Block soil : getSoil(player, block)) {
                        final Material type = soil.getType();

                        if (type.isAir()) {
                            continue;
                        }

                        final boolean isNotSoulSand = type != Material.SOUL_SAND;

                        if (type != Material.FARMLAND && isNotSoulSand) {
                            soil.setType(Material.FARMLAND);
                        }

                        if (isNotSoulSand) {
                            for (final Block index : getAreaBlocks(soil, 4)) {
                                final boolean isWater = index.getType() == Material.WATER;

                                if (isWater) {
                                    this.cropSupport.hydrateCrop(soil);

                                    break;
                                }
                            }
                        }

                        if (enchantments.containsKey(CEnchantments.PLANTER.getEnchantment())) {
                            plantSeedSuccess(block, player, isActive);
                        }

                        if (gamemode != GameMode.CREATIVE) {
                            Methods.removeDurability(itemStack, player);
                        }
                    }
                }

                if (gamemode != GameMode.CREATIVE
                        && CEnchantments.PLANTER.isActivated()
                        && enchantments.containsKey(CEnchantments.PLANTER.getEnchantment())
                        // make sure item doesn't have tiller.
                        && !enchantments.containsKey(CEnchantments.TILLER.getEnchantment())
                        && plantSeedSuccess(block, player, isActive)
                ) {
                    Methods.removeDurability(itemStack, player);
                }
            }

            case LEFT_CLICK_BLOCK -> {
                final CEnchantments harvester = CEnchantments.HARVESTER;

                if (!enchantments.containsKey(harvester.getEnchantment())) {
                    return;
                }

                if (!harvester.isActivated()) {
                    return;
                }

                this.blocks.computeIfAbsent(player.getUniqueId(), _ -> new HashMap<>()).put(block.getState(false), event.getBlockFace());
             }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {
        if (!event.isDropItems() || event.isCancelled()) {
            return;
        }

        final Player player = event.getPlayer();

        final ItemStack itemStack = Methods.getItemInHand(player);

        if (itemStack.isEmpty()) {
            return;
        }

        final Map<CEnchantment, Integer> enchantments = this.bookSettings.getEnchantments(itemStack);

        if (enchantments.isEmpty()) {
            return;
        }

        final UUID uuid = player.getUniqueId();

        if (!this.blocks.containsKey(uuid)) {
            return;
        }

        final Block block = event.getBlock();

        final CommentedConfigurationNode configuration = Files.crops.getConfiguration();

        final List<String> crops = StringUtils.getStringList(configuration.node("grown"), List.of());

        if (crops.isEmpty()) {
            return;
        }

        final String type = block.getType().getKey().getKey();

        if (!crops.contains(type)) {
            return;
        }

        final BlockState blockState = block.getState(false);

        if (this.cropSupport.isCropGrown(blockState)) {
            return;
        }

        final BlockFace blockFace = this.blocks.remove(uuid).get(blockState);

        getAreaCrops(block, blockFace, crops).forEach(index -> Methods.playerBreakBlock(player, index, itemStack, true));
    }

    private void fullyGrowPlant(final Block block) {
        this.cropSupport.growCrop(block);

        final Location location = block.getLocation();

        location.getWorld().spawnParticle(Particle.HAPPY_VILLAGER, location.toCenterLocation(), 20 ,.25F, .25F, .25F);
    }

    private boolean plantSeedSuccess(final Block soil, final Player player, final boolean hasGreenThumb) {
        boolean isSoulSand = soil.getType() == Material.SOUL_SAND;
        Material seedType;
        ItemStack playerSeedItem;
        Block plant = soil.getLocation().add(0, 1, 0).getBlock();

        if (!plant.isEmpty()) return false;

        seedType = getPlanterSeed(player.getEquipment().getItemInOffHand());
        playerSeedItem = player.getEquipment().getItemInOffHand();

        if (isSoulSand) { // If on soul sand we want it to plant Nether Warts not normal seeds.
            if (playerSeedItem.getType() != Material.NETHER_WART) seedType = null;
        } else {
            if (playerSeedItem.getType() == Material.NETHER_WART) seedType = null;
        }

        if (seedType == null) {
            for (int slot = 0; slot < 9; slot++) {
                seedType = getPlanterSeed(player.getInventory().getItem(slot));
                playerSeedItem = player.getInventory().getItem(slot);

                if (isSoulSand) { // If on soul sand we want it to plant Nether Warts not normal seeds.
                    if (playerSeedItem != null && playerSeedItem.getType() != Material.NETHER_WART) seedType = null;
                } else {
                    if (playerSeedItem != null && playerSeedItem.getType() == Material.NETHER_WART) seedType = null; // Makes sure nether warts are not put on soil.
                }

                if (seedType != null) break;
            }
        }

        if (seedType != null) {
            if (soil.getType() != Material.FARMLAND && !isSoulSand) soil.setType(Material.FARMLAND);

            if (player.getGameMode() != GameMode.CREATIVE && playerSeedItem != null) {
                Methods.removeItem(playerSeedItem, player); // Take seed from player
            }

            plant.setType(seedType);

            if (hasGreenThumb) {
                fullyGrowPlant(plant);
            }

            return true;
        }

        return false;
    }

    public Material getPlanterSeed(final ItemStack item) {
        if (item == null) {
            return null;
        }

        return planterSeeds.get(item.getType());
    }

    private List<Block> getAreaCrops(final Block block, final BlockFace blockFace, final List<String> crops) {
        final BlockState blockState = block.getState(false);
        final List<Block> list = new ArrayList<>();

        for (final Block crop : getAreaBlocks(block, blockFace, 1)) { // Radius of 1 is 3x3
            if (!crops.contains(crop.getType().getKey().getKey())) {
                continue;
            }

            if (!this.cropSupport.isCropGrown(blockState)) {
                list.add(crop);
            }
        }

        return list;
    }

    private List<Block> getSoil(Player player, Block block) {
        List<Block> soilBlocks = new ArrayList<>();

        for (Block soil : getAreaBlocks(block, 1)) {
            if (soil.getType() == Material.GRASS_BLOCK || soil.getType() == Material.DIRT || soil.getType() == Material.SOUL_SAND || soil.getType() == Material.FARMLAND) {

                final BlockBreakEvent useEvent = new BlockBreakEvent(soil, player);

                EventUtils.addIgnoredEvent(useEvent);

                this.pluginManager.callEvent(useEvent);

                if (!useEvent.isCancelled()) { // This stops players from breaking blocks that might be in protected areas.
                    soilBlocks.add(soil);
                    EventUtils.removeIgnoredEvent(useEvent);
                }
            }
        }

        return soilBlocks;
    }

    private Set<Block> getAreaBlocks(final Block block, final int radius) {
        return getAreaBlocks(block, BlockFace.UP, radius);
    }

    private Set<Block> getAreaBlocks(final Block block, final BlockFace blockFace, final int radius) {
        final Location position1 = block.getLocation();
        final Location position2 = block.getLocation();

        switch (blockFace) {
            case SOUTH -> {
                position1.add(-radius, radius, -0);
                position2.add(radius, -radius, 0);
            }

            case WEST -> {
                position1.add(0, radius, -radius);
                position2.add(0, -radius, radius);
            }

            case EAST -> {
                position1.add(-0, radius, radius);
                position2.add(0, -radius, -radius);
            }

            case NORTH -> {
                position1.add(radius, radius, 0);
                position2.add(-radius, -radius, 0);
            }

            case UP -> {
                position1.add(-radius, -0, -radius);
                position2.add(radius, 0, radius);
            }

            case DOWN -> {
                position1.add(radius, 0, radius);
                position2.add(-radius, 0, -radius);
            }

            default -> {}
        }

        return Methods.getEnchantBlocks(position1, position2);
    }
}