package com.ryderbelserion.crazyenchantments.common.api.enums.messages;

import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.api.EnchantmentProvider;
import com.ryderbelserion.crazyenchantments.common.api.sender.ISenderAdapter;
import com.ryderbelserion.crazyenchantments.common.utils.ConfigUtils;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.api.objects.FusionKey;
import com.ryderbelserion.fusion.core.FusionCore;
import com.ryderbelserion.fusion.core.registry.locale.MessageRegistry;
import com.ryderbelserion.fusion.core.registry.locale.adapter.YamlMessageAdapter;
import com.ryderbelserion.fusion.core.utils.StringUtils;
import net.kyori.adventure.audience.Audience;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin.namespace;

@NullMarked
public enum Messages {

    command_migrate_error("command.migrate.error", "{prefix}<red>We could not migrate <green>{file} <red>using <green>{type} <red>migration for <green>{reason}.", "Messages", "command", "migrate", "error"),
    command_migrate_not_available("command.migrate.not.available", "{prefix}<green>This migration type is not available.", "Messages", "command", "migrate", "not-available"),
    command_migrate_simple_success("command.migrate.simple.success", "{prefix}<green>Successfully migrated <green>{file} <red> using <green>{type}!", "Messages", "command", "command", "migrate", "success"),
    command_migrate_detailed_success("command.migrate.detailed.success", List.of(
            "<bold><gold>━━━━━━━━━━━━━━━━━━━ Migration Stats ━━━━━━━━━━━━━━━━━━━</gold></bold>",
            "<dark_gray>»</dark_gray> <green>Successful Conversions: ",
            " ⤷ {succeeded_amount}</green>",
            "<dark_gray>»</dark_gray> <red>Failed Conversions: ",
            " ⤷ {failed_amount}</red>",
            "",
            "<red>Conversion Time: <yellow>{time}",
            "<red>Conversion Type: <yellow>{type}",
            "",
            "<red>Converted Files:",
            "{files}",
            "",
            "<bold><gold>━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━</gold></bold>"
    ), "command", "migrate", "detailed-success"),

    correct_usage("correct.usage", "{prefix}<red>The correct usage for this command is <yellow>%usage%.", "Messages", "Correct-Usage"),

    must_be_console_sender("must.be.console.sender", "{prefix}<red>You must be console sender to run this command.", "Messages", "Must-Be-Console-Sender"),
    inventory_full("inventory.full", "{prefix}<red>Your inventory is too full. Please open up some space to buy that.", "Messages", "Inventory-Full"),
    armor_equipment_empty("armor.equipment.empty", "{prefix}<red>%player%'s equipment is empty! There is nothing to convert.", "Messages", "Armor-Equipment-Empty"),
    need_to_use_player_inventory("must.be.player.inventory", "{prefix}<red>You can only use that in your player inventory.", "Messages", "Need-To-Use-Player-Inventory"),
    players_only("players.only", "{prefix}<red>Only players can use this command.", "Messages", "Players-Only"),
    no_permission("no.permission", "{prefix}<red>You do not have permission to use that command!", "Messages", "No-Perm"),
    not_online("not.online", "{prefix}<red>That player is not online.", "Messages", "Not-Online"),
    command_not_found("command.not.found", "{prefix}<red>%command% is not a known command.", "Messages", "Command-Not-Found"),
    doesnt_have_item_in_hand("doesnt.have.item.in.hand", "{prefix}<red>You must have an item in your hand.", "Messages", "Doesnt-Have-Item-In-Hand"),
    player_is_in_creative_mode("player.in.creative.mode", "{prefix}<red>You are in creative mode. You need to get out of Creative Mode!", "Messages", "Player-Is-In-Creative-Mode"),
    not_a_number("not.a.number", "{prefix}<red>%Arg% is not a number.", "Messages", "Not-A-Number"),

    item_cannot_be_empty("item.cannot.be.empty", "{prefix}<gray>The item trying to be fetched using %command% cannot be empty!", "Messages", "Item-Cannot-Be-Empty"),
    need_to_unstack_item("need.to.unstack.item", "{prefix}<red>You need to unstack that item before you can use it.", "Messages", "Need-To-UnStack-Item"),

