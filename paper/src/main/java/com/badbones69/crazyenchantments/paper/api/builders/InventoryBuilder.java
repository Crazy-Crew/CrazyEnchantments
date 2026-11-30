package com.badbones69.crazyenchantments.paper.api.builders;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.objects.enchants.EnchantmentType;
import com.badbones69.crazyenchantments.paper.api.objects.gkitz.GKitz;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.ryderbelserion.fusion.paper.FusionPaper;
import net.kyori.adventure.text.Component;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.InventoryView;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.NullMarked;

public abstract class InventoryBuilder implements InventoryHolder {

    protected final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    protected final CrazyPlatform platform = this.plugin.getPlatform();

    protected final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    protected final Server server = this.plugin.getServer();

    protected final FusionPaper fusion = this.platform.getFusion();

    protected final CrazyManager crazyManager = this.plugin.getCrazyManager();

    private final Inventory inventory;
    private final Player player;
    private int size;
    private int page;

    private EnchantmentType enchantmentType;
    private final GKitz kit;

    public InventoryBuilder(Player player, int size, String title) {
        this.size = size;

        this.player = player;

        this.kit = null;

        this.inventory = this.server.createInventory(this, this.size, this.fusion.asComponent(player, title));
    }

    public InventoryBuilder(Player player, int size, String title, GKitz kit) {
        this.size = size;

        this.player = player;

        this.kit = kit;

        this.inventory = this.server.createInventory(this, this.size, this.fusion.asComponent(player, title));
    }

    public InventoryBuilder(Player player, int size, Component title, GKitz kit) {
        this.size = size;

        this.player = player;

        this.kit = kit;

        this.inventory = this.server.createInventory(this, this.size, title);
    }

    public abstract InventoryBuilder build();

    public InventoryBuilder setEnchantmentType(EnchantmentType enchantmentType) {
        this.enchantmentType = enchantmentType;

        return this;
    }

    public EnchantmentType getEnchantmentType() {
        return this.enchantmentType;
    }

    public GKitz getKit() {
        return this.kit;
    }

    public void size(int size) {
        this.size = size;
    }

    public int getSize() {
        return this.size;
    }

    public void setPage(int page) {
        this.page = page;
    }

    public int getPage() {
        return this.page;
    }

    public Player getPlayer() {
        return this.player;
    }

    public InventoryView getInventoryView() {
        return getPlayer().getOpenInventory();
    }

    @Override
    public @NonNull Inventory getInventory() {
        return this.inventory;
    }
}