package com.ryderbelserion.crazyenchantments.common;

import com.ryderbelserion.crazyenchantments.common.api.EnchantmentProvider;
import com.ryderbelserion.crazyenchantments.common.api.enums.messages.Messages;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import com.ryderbelserion.crazyenchantments.common.api.sender.ISenderAdapter;
import com.ryderbelserion.crazyenchantments.common.storage.StorageHolder;
import com.ryderbelserion.crazyenchantments.common.storage.StorageManager;
import com.ryderbelserion.crazyenchantments.common.storage.cache.CacheManager;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.api.objects.FusionKey;
import com.ryderbelserion.fusion.core.FusionCore;
import com.ryderbelserion.fusion.core.registry.locale.MessageRegistry;
import com.ryderbelserion.fusion.files.FileManager;
import org.jspecify.annotations.NonNull;
import org.spongepowered.configurate.CommentedConfigurationNode;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;

public abstract class CrazyEnchantmentsPlugin<C, S, F extends FusionCore<S>> {

    public static final UUID CONSOLE_UUID = new UUID(0, 0);
    public static final String CONSOLE_NAME = "Console";
    public static final String namespace = "crazyenchantments";

    protected final Path path;
    protected final F fusion;

    public CrazyEnchantmentsPlugin(@NonNull final F fusion, @NonNull final Path path) {
        this.fusion = fusion;
        this.path = path;
    }

    public abstract ISenderAdapter<C, S> getSenderAdapter();

    // temporary
    public abstract <T extends AbstractCooldown> T mapCooldown(final long timestamp);

    public abstract <T extends AbstractKit> T mapKit(final String name);

    protected StorageHolder storageHolder;
    protected CacheManager cacheManager;
    protected FileManager fileManager;

    public void loadMessages() {
        final List<Path> paths = this.fileManager.getFilesByPath(this.path.resolve("locale"), ".yml");

        paths.add(this.path.resolve("Messages.yml")); // add to list

        final MessageRegistry registry = this.fusion.getMessageRegistry();

        registry.init(action -> {
            for (final Path path : paths) {
                this.fileManager.getYamlFile(path).ifPresentOrElse(customFile -> {
                    final String fileName = customFile.getName();

                    final FusionKey key = FusionKey.key(namespace, fileName.equalsIgnoreCase("Messages.yml") ? "default" : fileName.toLowerCase());

                    final CommentedConfigurationNode configuration = customFile.getConfig();

                    for (final Messages message : Messages.values()) {
                        message.addKey(action, configuration, key);
                    }
                }, () -> this.fusion.log(Level.info, "Path %s not found in cache.".formatted(path)));
            }
        });
    }

    public void init() {
        this.fusion.init().post();

        if (Files.exists(this.path.resolve("BlockList.yml"))) {
            try {
                Files.move(this.path.resolve("BlockList.yml"), this.path.resolve("blocks").resolve("blast.yml"), StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException exception) {
                this.fusion.log(true, Level.error, "Failed to move BlockList.yml to blocks/blast.yml!", exception);
            }
        }

        this.fileManager = this.fusion.getFileRegistry();

        this.cacheManager = new CacheManager(this);

        this.storageHolder = new StorageManager(this).init();

        EnchantmentProvider.register(this);
    }

    public void reload() {
        this.fusion.reload();

        this.fileManager.refresh(false);

        loadMessages();
    }

    public void stop() {
        this.storageHolder.stop();
    }

    public @NonNull final FileManager getFileManager() {
        return this.fileManager;
    }

    public @NonNull final Path getDataPath() {
        return this.path;
    }

    public @NonNull F getFusion() {
        return this.fusion;
    }

    public @NonNull CacheManager getCacheManager() {
        return this.cacheManager;
    }

    public @NonNull StorageHolder getHolder() {
        return this.storageHolder;
    }
}