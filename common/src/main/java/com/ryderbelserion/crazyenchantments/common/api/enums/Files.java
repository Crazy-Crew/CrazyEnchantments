package com.ryderbelserion.crazyenchantments.common.api.enums;

import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.api.exceptions.FusionException;
import com.ryderbelserion.fusion.core.FusionCore;
import com.ryderbelserion.fusion.files.FileManager;
import com.ryderbelserion.fusion.files.enums.FileAction;
import com.ryderbelserion.fusion.files.enums.FileType;
import com.ryderbelserion.fusion.files.types.LogCustomFile;
import com.ryderbelserion.fusion.files.types.YamlCustomFile;
import org.jspecify.annotations.NullMarked;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

@NullMarked
public enum Files {

    CONFIG("config.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    HEADMAP("HeadMap.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    ENCHANTMENTS("Enchantments.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    GKITZ("GKitz.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    MESSAGES("Messages.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    ENCHANTMENT_TYPES("Enchantment-Types.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),
    TINKER("Tinker.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE)),

    crops("crops.yml", "blocks", FileType.YAML, List.of(FileAction.EXTRACT_FROM_FOLDER)),
    blast("blast.yml", "blocks", FileType.YAML, List.of(FileAction.EXTRACT_FROM_FOLDER)),

    SUPPORT("support.yml", FileType.YAML, List.of(FileAction.EXTRACT_FILE));

    private final FusionCore fusion = FusionProvider.api();

    private final Path dataPath = this.fusion.getDataPath();

    private final FileManager fileManager = this.fusion.getFileRegistry();

    private final List<FileAction> actions;
    private final FileType fileType;
    private final Path path;

    Files(final String fileName, final String folder, final FileType fileType, final List<FileAction> actions) {
        this.path = this.dataPath.resolve(folder).resolve(fileName);
        this.fileType = fileType;
        this.actions = actions;
    }

    Files(final String fileName, final FileType fileType, final List<FileAction> actions) {
        this.path = this.dataPath.resolve(fileName);
        this.fileType = fileType;
        this.actions = actions;
    }

    public final CommentedConfigurationNode getConfiguration() {
        return getYamlCustomFile().getConfig();
    }

    public final YamlCustomFile getYamlCustomFile() {
        final Optional<YamlCustomFile> customFile = this.fileManager.getYamlFile(this.path);

        if (customFile.isEmpty()) {
            throw new FusionException("Could not find custom file for " + this.path);
        }

        return customFile.get();
    }

    public final LogCustomFile getLogCustomFile() {
        final Optional<LogCustomFile> customFile = this.fileManager.getLogFile(this.path);

        if (customFile.isEmpty()) {
            throw new FusionException("Could not find custom file for " + this.path);
        }

        return customFile.get();
    }

    public final boolean hasCustomFile() {
        return this.fileManager.hasFile(this.path);
    }

    public final void load() {
        if (this.actions.contains(FileAction.DELETE_FILE)) {
            try {
                java.nio.file.Files.deleteIfExists(this.path);
            } catch (final IOException exception) {
                this.fusion.log(Level.error, "Failed to delete: %s", exception, this.path);
            }
        }

        this.fileManager.addFile(this.path, this.fileType, action -> {
            for (final FileAction index : this.actions) {
                action.addAction(index);
            }
        });
    }

    public final void reload() {
        if (this.actions.contains(FileAction.DELETE_FILE)) {
            try {
                java.nio.file.Files.deleteIfExists(this.path);
            } catch (final IOException exception) {
                this.fusion.log(Level.error, "Failed to delete: %s", exception, this.path);
            }
        }

        this.fileManager.addFile(this.path, this.fileType, action -> {
            for (final FileAction index : this.actions) {
                action.addAction(index);
            }

            action.addAction(FileAction.RELOAD_FILE);
        });
    }

    public final void save() {
        this.fileManager.saveFile(this.path);
    }

    public final FileType getFileType() {
        return this.fileType;
    }

    public final Path getPath() {
        return this.path;
    }

    public final boolean exists() {
        return java.nio.file.Files.exists(this.path);
    }
}