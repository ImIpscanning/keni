/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.boss.BarColor
 *  org.bukkit.boss.BarFlag
 *  org.bukkit.boss.BarStyle
 *  org.bukkit.boss.BossBar
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.managers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mp.kenimon.kenievent.kenievent;
import mp.kenimon.kenievent.utils.colorutil;
import org.bukkit.Bukkit;
import org.bukkit.boss.BarColor;
import org.bukkit.boss.BarFlag;
import org.bukkit.boss.BarStyle;
import org.bukkit.boss.BossBar;
import org.bukkit.entity.Player;

public class bossbarmanager {
    private final kenievent plugin;
    private final Map<String, BossBar> activeBars = new ConcurrentHashMap<String, BossBar>();

    public bossbarmanager(kenievent plugin) {
        this.plugin = plugin;
    }

    public void createBar(String eventId, String title, BarColor color, BarStyle style) {
        this.removeBar(eventId);
        BossBar bar = Bukkit.createBossBar((String)colorutil.translate(title), (BarColor)color, (BarStyle)style, (BarFlag[])new BarFlag[0]);
        bar.setVisible(true);
        for (Player player : Bukkit.getOnlinePlayers()) {
            bar.addPlayer(player);
        }
        this.activeBars.put(eventId, bar);
    }

    public void updateBar(String eventId, String title, double progress) {
        BossBar bar = this.activeBars.get(eventId);
        if (bar != null) {
            bar.setTitle(colorutil.translate(title));
            bar.setProgress(Math.max(0.0, Math.min(1.0, progress)));
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (bar.getPlayers().contains(player)) continue;
                bar.addPlayer(player);
            }
        }
    }

    public void removeBar(String eventId) {
        BossBar bar = this.activeBars.remove(eventId);
        if (bar != null) {
            bar.removeAll();
            bar.setVisible(false);
        }
    }

    public void removeAllBars() {
        for (String eventId : this.activeBars.keySet()) {
            this.removeBar(eventId);
        }
        this.activeBars.clear();
    }

    public boolean hasBar(String eventId) {
        return this.activeBars.containsKey(eventId);
    }

    public void addPlayer(String eventId, Player player) {
        BossBar bar = this.activeBars.get(eventId);
        if (bar != null) {
            bar.addPlayer(player);
        }
    }
}

