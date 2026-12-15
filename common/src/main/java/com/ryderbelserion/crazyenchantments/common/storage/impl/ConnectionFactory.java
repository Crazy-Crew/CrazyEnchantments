package com.ryderbelserion.crazyenchantments.common.storage.impl;

import com.ryderbelserion.crazyenchantments.common.api.storage.AbstractUserHolder;
import org.jspecify.annotations.NonNull;
import java.sql.Connection;
import java.sql.SQLException;

public abstract class ConnectionFactory implements AbstractUserHolder {

    public abstract @NonNull Connection getConnection() throws SQLException;

    public abstract @NonNull String url();

    public abstract String index(final String id, final String table, final String field);

    public abstract void init();

    public abstract void stop();

}