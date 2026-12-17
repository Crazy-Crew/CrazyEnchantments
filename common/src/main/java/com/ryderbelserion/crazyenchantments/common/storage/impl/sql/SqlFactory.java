package com.ryderbelserion.crazyenchantments.common.storage.impl.sql;

import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractCooldown;
import com.ryderbelserion.crazyenchantments.common.api.objects.AbstractKit;
import com.ryderbelserion.crazyenchantments.common.storage.cache.CacheManager;
import com.ryderbelserion.crazyenchantments.common.storage.impl.ConnectionFactory;
import com.ryderbelserion.fusion.api.exceptions.FusionException;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.jspecify.annotations.NonNull;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

//todo() create a read only cache later.
public abstract class SqlFactory extends ConnectionFactory {

    private final CrazyEnchantmentsPlugin plugin;
    private final CacheManager cacheManager;

    public SqlFactory(@NonNull final CrazyEnchantmentsPlugin plugin) {
        this.cacheManager = plugin.getCacheManager();
        this.plugin = plugin;
    }

    protected final String create_kits_table = "create table if not exists gkitz(%s, %s, %s)".formatted("player_uuid varchar(36) not null", "kit_name varchar(36) not null", "countdown bigint not null");

    protected HikariDataSource source;

    public abstract @NonNull HikariConfig getConfig();

    @Override
    public void addKitCooldown(final UUID uuid, final AbstractKit kit) {
        if (hasKitCooldown(uuid, kit)) { // do not add again.
            return;
        }

        CompletableFuture.runAsync(() -> {
            try (final Connection connection = getConnection(); final PreparedStatement statement = connection.prepareStatement("insert into gkitz(player_uuid, kit_name, countdown) values(?, ?, ?)")) {
                final long cooldown = kit.getCooldown();

                statement.setQueryTimeout(10);

                statement.setString(1, uuid.toString());
                statement.setString(2, kit.getTinyName());
                statement.setLong(3, cooldown);

                int rows = statement.executeUpdate();

                if (rows > 0) {
                    this.cacheManager.addCooldown(uuid, kit, this.plugin.mapCooldown(cooldown));
                }
            } catch (final Exception exception) {
                exception.printStackTrace();
            }
        }).orTimeout(10, TimeUnit.SECONDS);
    }

    @Override
    public <T extends AbstractCooldown> T getKitCooldown(final UUID uuid, final AbstractKit kit) {
        if (this.cacheManager.hasCooldown(uuid, kit)) { // check if in cache first, shouldn't change very often.
            return (T) this.cacheManager.getCooldown(uuid, kit);
        }

        final long cooldown = CompletableFuture.supplyAsync(() -> {
            long value = 0;

            try (final Connection connection = getConnection(); final PreparedStatement statement = connection.prepareStatement("select countdown from gkitz where player_uuid=? and kit_name=?")) {
                statement.setString(1, uuid.toString());
                statement.setString(2, kit.getTinyName());

                final ResultSet resultSet = statement.executeQuery();

                while (resultSet.next()) {
                    value = resultSet.getLong("countdown");
                }
            } catch (final Exception exception) {
                exception.printStackTrace();
            }

            return value;
        }).join();

        final AbstractCooldown index = this.plugin.mapCooldown(cooldown);

        if (cooldown > 0) { // add cooldown just in case someone does something weird, it doesn't overwrite existing values.
            this.cacheManager.addCooldown(uuid, kit, index);
        }

        return (T) index;
    }

    @Override
    public boolean isKitCooldownExpired(final UUID uuid, final AbstractKit kit) {
        if (!hasKitCooldown(uuid, kit)) {
            return true;
        }

        final AbstractCooldown cooldown = getKitCooldown(uuid, kit);

        return cooldown.isExpired();
    }

    @Override
    public boolean hasKitCooldown(final UUID uuid, final AbstractKit kit) {
        if (this.cacheManager.hasCooldown(uuid, kit)) {
            return true;
        }

        return CompletableFuture.supplyAsync(() -> { // do not add to cache here manually, might not want it cached here... could lead to weird conditions elsewhere
            boolean hasCooldown = false;

            try (final Connection connection = getConnection(); final PreparedStatement statement = connection.prepareStatement("select 1 from gkitz where player_uuid=? and kit_name=?")) {
                statement.setString(1, uuid.toString());
                statement.setString(2, kit.getTinyName());

                hasCooldown = statement.executeQuery().next();
            } catch (final Exception ignored) {
                // ignored, it'll default to false if it fails to find anything.
            }

            return hasCooldown;
        }).join();
    }

    @Override
    public void removeKitCooldown(final UUID uuid, final AbstractKit kit) {
        CompletableFuture.runAsync(() -> {
            try (final Connection connection = getConnection(); final PreparedStatement statement = connection.prepareStatement("delete from gkitz where player_uuid=? and kit_name=?")) {
                statement.setQueryTimeout(10);

                statement.setString(1, uuid.toString());
                statement.setString(2, kit.getTinyName());

                final int rows = statement.executeUpdate();

                if (rows > 0) {
                    this.cacheManager.removeCooldown(uuid, kit);
                }
            } catch (final Exception exception) {
                exception.printStackTrace();
            }
        }).orTimeout(10, TimeUnit.SECONDS);
    }

    @Override
    public void init() {
        this.source = new HikariDataSource(getConfig());

        CompletableFuture.runAsync(() -> {
           try (final Connection connection = getConnection()) {
               connection.setAutoCommit(false);

               try (final Statement statement = connection.createStatement()) {
                   statement.executeBatch();

                   statement.addBatch(this.create_kits_table);

                   statement.addBatch(index("idx_kit_name", "gkitz", "kit_name"));
                   statement.addBatch(index("idx_player_uuid", "gkitz", "player_uuid"));

                   statement.executeBatch();

                   connection.commit();
               } catch (final SQLException exception) {
                   connection.rollback();

                   //todo() log rollback
               } finally {
                   connection.setAutoCommit(true);
               }
           } catch (final SQLException exception) { //todo() custom logger
               exception.printStackTrace();
           }
        }).orTimeout(10, TimeUnit.SECONDS); // 10 second timeout.
    }

    @Override
    public @NonNull Connection getConnection() throws SQLException {
        if (this.source.isClosed()) {
            throw new FusionException("Failed to get connection from pool. (Source returned closed)");
        }

        return this.source.getConnection();
    }

    @Override
    public void stop() {
        if (this.source == null) {
            return;
        }

        this.source.close();
    }

    @Override
    public String index(final String id, final String table, final String field) {
        return "create index if not exists %s on %s(%s)".formatted(id, table, field);
    }
}