    right_click_black_scroll("right.click.black.scroll", "{prefix}<gray>Black scrolls will remove a random enchantment from your item.", "Messages", "Right-Click-Black-Scroll"),
    black_scroll_unsuccessful("right.click.black.scroll.unsuccessful", "{prefix}<red>The black scroll was unsuccessful. Please try again with another one.", "Messages", "Black-Scroll-Unsuccessful"),
    give_scroll("give.scroll", "{prefix}<gray>You have given <gold>%player% %type% <gray>scroll!", "Messages", "Give-Scroll"),
    get_scroll("get.scroll", "{prefix}<gray>You have been given a <gold>%type% <gray>scroll!", "Messages", "Get-Scroll"),

    give_lostbook("give.lostbook", "{prefix}<gray>You have given <gold>%player% %category% <gray>lostbook!", "Messages", "Give-LostBook"),
    get_lostbook("get.lostbook", "{prefix}<gray>You have been given a <gold>%category% <gray>lostbook!", "Messages", "Get-LostBook"),
    clean_lost_book("clean.lost.book", "{prefix}<gray>You have cleaned a lost book and found %found%<gray>.", "Messages", "Clean-Lost-Book"),

    book_works("book.works", "{prefix}<green>Your item loved this book and accepted it.", "Messages", "Book-Works"),
    book_failed("book.failed", "{prefix}<red>Your item must not have liked that enchantment.", "Messages", "Book-Failed"),

    give_bottle("give.bottle", "{prefix}<gray>You have given <gold>%player% %amount% <gray>exp bottle!", "Messages", "Give-Bottle"),
    get_bottle("get.bottle", "{prefix}<gray>You have been given a <gold>%amount% <gray>exp bottle!", "Messages", "Get-Bottle"),

    need_more_xp_levels("need.more.xp.levels", "{prefix}<red>You need <gold>%XP% <red>more xp level.", "Messages", "Need-More-XP-Lvls"),
    need_more_total_xp("need.more.total.xp.levels", "{prefix}<red>You need <gold>%XP% <red>more total xp.", "Messages", "Need-More-Total-XP"),
    need_more_money("need.more.money", "{prefix}<red>You are in need of <green>$%Money_Needed%<red>.", "Messages", "Need-More-Money"),

    tinker_inventory_full("tinker.inventory.full", "{prefix}<red>The inventory is full. Sell all or remove items.", "Messages", "Tinker-Inventory-Full"),
    tinker_sold_message("tinker.sold.msg", "{prefix}<gray>Thank you for trading at <gray><b>The <dark_red><b>Crazy <red><b>Tinkerer<gray>.", "Messages", "Tinker-Sold-Msg"),

    config_reload("config.reload", "{prefix}<gray>You have reloaded the Config.yml", "Messages", "Config-Reload"),
    not_an_enchantment("not.an.enchantment", "{prefix}<red>That is not an enchantment.", "Messages", "Not-An-Enchantment"),
    no_enchantments_category("category.no.valid.enchantments", "{prefix}<red>There is no enchantments included in {category}.", "Messages", "category", "no-valid-enchantments"),
    hit_enchantment_max("hit.enchantment.max", List.of(
            "{prefix}<#ff0000>That item already has the maximum amount of enchantments that you can add to it.",
            "{prefix}<#880808>Use <dark_green>/ce limit <#880808>to check the current limit on the item.",
            "{prefix}<#880808>For information on how to change the limit, read <dark_green>https://docs.crazycrew.us/docs/plugins/crazyenchantments/faq."
    ), "Hit-Enchantment-Max"),
    conflicting_enchant("conflicting.enchant", "{prefix}<gray>This enchant conflicts with one already on the item.", "Messages", "Conflicting-Enchant"),
    max_slots_unlocked("hit.slot.max", "{prefix}<red>You have already added the maximum amount of slots to this item.", "Messages", "Hit-Slot-Max"),
    applied_slot_crystal("applied.slot.crystal", "{prefix}<red>You have successfully added another slot to the item. The item now has %slot% extra slots.", "Messages", "Applied-Slot-Crystal"),

