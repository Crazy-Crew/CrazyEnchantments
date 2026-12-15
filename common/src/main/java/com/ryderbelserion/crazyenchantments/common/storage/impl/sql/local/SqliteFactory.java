package com.ryderbelserion.crazyenchantments.common.storage.impl.sql.local;

import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.storage.impl.sql.SqlFactory;
import com.ryderbelserion.fusion.api.FusionProvider;
import com.ryderbelserion.fusion.api.enums.Level;
import com.ryderbelserion.fusion.core.FusionCore;
import com.zaxxer.hikari.HikariConfig;
import org.jspecify.annotations.NullMarked;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

@NullMarked
public final class SqliteFactory extends SqlFactory {

    private final FusionCore fusion = FusionProvider.api();

    private final Path path;

    public SqliteFactory(final CrazyEnchantmentsPlugin plugin, final Path path) {
        super(plugin);

        this.path = path.resolve("crazyenchantments.db");
    }

    @Override
    public String url() {
        return "jdbc:sqlite:" + this.path.toFile().getAbsolutePath();
    }

    @Override
    public void init() {
        if (Files.notExists(this.path)) {
            try {
                final Path parent = this.path.getParent();

                if (Files.notExists(parent)) {
                    Files.createDirectory(parent);
                }

                Files.createFile(this.path);
            } catch (final IOException exception) {
                this.fusion.log(true, Level.error, "<red>Failed to create the file %s. (<gold>%s</gold>)", this.path, exception.getMessage() != null ? exception.getMessage() : "N/A");
            }
        }

        super.init();
    }

    @Override
    public HikariConfig getConfig() {
        final HikariConfig config = new HikariConfig();

        config.setJdbcUrl(url());
        config.setMaximumPoolSize(5);
        config.setConnectionInitSql("PRAGMA foreign_keys = ON;");

        return config;
    }
}