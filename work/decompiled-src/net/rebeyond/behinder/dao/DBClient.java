/*
 * Decompiled with CFR 0.153-SNAPSHOT (d6f6758-dirty).
 */
package net.rebeyond.behinder.dao;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;

public class DBClient {
    private static final String Class_Name = "org.sqlite.JDBC";
    private static String DB_PATH = "data.db";
    private static String DB_URL = "jdbc:sqlite:" + DB_PATH;
    private static Connection connection = null;

    public static Connection getConnection() throws Exception {
        if (connection == null) {
            DB_PATH = "./" + DB_PATH;
            DB_URL = "jdbc:sqlite:" + DB_PATH;
            if (!new File(DB_PATH).exists()) {
                throw new Exception("\u6570\u636e\u5e93\u6587\u4ef6\u4e22\u5931\uff0c\u65e0\u6cd5\u542f\u52a8\u3002");
            }
            Class.forName(Class_Name);
            connection = DriverManager.getConnection(DB_URL);
            connection.setAutoCommit(true);
            return connection;
        }
        return connection;
    }
}

