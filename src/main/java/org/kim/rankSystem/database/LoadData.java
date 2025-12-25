package org.kim.rankSystem.database;

import org.kim.rankSystem.RankSystem;
import org.kim.rankSystem.objects.Group;
import org.kim.rankSystem.objects.PlayerRank;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

public class LoadData {

    public static List<Group> loadedGroups = new ArrayList<>();
    public static List<String> loadedPermissions = new ArrayList<>();
    public static HashMap<UUID, PlayerRank> playerRankHashMap = new HashMap<>();

    private static Connection con = RankSystem.getSql().getCon();


    public CompletableFuture<Void> loadAllGroupsAsync() {
        return CompletableFuture.runAsync(() -> {
            loadedGroups.clear();
            String groupSql = "SELECT id, name, prefix, priority FROM groups";
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(groupSql)) {
                while (rs.next()) {
                    Group group = new Group();
                    group.setId(rs.getInt("id"));
                    group.setName(rs.getString("name"));
                    group.setPrefix(rs.getString("prefix"));
                    group.setPriority(rs.getInt("priority"));
                    loadedGroups.add(group);
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
            String permSql = "SELECT p.name FROM group_permissions gp JOIN permissions p ON gp.permission_id = p.id WHERE gp.group_id = ?";
            try (PreparedStatement st = con.prepareStatement(permSql)) {
                for (Group group : loadedGroups) {
                    st.setInt(1, group.getId());
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) {
                            group.getPermissions().add(rs.getString("name"));
                        }
                    }
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        }).exceptionally(ex -> {
            ex.printStackTrace();
            return null;
        });
    }

    public CompletableFuture<Void> addGroup(String name, String prefix, int priority) {
        return CompletableFuture.runAsync(() -> {
            String sql = "INSERT INTO groups (name, prefix, priority) VALUES (?, ?, ?)";
            try (PreparedStatement st = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                st.setString(1, name);
                st.setString(2, prefix);
                st.setInt(3, priority);
                st.executeUpdate();

                try (ResultSet keys = st.getGeneratedKeys()) {
                    if (keys.next()) {
                        Group group = new Group();
                        group.setId(keys.getInt(1));
                        group.setName(name);
                        group.setPrefix(prefix);
                        group.setPriority(priority);
                        loadedGroups.add(group);
                    }
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Void> editGroup(int groupId, String name, String prefix, int priority) {
        return CompletableFuture.runAsync(() -> {
            String sql = "UPDATE groups SET name = ?, prefix = ?, priority = ? WHERE id = ?";
            try (PreparedStatement st = con.prepareStatement(sql)) {
                st.setString(1, name);
                st.setString(2, prefix);
                st.setInt(3, priority);
                st.setInt(4, groupId);
                st.executeUpdate();

                for (Group g : loadedGroups) {
                    if (g.getId() == groupId) {
                        g.setName(name);
                        g.setPrefix(prefix);
                        g.setPriority(priority);
                        break;
                    }
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Void> deleteGroup(int groupId) {
        return CompletableFuture.runAsync(() -> {
            loadedGroups.removeIf(g -> g.getId() == groupId);
            try (PreparedStatement st = con.prepareStatement("DELETE FROM groups WHERE id = ?")) {
                st.setInt(1, groupId);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<PlayerRank> loadPlayerData(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Integer groupId = null;
                LocalDateTime expiration = null;

                String sql = "SELECT group_id, expires_at FROM player_group WHERE player_uuid = ?AND (expires_at IS NULL OR expires_at > NOW())";

                try (PreparedStatement st = con.prepareStatement(sql)) {
                    st.setString(1, uuid.toString());
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) {
                            groupId = rs.getInt("group_id");
                            Timestamp ts = rs.getTimestamp("expires_at");
                            if (ts != null) expiration = ts.toLocalDateTime();
                        }
                    }
                }
                Integer finalGroupId = groupId;
                Group group = loadedGroups.stream().filter(g -> g.getId() == finalGroupId).findFirst().orElseThrow();
                List<String> extraPerms = new ArrayList<>();
                String permSql = "SELECT p.name FROM player_permissions pp JOIN permissions p ON pp.permission_id = p.id WHERE pp.player_uuid = ?";

                try (PreparedStatement st = con.prepareStatement(permSql)) {
                    st.setString(1, uuid.toString());
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) {
                            extraPerms.add(rs.getString("name"));
                        }
                    }
                }
                PlayerRank rank = new PlayerRank(group, expiration, extraPerms);
                playerRankHashMap.put(uuid, rank);
                return rank;
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Void> addNewPlayer(UUID uuid, String name) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("INSERT INTO players (uuid, name) VALUES (?, ?)")) {
                st.setString(1, uuid.toString());
                st.setString(2, name);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }

            try (PreparedStatement st = con.prepareStatement("INSERT INTO player_group (player_uuid, group_id) VALUES (?, ?)")) {
                st.setString(1, uuid.toString());
                st.setInt(2, 1);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Boolean> existsPlayer(UUID uuid) {
        return CompletableFuture.supplyAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("SELECT 1 FROM players WHERE uuid = ?")) {
                st.setString(1, uuid.toString());
                try (ResultSet rs = st.executeQuery()) {
                    return rs.next();
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }


    public CompletableFuture<Integer> addPermissionIfNotExists(String permission) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                try (PreparedStatement st = con.prepareStatement("SELECT id FROM permissions WHERE name = ?")) {
                    st.setString(1, permission);
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) return rs.getInt("id");
                    }
                }

                try (PreparedStatement st = con.prepareStatement("INSERT INTO permissions (name) VALUES (?)", Statement.RETURN_GENERATED_KEYS)) {
                    st.setString(1, permission);
                    st.executeUpdate();
                    try (ResultSet rs = st.getGeneratedKeys()) {
                        rs.next();
                        return rs.getInt(1);
                    }
                }

            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Void> addPermissionToGroup(int groupId, String permission) {
        return addPermissionIfNotExists(permission).thenAccept(permissionId -> {
            try (PreparedStatement st = con.prepareStatement("INSERT IGNORE INTO group_permissions (group_id, permission_id) VALUES (?, ?)")) {
                st.setInt(1, groupId);
                st.setInt(2, permissionId);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

    public CompletableFuture<Void> addPermissionToPlayer(UUID uuid, String permission) {
        return addPermissionIfNotExists(permission).thenAccept(permissionId -> {
            try (PreparedStatement st = con.prepareStatement("INSERT IGNORE INTO player_permissions (player_uuid, permission_id) VALUES (?, ?)")) {
                st.setString(1, uuid.toString());
                st.setInt(2, permissionId);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<Void> loadAllPermissions() {
        return CompletableFuture.runAsync(() -> {
            loadedPermissions.clear();
            String sql = "SELECT name FROM permissions";
            try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {
                while (rs.next()) {
                    loadedPermissions.add(rs.getString("name"));
                }
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<Void> removePermissionFromGroup(int groupId, String permission) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("DELETE gp FROM group_permissions gp JOIN permissions p ON gp.permission_id = p.id WHERE gp.group_id = ? AND p.name = ?")) {
                st.setInt(1, groupId);
                st.setString(2, permission);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<Void> removePermissionFromPlayer(UUID uuid, String permission) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("DELETE pp FROM player_permissions pp JOIN permissions p ON pp.permission_id = p.id WHERE pp.player_uuid = ? AND p.name = ?")) {
                st.setString(1, uuid.toString());
                st.setString(2, permission);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<Void> deletePermission(String permission) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("DELETE FROM permissions WHERE name = ?")) {
                st.setString(1, permission);
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<Void> updatePlayerRank(UUID uuid, int groupId, LocalDateTime expiresAt) {
        return CompletableFuture.runAsync(() -> {
            try (PreparedStatement st = con.prepareStatement("REPLACE INTO player_group (player_uuid, group_id, expires_at) VALUES (?, ?, ?)")) {
                st.setString(1, uuid.toString());
                st.setInt(2, groupId);
                if (expiresAt != null) {
                    st.setTimestamp(3, Timestamp.valueOf(expiresAt));
                } else {
                    st.setNull(3, Types.TIMESTAMP);
                }
                st.executeUpdate();
            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }
    public CompletableFuture<PlayerRank> getPlayerRankbyName(String playerName) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                String sql = "SELECT p.name, pg.group_id, pg.expires_at FROM players p JOIN player_group pg ON p.uuid = pg.player_uuid WHERE p.name = ?AND (pg.expires_at IS NULL OR pg.expires_at > NOW()) ";
                Integer groupId = null;
                LocalDateTime expiration = null;
                String dbPlayerName = null;
                try (PreparedStatement st = con.prepareStatement(sql)) {
                    st.setString(1, playerName);
                    try (ResultSet rs = st.executeQuery()) {
                        if (rs.next()) {
                            dbPlayerName = rs.getString("name");
                            groupId = rs.getInt("group_id");
                            Timestamp ts = rs.getTimestamp("expires_at");
                            if (ts != null) expiration = ts.toLocalDateTime();
                        }
                    }
                }
                if (groupId == null) {
                    return null;
                }
                Integer finalGroupId = groupId;
                Group group = loadedGroups.stream().filter(g -> g.getId() == finalGroupId).findFirst().orElseThrow();
                List<String> extraPerms = new ArrayList<>();
                String permSql = " SELECT p.name FROM player_permissions pp JOIN permissions p ON pp.permission_id = p.id JOIN players pl ON pp.player_uuid = pl.uuid WHERE pl.name = ? ";

                try (PreparedStatement st = con.prepareStatement(permSql)) {
                    st.setString(1, playerName);
                    try (ResultSet rs = st.executeQuery()) {
                        while (rs.next()) {
                            extraPerms.add(rs.getString("name"));
                        }
                    }
                }
                return new PlayerRank(group, expiration, extraPerms, dbPlayerName);

            } catch (SQLException e) {
                throw new CompletionException(e);
            }
        });
    }

}