    removed_enchantment("remove.enchantment", "{prefix}<gray>You have removed the enchantment <green>%Enchantment% <gray>from this item.", "Messages", "Remove-Enchantment"),
    doesnt_have_enchantment("doesnt.have.enchantment", "{prefix}<red>Your item does not contain the enchantment <gold>%Enchantment%<red>.", "Messages", "Doesnt-Have-Enchantment"),

    get_success_dust("get.success.dust", "{prefix}<gray>You have gained <green>%amount% <gray>Success Dust.", "Messages", "Get-Success-Dust"),
    give_success_dust("give.success.dust", "{prefix}<gray>You have given <green>%amount% <gray>Success Dust to <gold>%player%<gray>.", "Messages", "Give-Success-Dust"),

    get_destroy_dust("get.destroy.dust", "{prefix}<gray>You have gained <green>%amount% <gray>Destroy Dust.", "Get-Destroy-Dust"),
    give_destroy_dust("give.destroy.dust", "{prefix}<gray>You have given <green>%amount% <gray>Destroy Dust to <gold>%player%<gray>.", "Messages", "Give-Destroy-Dust"),

    get_mystery_dust("get.mystery.dust", "{prefix}<gray>You have gained <green>%amount% <gray>Mystery Dust.", "Messages", "Get-Mystery-Dust"),
    give_mystery_dust("give.mystery.dust", "{prefix}<gray>You have given <green>%amount% <gray>Mystery Dust to <gold>%player%<gray>.", "Messages", "Give-Mystery-Book"),

    not_a_category("not.a.category", "{prefix}<gold>%category% <red>is not a category.", "Messages", "Not-A-Category"),

    item_destroyed("item.destroyed", "{prefix}<red>Oh no the destroy rate was too much for the item.", "Messages", "Item-Destroyed"),
    item_was_protected("item.was.protected", "{prefix}<red>Luckily your item was blessed with Divine Protection and did not break.", "Messages", "Item-Was-Protected"),

    give_protection_crystal("give.protection.crystal", "{prefix}<gray>You have given %player% %amount% Protection Crystals.", "Messages", "Give-Protection-Crystal"),
    get_protection_crystal("get.protection.crystal", "{prefix}<gray>You have gained %amount% Protection Crystals.", "Messages", "Get-Protection-Crystal"),

    give_scrambler_crystal("give.scrambler.crystal", "{prefix}<gray>You have given %player% %amount% <yellow><b>Grand Scramblers<gray>.", "Messages", "Give-Scrambler-Crystal"),
    get_scrambler_crystal("get.scrambler.crystal", "{prefix}<gray>You have gained %amount% <yellow><b>Grand Scramblers<gray>.", "Messages", "Get-Scrambler-Crystal"),

    give_slot_crystal("give.slot.crystal", "{prefix}<gray>You have given %player% %amount% Slot Crystals.", "Messages", "Give-Slot-Crystal"),
    get_slot_crystal("get.slot.crystal", "{prefix}<gray>You have gained %amount% Slot Crystals.", "Messages", "Get-Slot-Crystal"),

    send_enchantment_book("send.enchantment.book", "{prefix}<gray>You have sent <gold>%player% <gray>a Crazy Enchantment Book.", "Messages", "Send-Enchantment-Book"),

    not_a_gkit("not.a.gkit", "{prefix}<red>%kit% is not a GKit.", "Not-A-GKit"),
    still_in_cooldown("still.in.cooldown", "{prefix}<red>You still have %day%d %hour%h %minute%m %second%s cool-down left on %kit%<red>.", "Messages", "Still-In-Cooldown"),
    given_gkit("given.gkit", "{prefix}<gray>You have given <gold>%player%<gray> a %kit%<gray> GKit.", "Messages", "Given-GKit"),
    received_gkit("received.gkit", "{prefix}<gray>You have received a %kit%<gray> GKit.", "Messages", "Received-GKit"),
    no_gkit_permission("no.gkit.permission", "{prefix}<red>You do not have permission to use the %kit% GKit.", "Messages", "No-GKit-Permission"),
    spawned_book("spawned.book", "{prefix}<gray>You have spawned a book at <gold>%World%, %X%, %Y%, %Z%<gray>.", "Messages", "Spawned-Book"),
    reset_gkit("reset.gkit", "{prefix}<gray>You have reset %player%'s %GKit% GKit cool-down.", "Messages", "Reset-GKit"),
    gkit_not_enabled("gkitz.not.enabled", "{prefix}<red>GKitz is currently not enabled.", "Messages", "Gkitz-Not-Enabled"),

