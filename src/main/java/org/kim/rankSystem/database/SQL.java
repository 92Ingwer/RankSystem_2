package org.kim.rankSystem.database;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.kim.rankSystem.utility.FileUtil;

import java.io.File;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;

public class SQL {
    public static final File DB = new File(FileUtil.MAIN_DIR, "database.json");

    @Getter
    public Connection con;

    private String host = "";
    private String database = "";
    private String user = "";
    private String password = "";
    private String autoconnect = "";

    public SQL(String host, String database, String user, String password, String autoconnect) {
        if (password.equalsIgnoreCase("none")) {
            Bukkit.getLogger().severe("[RankSystem] database.json wurde noch nicht eingerichtet!");
            Bukkit.getLogger().severe("[RankSystem] Plugin wird deaktiviert. Editiere die Datei und starte den Server neu.");
            return;
        }
        this.host = host;
        this.database = database;
        this.user = user;
        this.password = password;
        this.autoconnect = autoconnect;
        connect();
    }

    private void connect() {
        try {
            con = DriverManager.getConnection("jdbc:mysql://" + host + ":3306/" + database + "?autoReconnect=" + autoconnect, user, password);
            initTables();
            Bukkit.getLogger().info("[RankSystem-SQL] Established database connection!");
        } catch (SQLException e) {
            Bukkit.getLogger().info("[RankSystem-SQL] Error when trying to establish connection!");
            e.printStackTrace();
        }
    }

    public void close() {
        try {
            con.close();
            Bukkit.getLogger().info("[RankSystem-SQL] Closed database connection!");
        } catch (SQLException e) {
            Bukkit.getLogger().info("[RankSystem-SQL] Error when trying to close connection!");
        }
    }
    private void initTables() {
        try {
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS permissions (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(100) NOT NULL UNIQUE)");
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS players (uuid CHAR(36) PRIMARY KEY, name VARCHAR(16) NOT NULL)");
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS groups (id INT AUTO_INCREMENT PRIMARY KEY, name VARCHAR(32) NOT NULL UNIQUE, prefix VARCHAR(64) NOT NULL, priority INT NOT NULL DEFAULT 0)");
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS player_group (player_uuid CHAR(36) PRIMARY KEY, group_id INT NOT NULL, expires_at DATETIME NULL, FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE, FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE)");
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS group_permissions (group_id INT NOT NULL, permission_id INT NOT NULL, PRIMARY KEY (group_id, permission_id), FOREIGN KEY (group_id) REFERENCES groups(id) ON DELETE CASCADE, FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE)");
            con.createStatement().executeUpdate("CREATE TABLE IF NOT EXISTS player_permissions (player_uuid CHAR(36) NOT NULL, permission_id INT NOT NULL, PRIMARY KEY (player_uuid, permission_id), FOREIGN KEY (player_uuid) REFERENCES players(uuid) ON DELETE CASCADE, FOREIGN KEY (permission_id) REFERENCES permissions(id) ON DELETE CASCADE)");
            con.createStatement().executeUpdate("INSERT INTO groups (id, name, prefix, priority) SELECT 1, 'default', '<gray>[Default]</gray>', 0 WHERE NOT EXISTS (SELECT 1 FROM groups WHERE id = 1)");
        } catch (SQLException e) {
            Bukkit.getLogger().info("[RankSystem-SQL] Error when trying to create database tables!");
            e.printStackTrace();
        }
    }
    public static void initConfig() {
        if (!DB.exists()) {
            FileUtil.createFile("database");
            HashMap<String, String> values = new HashMap<>() {{
                put("host", "localhost");
                put("database", "tableName");
                put("user", "user");
                put("password", "none");
            }};
            FileUtil.write(DB, values);
        }
    }
}
