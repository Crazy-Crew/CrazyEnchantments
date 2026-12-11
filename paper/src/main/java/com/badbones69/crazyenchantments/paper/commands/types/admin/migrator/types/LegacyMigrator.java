package com.badbones69.crazyenchantments.paper.commands.types.admin.migrator.types;

import com.badbones69.crazyenchantments.paper.api.builders.types.MenuManager;
import com.badbones69.crazyenchantments.paper.api.builders.types.blacksmith.BlackSmithManager;
import com.badbones69.crazyenchantments.paper.api.builders.types.gkitz.KitsManager;
import com.badbones69.crazyenchantments.paper.api.utils.LegacyColors;
import com.badbones69.crazyenchantments.paper.commands.types.admin.migrator.enums.MigrationType;
import com.badbones69.crazyenchantments.paper.commands.types.admin.migrator.types.interfaces.IMigrator;
import com.ryderbelserion.common.api.enums.Files;
import com.ryderbelserion.common.api.enums.messages.Messages;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.api.objects.FusionKey;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

import static com.ryderbelserion.common.CrazyEnchantmentsPlugin.namespace;

public class LegacyMigrator extends IMigrator {

    private static final Pattern SECTION_ESCAPE = Pattern.compile("\\\\(?:u00[aA]7|x[aA]7)");

    public LegacyMigrator(@NonNull final CommandSender sender) {
        super(sender, MigrationType.LEGACY_TO_MINIMESSAGE);
    }

    @Override
    public void init() {
        final List<String> failed = new ArrayList<>();
        final List<String> success = new ArrayList<>();

        final List<Path> paths = this.fileManager.getFilesByPath(this.path.resolve("locale"), ".yml");

        paths.add(this.path.resolve("Messages.yml")); // add to list

        this.messageRegistry.init(action -> {
            for (final Path path : paths) {
                this.fileManager.getYamlFile(path).ifPresentOrElse(customFile -> {
                    final String fileName = customFile.getFileName();

                    final FusionKey key = FusionKey.key(namespace, fileName.equalsIgnoreCase("Messages.yml") ? "default" : fileName.toLowerCase());

                    final CommentedConfigurationNode configuration = customFile.getConfiguration();

                    for (final Messages message : Messages.values()) {
                        message.migrateKey(action, configuration, key);
                    }

                    customFile.save();

                    success.add("<green>⤷ " + fileName);
                }, () -> {
                    this.fusion.log(Level.info, "Path %s not found in cache.".formatted(path));

                    failed.add("<red>⤷ " + path);
                });
            }
        });

        boolean changed = false;

        for (final Files file : List.of(Files.CONFIG, Files.ENCHANTMENTS, Files.ENCHANTMENT_TYPES, Files.GKITZ, Files.TINKER)) {
            final Path location = file.getPath();
            final String fileName = location.getFileName().toString();

            try {
                final String content = java.nio.file.Files.readString(location);
                final String converted = convert(content);

                if (!converted.equals(content)) {
                    final Path backup = location.resolveSibling(fileName + ".legacy-backup");

                    if (java.nio.file.Files.notExists(backup)) {
                        java.nio.file.Files.copy(location, backup);
                    }

                    final Path temporary = location.resolveSibling(fileName + ".tmp");

                    java.nio.file.Files.writeString(temporary, converted);
                    java.nio.file.Files.move(temporary, location, StandardCopyOption.REPLACE_EXISTING);

                    this.fileManager.reloadFile(location);

                    changed = true;
                }

                success.add("<green>⤷ " + fileName);
            } catch (final CharacterCodingException exception) {
                this.plugin.getComponentLogger().warn("{} is not saved as UTF-8 and was left as it is", fileName);

                failed.add("<red>⤷ " + fileName);
            } catch (final IOException | RuntimeException exception) {
                this.plugin.getComponentLogger().warn("Failed to convert the legacy color codes of {}", fileName, exception);

                failed.add("<red>⤷ " + fileName);
            }
        }

        if (changed) {
            for (final Player player : this.plugin.getServer().getOnlinePlayers()) {
                this.crazyManager.backupCEPlayer(player);
            }

            this.platform.reload();

            MenuManager.load();

            this.crazyManager.load();

            BlackSmithManager.load();

            KitsManager.load();
        }

        final int convertedFiles = success.size();
        final int failedFiles = failed.size();

        final List<String> files = new ArrayList<>(failedFiles + convertedFiles);

        files.addAll(failed);
        files.addAll(success);

        sendMessage(files, convertedFiles, failedFiles, true);
    }

    /**
     * Replaces the legacy color codes in the text values of a YAML document and returns the document with every
     * other character unchanged: keys, comments, anchors, numbers and layout. The values of an {@code Item} or
     * {@code Enchantment-Book-Item} key and everything below a {@code Commands} key are left as they are.
     *
     * @throws YAMLException if {@code content}, or the converted document, is not valid YAML
     */
    private @NonNull String convert(@NonNull final String content) {
        final Yaml yaml = new Yaml(new LoaderOptions());
        final Node root = yaml.compose(new StringReader(content));

        if (root == null) return content;

        final int offset = content.startsWith("\uFEFF") ? 1 : 0;
        final boolean simple = content.codePointCount(0, content.length()) == content.length();
        final List<ScalarNode> scalars = new ArrayList<>();

        collect(root, "", scalars, Collections.newSetFromMap(new IdentityHashMap<>()));

        scalars.sort(Comparator.comparingInt((ScalarNode scalar) -> scalar.getStartMark().getIndex()).reversed());

        final StringBuilder output = new StringBuilder(content);

        for (final ScalarNode scalar : scalars) {
            final int start = offset + position(content, offset, scalar.getStartMark().getIndex(), simple);
            final int end = offset + position(content, offset, scalar.getEndMark().getIndex(), simple);

            String text = content.substring(start, end);

            if (scalar.getScalarStyle() == DumperOptions.ScalarStyle.DOUBLE_QUOTED) {
                text = SECTION_ESCAPE.matcher(text).replaceAll("\u00A7");
            }

            output.replace(start, end, LegacyColors.toMiniMessage(text));
        }

        final String converted = output.toString();

        yaml.compose(new StringReader(converted));

        return converted;
    }

    private void collect(final Node node, final String key, final List<ScalarNode> scalars, final Set<Node> seen) {
        if (!seen.add(node)) return;

        switch (node) {
            case MappingNode mapping -> {
                for (final NodeTuple tuple : mapping.getValue()) {
                    final String name = tuple.getKeyNode() instanceof ScalarNode scalar ? scalar.getValue() : "";

                    if (name.equalsIgnoreCase("Commands")) continue;

                    collect(tuple.getValueNode(), name, scalars, seen);
                }
            }

            case SequenceNode sequence -> sequence.getValue().forEach(child -> collect(child, key, scalars, seen));

            case ScalarNode scalar -> {
                if (scalar.getTag().equals(Tag.STR) && !key.equalsIgnoreCase("Item")
                        && !key.equalsIgnoreCase("Enchantment-Book-Item")) {
                    scalars.add(scalar);
                }
            }

            default -> {}
        }
    }

    private int position(final String content, final int offset, final int index, final boolean simple) {
        return simple ? index : content.offsetByCodePoints(offset, index) - offset;
    }
}