    disordered_enemy_hot_bar("disordered.enemy.hot.bar", "{prefix}<gray>Disordered enemies hot bar.", "Messages", "Disordered-Enemy-Hot-Bar"),

    enchantment_upgrade_success("enchantment.upgrade.success", "{prefix}<gray>You have just upgraded <gold>%Enchantment%<gray> to level <gold>%Level%<gray>.", "Messages", "Enchantment-Upgrade", "Success"),
    enchantment_upgrade_destroyed("enchantment.upgrade.destroyed", "{prefix}<red>Your upgrade failed and the lower level enchantment was lost.", "Messages", "Enchantment-Upgrade", "Destroyed"),

    enchantment_upgrade_failed("enchantment.upgrade.failed", "{prefix}<red>The book failed to upgrade to the item.", "Messages", "Enchantment-Upgrade", "Failed"),

    rage_building("rage.building", "{prefix}<gray>[<red><b>Rage<gray>]: <green>Keep it up, your rage is building.", "Messages", "Rage", "Building"),
    rage_cooled_down("rage.cooled.down", "{prefix}<gray>[<red><b>Rage<gray>]: <red>Your Rage has just cooled down.", "Messages", "Rage", "Cooled-Down"),
    rage_rage_up("rage.rage.up", "{prefix}<gray>[<red><b>Rage<gray>]: <gray>You are now doing <green>%Level%x <gray>Damage.", "Messages", "Rage", "Rage-Up"),
    rage_damaged("rage.damaged", "{prefix}<gray>[<red><b>Rage<gray>]: <red>You have been hurt and it broke your Rage Multiplier!", "Messages", "Rage", "Damaged"),

    invalid_item_string("invalid.item.string", "{prefix}<red>Invalid item string supplied.", "Messages", "Invalid-Item-String"),

    main_update_enchants("show.enchants.format.main", "%item% %itemEnchants%", "Messages", "Show-Enchants-Format", "Main"),
    base_update_enchants("show.enchants.format.base", "<dark_green>%enchant%<gray>: <gold>%level% ", "Messages", "Show-Enchants-Format", "Base"),

    limit_command("limit.command", List.of(
            "<black>======================================",
            "<dark_gray>[<green>CrazyEnchants<dark_gray>]: <aqua>Personal Enchantment Limit:",
            " ",
            "<gray>Bypass Limit: <gold>%bypass%",
            "<gray>Vanilla Enchantment Check: <gold>%vanilla%",
            "<gray>Max Enchantment Limit: <gold>%limit%",
            "<gray>Base Enchantment Limit: <gold>%baseLimit%",
            "<gray>Current Items Slot Crystal Limit Adjustment: <gold>%slotCrystal%",
            "<gray>Current Enchantment amount on item: <gold>%item%",
            "<gray>This item can have <gold>%canHave% <gray>enchants.",
            "<gray>You can add <gold>%space% <gray>more enchantments to this item.",
            "<red><red>Limit set in config.yml: %limitSetInConfig%",
            "<black>======================================"
    ), "Messages", "Limit-Command"),

