/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.TabCompleter
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.plugin.java.JavaPlugin
 */
package mp.kenimon.kenievent;

import mp.kenimon.kenievent.commands.kenieventcommand;
import mp.kenimon.kenievent.hooks.placeholderhook;
import mp.kenimon.kenievent.hooks.worldguardhook;
import mp.kenimon.kenievent.listeners.killlistener;
import mp.kenimon.kenievent.managers.bossbarmanager;
import mp.kenimon.kenievent.managers.databasemanager;
import mp.kenimon.kenievent.managers.eventmanager;
import mp.kenimon.kenievent.managers.messagemanager;
import mp.kenimon.kenievent.managers.multipliermanager;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.TabCompleter;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.java.JavaPlugin;

public final class kenievent
extends JavaPlugin {
    private static kenievent instance;
    private messagemanager messageManager;
    private eventmanager eventManager;
    private bossbarmanager bossbarManager;
    private multipliermanager multiplierManager;
    private databasemanager databaseManager;
    private worldguardhook worldGuardHook;

    public void onEnable() {
        instance = this;
        this.saveDefaultConfig();
        this.saveResource("messages.yml", false);
        this.messageManager = new messagemanager(this);
        this.databaseManager = new databasemanager(this);
        this.bossbarManager = new bossbarmanager(this);
        this.multiplierManager = new multipliermanager(this);
        this.worldGuardHook = new worldguardhook(this);
        this.eventManager = new eventmanager(this);
        this.getServer().getPluginManager().registerEvents((Listener)new killlistener(this), (Plugin)this);
        kenieventcommand cmdHandler = new kenieventcommand(this);
        this.getCommand("kenievent").setExecutor((CommandExecutor)cmdHandler);
        this.getCommand("kenievent").setTabCompleter((TabCompleter)cmdHandler);
        if (Bukkit.getPluginManager().getPlugin("PlaceholderAPI") != null) {
            new placeholderhook(this).register();
            this.getLogger().info("PlaceholderAPI hooked successfully.");
        } else {
            this.getLogger().info("PlaceholderAPI not found. Placeholders disabled.");
        }
        this.getLogger().info("KeniEvent v" + this.getDescription().getVersion() + " enabled!");
    }

    public void onDisable() {
        if (this.eventManager != null) {
            this.eventManager.stopAllEvents();
        }
        if (this.bossbarManager != null) {
            this.bossbarManager.removeAllBars();
        }
        if (this.databaseManager != null) {
            this.databaseManager.close();
        }
        this.getLogger().info("KeniEvent disabled.");
    }

    public void reloadPlugin() {
        this.reloadConfig();
        this.messageManager.reload();
        this.multiplierManager.reload();
        this.eventManager.reload();
    }

    public static kenievent getInstance() {
        return instance;
    }

    public messagemanager getMessageManager() {
        return this.messageManager;
    }

    public eventmanager getEventManager() {
        return this.eventManager;
    }

    public bossbarmanager getBossbarManager() {
        return this.bossbarManager;
    }

    public multipliermanager getMultiplierManager() {
        return this.multiplierManager;
    }

    public databasemanager getDatabaseManager() {
        return this.databaseManager;
    }

    public worldguardhook getWorldGuardHook() {
        return this.worldGuardHook;
    }
}

