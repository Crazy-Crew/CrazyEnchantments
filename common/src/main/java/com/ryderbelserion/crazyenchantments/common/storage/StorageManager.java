package com.ryderbelserion.crazyenchantments.common.storage;

import com.ryderbelserion.crazyenchantments.common.CrazyEnchantmentsPlugin;
import com.ryderbelserion.crazyenchantments.common.storage.impl.sql.local.SqliteFactory;
import org.jspecify.annotations.NonNull;

public class StorageManager {

    private final CrazyEnchantmentsPlugin plugin;

    public StorageManager(@NonNull final CrazyEnchantmentsPlugin plugin) {
        this.plugin = plugin;
    }

    public StorageHolder init() {
        return new StorageHolder(new SqliteFactory(this.plugin, this.plugin.getDataPath())).init();
    }
}