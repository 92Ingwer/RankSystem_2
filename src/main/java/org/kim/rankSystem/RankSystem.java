package org.kim.rankSystem;

import lombok.Getter;
import org.bukkit.Bukkit;
import org.bukkit.plugin.java.JavaPlugin;
import org.kim.rankSystem.commands.GroupCommand;
import org.kim.rankSystem.commands.PermissionCommand;
import org.kim.rankSystem.commands.SetRankCommand;
import org.kim.rankSystem.commands.StatsCommand;
import org.kim.rankSystem.database.LoadData;
import org.kim.rankSystem.database.SQL;
import org.kim.rankSystem.utility.FileUtil;
import org.kim.rankSystem.utility.ScheduleUtil;

public final class RankSystem extends JavaPlugin {

    @Getter
    public static RankSystem instance;

    @Getter
    public static SQL sql;

    @Override
    public void onEnable() {
        instance = this;
        FileUtil.init();
        SQL.initConfig();
        sql = new SQL(FileUtil.read(SQL.DB, "host"), FileUtil.read(SQL.DB, "database"), FileUtil.read(SQL.DB, "user"), FileUtil.read(SQL.DB, "password"), "true");
        if (sql.getCon() == null) {
            Bukkit.getPluginManager().disablePlugin(RankSystem.getInstance());
            return;
        }
        Bukkit.getPluginManager().registerEvents(new org.kim.rankSystem.Listener.JoinQuitListener(), this);
        Bukkit.getPluginManager().registerEvents(new org.kim.rankSystem.Listener.AsnycChatListener(), this);
        Bukkit.getPluginManager().registerEvents(new org.kim.rankSystem.Listener.InteractSignListener(), this);
        this.getCommand("group").setExecutor(new GroupCommand());
        this.getCommand("stats").setExecutor(new StatsCommand());
        this.getCommand("permission").setExecutor(new PermissionCommand());
        this.getCommand("setrank").setExecutor(new SetRankCommand());
        this.getCommand("sign").setExecutor(new org.kim.rankSystem.commands.SignCommand());
        LoadData loadData = new LoadData();
        ScheduleUtil scheduleUtil = new ScheduleUtil();
        loadData.loadAllGroupsAsync();
        loadData.loadAllPermissions();
        scheduleUtil.startRankCheck();
    }

    @Override
    public void onDisable() {

    }
}
