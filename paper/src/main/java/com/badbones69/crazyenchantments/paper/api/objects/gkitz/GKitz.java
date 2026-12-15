package com.badbones69.crazyenchantments.paper.api.objects.gkitz;

import com.badbones69.crazyenchantments.paper.CrazyEnchantments;
import com.badbones69.crazyenchantments.paper.api.CrazyManager;
import com.badbones69.crazyenchantments.paper.api.CrazyPlatform;
import com.badbones69.crazyenchantments.paper.api.objects.CEnchantment;
import com.badbones69.crazyenchantments.paper.api.builders.ItemBuilder;
import com.badbones69.crazyenchantments.paper.controllers.settings.EnchantmentBookSettings;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import net.kyori.adventure.audience.Audience;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.List;

public class GKitz extends AbstractKit {

    private final CrazyEnchantments plugin = CrazyEnchantments.getPlugin();

    private final CrazyPlatform platform = this.plugin.getPlatform();

    private final EnchantmentBookSettings bookSettings = this.platform.getBookSettings();

    private final CrazyManager crazyManager = this.plugin.getCrazyManager();
    
    private final int slot;
    private final boolean autoEquip;
    private final ItemStack displayItem;
    private final List<String> commands;
    private final List<ItemStack> preview;
    private final List<String> itemStrings;
    private final List<String> lore;

    /**
     * Create a new gkit.
     * @param name The name of the gkit.
     * @param slot The slot it will be on in the GUI.
     * @param cooldown The cooldown that will be tied to it.
     * @param displayItem The display item that will be in the GUI.
     * @param preview The preview items.
     * @param commands The commands that will be run.
     * @param itemStrings The items as a string.
     * @param autoEquip This is if the armor equips when given.
     */
    public GKitz(String name, int slot, List<String> lore, String cooldownFormat, String cooldown, ItemStack displayItem, List<ItemStack> preview, List<String> commands, List<String> itemStrings, boolean autoEquip) {
        super(name, cooldownFormat, cooldown);

        this.slot = slot;
        this.preview = preview;
        this.commands = commands;
        this.autoEquip = autoEquip;
        this.displayItem = displayItem;
        this.itemStrings = itemStrings;
        this.lore = lore;
    }
    
    public int getSlot() {
        return this.slot;
    }

    public ItemStack getDisplayItem() {
        return this.displayItem;
    }
    
    public List<ItemStack> getPreviewItems() {
        return this.preview;
    }
    
    public List<String> getCommands() {
        return this.commands;
    }

    public List<String> getItemStrings() {
        return this.itemStrings;
    }
    
    public boolean canAutoEquip() {
        return this.autoEquip;
    }
    
    /**
     * Get the items for the GKit. Needs to be done as it has to get random levels each time.
     * @return A list of all the ItemStacks.
     */
    public List<ItemStack> getKitItems(final Audience player) {
        List<ItemStack> items = new ArrayList<>();

        for (String itemString : this.itemStrings) {
            //This is used to convert old v1.7- gkit files to use newer way.
            itemString = this.crazyManager.getNewItemString(itemString);

            GKitzItem item = new GKitzItem(ItemBuilder.convertString(itemString));

            for (String option : itemString.split(", ")) {
                try {
                    CEnchantment enchantment = this.bookSettings.getEnchantmentFromName(option.split(":")[0]);
                    String level = option.split(":")[1];

                    if (enchantment != null) {
                        if (level.contains("-")) {
                            int randomLevel = this.crazyManager.pickLevel(Integer.parseInt(level.split("-")[0]), Integer.parseInt(level.split("-")[1]));

                            if (randomLevel > 0) item.addCEEnchantment(enchantment, randomLevel);
                        } else {
                            item.addCEEnchantment(enchantment, Integer.parseInt(level));
                        }
                    }
                } catch (final Exception ignored) {}
            }

            items.add(item.build(player));
        }

        return items;
    }

    public List<String> getLore() {
        return this.lore;
    }
}