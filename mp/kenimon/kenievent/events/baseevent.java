/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarStyle;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public abstract class baseevent
implements Listener {
    protected final kenievent plugin;
    protected final String eventId;
    protected boolean active;
    protected int duration;
    protected int remainingSeconds;
    protected BukkitTask timerTask;
    protected String bossbarTitle;
    protected BarColor barColor;
    protected BarStyle barStyle;
    protected boolean hasBossbar;
    protected List<String> startCommands;
    protected List<String> endCommands;
    protected boolean suppressBroadcast;

    public baseevent(kenievent plugin, String eventId) {
        this.plugin = plugin;
        this.eventId = eventId;
        this.active = false;
        this.hasBossbar = true;
        this.suppressBroadcast = false;
        this.startCommands = new ArrayList<String>();
        this.endCommands = new ArrayList<String>();
    }

    public baseevent init() {
        this.loadConfig();
        return this;
    }

    protected void loadConfig() {
        String basePath = "events." + this.eventId + ".";
        this.duration = this.plugin.getConfig().getInt(basePath + "duration", 600);
        this.startCommands = this.plugin.getConfig().getStringList(basePath + "start-commands");
        this.endCommands = this.plugin.getConfig().getStringList(basePath + "end-commands");
        if (this.hasBossbar) {
            this.bossbarTitle = this.plugin.getConfig().getString(basePath + "bossbar.title", "&e" + this.eventId + " - {time}");
            try {
                this.barColor = BarColor.valueOf((String)this.plugin.getConfig().getString(basePath + "bossbar.color", "YELLOW").toUpperCase());
            }
            catch (IllegalArgumentException e) {
                this.barColor = BarColor.YELLOW;
            }
            try {
                this.barStyle = BarStyle.valueOf((String)this.plugin.getConfig().getString(basePath + "bossbar.style", "SOLID").toUpperCase());
            }
            catch (IllegalArgumentException e) {
                this.barStyle = BarStyle.SOLID;
            }
        }
    }

    public void start() {
        if (this.active) {
            return;
        }
        if (!this.plugin.getConfig().getBoolean("events." + this.eventId + ".enabled", true)) {
            return;
        }
        this.active = true;
        this.remainingSeconds = this.duration;
        Bukkit.getPluginManager().registerEvents((Listener)this, (Plugin)this.plugin);
        this.onStart();
        this.executeCommands(this.startCommands);
        if (this.hasBossbar) {
            this.plugin.getBossbarManager().createBar(this.eventId, this.formatTitle(), this.barColor, this.barStyle);
        }
        if (!this.suppressBroadcast) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", this.eventId);
            this.broadcastMessage("event-started", ph);
            this.sendEventTitle();
        }
        this.plugin.getDatabaseManager().logEventStart(this.eventId, "SYSTEM");
        this.timerTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            --this.remainingSeconds;
            if (this.remainingSeconds <= 0) {
                this.stop();
                return;
            }
            this.onTick();
            if (this.hasBossbar) {
                double progress = (double)this.remainingSeconds / (double)this.duration;
                this.plugin.getBossbarManager().updateBar(this.eventId, this.formatTitle(), progress);
            }
        }, 20L, 20L);
    }

    public void stop() {
        if (!this.active) {
            return;
        }
        this.active = false;
        if (this.timerTask != null) {
            this.timerTask.cancel();
            this.timerTask = null;
        }
        HandlerList.unregisterAll((Listener)this);
        this.onStop();
        this.executeCommands(this.endCommands);
        if (this.hasBossbar) {
            this.plugin.getBossbarManager().removeBar(this.eventId);
        }
        if (!this.suppressBroadcast) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", this.eventId);
            this.broadcastMessage("event-ended", ph);
        }
        this.plugin.getDatabaseManager().logEventEnd(this.eventId);
        this.suppressBroadcast = false;
    }

    protected void broadcastMessage(String key, Map<String, String> placeholders) {
        String msg = this.plugin.getMessageManager().get(key, placeholders);
        if (msg != null) {
            Bukkit.broadcastMessage((String)msg);
        }
    }

    private void executeCommands(List<String> commands) {
        if (commands == null || commands.isEmpty()) {
            return;
        }
        for (String cmd : commands) {
            if (cmd == null || cmd.trim().isEmpty()) continue;
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)cmd);
        }
    }

    protected void sendEventTitle() {
        String title = this.plugin.getMessageManager().getRawOrNull("event-title-" + this.eventId);
        String subtitle = this.plugin.getMessageManager().getRawOrNull("event-subtitle-" + this.eventId);
        if (title == null && subtitle == null) {
            return;
        }
        String finalTitle = title != null ? title : "";
        String finalSubtitle = subtitle != null ? subtitle : "";
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle(finalTitle, finalSubtitle, 10, 60, 20);
        }
    }

    protected String formatTitle() {
        return this.bossbarTitle.replace("{time}", this.formatTime(this.remainingSeconds)).replace("{multiplier}", String.valueOf(this.getMultiplier()));
    }

    protected String formatTime(int seconds) {
        int mins = seconds / 60;
        int secs = seconds % 60;
        return String.format("%02d:%02d", mins, secs);
    }

    protected double getMultiplier() {
        return 1.0;
    }

    protected abstract void onStart();

    protected abstract void onStop();

    protected void onTick() {
    }

    public boolean isActive() {
        return this.active;
    }

    public String getEventId() {
        return this.eventId;
    }

    public int getRemainingSeconds() {
        return this.remainingSeconds;
    }

    public int getDuration() {
        return this.duration;
    }

    public void setSuppressBroadcast(boolean suppress) {
        this.suppressBroadcast = suppress;
    }
}

