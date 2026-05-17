/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.Listener
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scoreboard.Scoreboard
 *  org.bukkit.scoreboard.Team
 *  org.bukkit.scoreboard.Team$Option
 *  org.bukkit.scoreboard.Team$OptionStatus
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.concurrent.ThreadLocalRandom;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.Listener;
import org.bukkit.plugin.Plugin;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class pinataevent
extends baseevent {
    private Player selectedPlayer;
    private boolean glowEnabled;
    private ChatColor glowColor;
    private Team glowTeam;

    public pinataevent(kenievent plugin) {
        super(plugin, "pinata");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.pinata.";
        this.glowEnabled = this.plugin.getConfig().getBoolean(base + "selected-player-glow.enabled", true);
        String colorName = this.plugin.getConfig().getString(base + "selected-player-glow.color", "LIGHT_PURPLE").toUpperCase();
        try {
            this.glowColor = ChatColor.valueOf((String)colorName);
        }
        catch (IllegalArgumentException e) {
            this.glowColor = ChatColor.LIGHT_PURPLE;
            this.plugin.getLogger().warning("Invalid glow color '" + colorName + "' for pinata. Using LIGHT_PURPLE.");
        }
    }

    @Override
    protected void onStart() {
        this.selectedPlayer = this.selectRandomPlayer();
        if (this.selectedPlayer != null && this.startCommands != null) {
            ArrayList<String> processedCommands = new ArrayList<String>();
            for (String cmd : this.startCommands) {
                processedCommands.add(cmd.replace("{randomplayer}", this.selectedPlayer.getName()));
            }
            for (String cmd : processedCommands) {
                if (cmd == null || cmd.trim().isEmpty()) continue;
                Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)cmd);
            }
            if (this.glowEnabled) {
                this.applyGlow(this.selectedPlayer);
            }
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{player}", this.selectedPlayer.getName());
            String msg = this.plugin.getMessageManager().get("pinata-selected-player", ph);
            if (msg != null) {
                Bukkit.broadcastMessage((String)msg);
            }
        }
    }

    @Override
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

    @Override
    protected void onStop() {
        this.removeGlow();
        this.selectedPlayer = null;
    }

    private Player selectRandomPlayer() {
        ArrayList online = new ArrayList(Bukkit.getOnlinePlayers());
        if (online.isEmpty()) {
            return null;
        }
        return (Player)online.get(ThreadLocalRandom.current().nextInt(online.size()));
    }

    private void applyGlow(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        player.setGlowing(true);
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String teamName = "ke_pinata_glow";
        this.glowTeam = scoreboard.getTeam(teamName);
        if (this.glowTeam == null) {
            this.glowTeam = scoreboard.registerNewTeam(teamName);
        }
        this.glowTeam.setColor(this.glowColor);
        this.glowTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
        this.glowTeam.addEntry(player.getName());
    }

    private void removeGlow() {
        if (this.selectedPlayer != null && this.selectedPlayer.isOnline()) {
            this.selectedPlayer.setGlowing(false);
        }
        if (this.glowTeam != null) {
            if (this.selectedPlayer != null) {
                this.glowTeam.removeEntry(this.selectedPlayer.getName());
            }
            if (this.glowTeam.getSize() == 0) {
                try {
                    this.glowTeam.unregister();
                }
                catch (IllegalStateException illegalStateException) {
                    // empty catch block
                }
                this.glowTeam = null;
            }
        }
    }

    public Player getSelectedPlayer() {
        return this.selectedPlayer;
    }
}