    help("help", List.of(
            "<dark_green><b><u>Crazy Enchantments",
            "<aqua>/ce - <blue>Opens up the menu.",
            "<aqua>/tinker - <blue>Opens up the Tinkerer menu.",
            "<aqua>/blacksmith - <blue>Opens up the BlackSmith menu.",
            "<aqua>/gkitz [kit] [player] - <blue>Open the gkit menu or get a gkit.",
            "<aqua>/gkitz reset <kit> [player] - <blue>Reset a players gkit cool-down.",
            "<aqua>/ce help - <blue>Shows all crazy enchantment commands.",
            "<aqua>/ce debug - <blue>Does a small debug for some errors.",
            "<aqua>/ce info [enchantment] - <blue>Shows info on all enchantments.",
            "<aqua>/ce reload - <blue>Reloads all of the configuration FileKeys.",
            "<aqua>/ce remove <enchantment> - <blue>Removes an enchantment from the item in your hand.",
            "<aqua>/ce add <enchantment> [level] - <blue>Adds an enchantment to the item in your hand.",
            "<aqua>/ce scroll <black/white/transmog> [amount] [player] - <blue>Gives a player a scroll item.",
            "<aqua>/ce crystal [amount] [player] - <blue>Gives a player a Protection Crystal item.",
            "<aqua>/ce scrambler [amount] [player] - <blue>Gives a player a Scrambler item.",
            "<aqua>/ce dust <success/destroy/mystery> [amount] [player] [percent] - <blue>Give a player a dust item.",
            "<aqua>/ce book <enchantment> [level/min-max] [amount] [player] - <blue>Gives a player an enchantment Book.",
            "<aqua>/ce lostbook <category> [amount] [player] - <blue>Gives a player a lost book item.",
            "<aqua>/ce spawn <enchantment/category> [(level:#/min-max)/world:<world>/x:#/y:#/z:#] - <blue>Drops an enchantment book at the specific coordinates."
    ), "Messages", "Help");

    private final CrazyEnchantmentsPlugin plugin = EnchantmentProvider.api();

    private final FusionCore fusion = FusionProvider.api();

    private final ISenderAdapter senderAdapter = this.plugin.getSenderAdapter();

    private final String defaultValue;
    private final Object[] path;
    private final FusionKey id;
    private final boolean isList;

    Messages(final String id, final String defaultValue, final Object... path) {
        this.defaultValue = defaultValue;
        this.id = FusionKey.key(namespace, id);
        this.isList = false;
        this.path = path;
    }

    Messages(final String id, final List<String> defaultValue, final Object... path) {
        this.defaultValue = StringUtils.toString(defaultValue);
        this.id = FusionKey.key(namespace, id);
        this.isList = true;
        this.path = path;
    }

    public void addKey(final MessageRegistry registry, final CommentedConfigurationNode configuration, final FusionKey id) {
        final YamlMessageAdapter adapter = new YamlMessageAdapter(configuration, this.defaultValue, this.path);

        registry.addKey(
                id,
                this.id,
                adapter
        );
    }

    public void migrateKey(final MessageRegistry registry, final CommentedConfigurationNode configuration, final FusionKey id) {
        final YamlMessageAdapter adapter = new YamlMessageAdapter(configuration, this.defaultValue, this.path);

        final String value = adapter.getValue();

        if (this.isList) {
            final List<String> lines = new ArrayList<>();

            for (final String line : value.split("\n")) {
                lines.add(this.fusion.convert(line.startsWith("{prefix}") ? line : "{prefix}%s".formatted(line), true));
            }

            ConfigUtils.setNode(configuration, List.class, lines, this.path);
        } else {
            ConfigUtils.setNode(configuration, String.class, this.fusion.convert(value.startsWith("{prefix}") ? value : "{prefix}%s".formatted(value), true), this.path);
        }

        addKey(registry, configuration, id);
    }

    public void sendMessage(final Audience audience, final Map<String, String> placeholders) {
        this.senderAdapter.sendMessage(audience, this.id, placeholders);
    }

    public void sendMessage(final Audience audience, final String placeholder, final String value) {
        sendMessage(audience, Map.of(placeholder, value));
    }

    public void sendMessage(final Audience audience) {
        sendMessage(audience, Map.of());
    }

    public String getMessage(final Audience audience, final Map<String, String> placeholders) {
        return this.senderAdapter.getMessage(audience, this.id, placeholders);
    }

    public String getMessage(final Audience audience, final String placeholder, final String value) {
        return getMessage(audience, Map.of(placeholder, value));
    }

    public String getMessage(final Audience audience) {
        return this.senderAdapter.getMessage(audience, this.id);
    }

    public FusionKey getKey() {
        return this.id;
    }
}