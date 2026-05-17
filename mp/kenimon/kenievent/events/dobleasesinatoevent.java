/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Statistic
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.events;

import java.util.List;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.Statistic;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class dobleasesinatoevent
extends baseevent {
    private int extraKills;
    private List<String> killCommands;

    public dobleasesinatoevent(kenievent plugin) {
        super(plugin, "dobleasesinato");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.dobleasesinato.";
        int multiplier = this.plugin.getConfig().getInt(base + "kill-multiplier", 2);
        this.extraKills = Math.max(0, multiplier - 1);
        this.killCommands = this.plugin.getConfig().getStringList(base + "kill-commands");
    }

    @Override
    protected void onStart() {
    }

    @Override
    protected void onStop() {
    }

    public void executeKillLogic(Player killer, Player victim) {
        if (!this.active) {
            return;
        }
        if (this.extraKills > 0) {
            killer.incrementStatistic(Statistic.PLAYER_KILLS, this.extraKills);
        }
        if (this.killCommands != null) {
            for (String cmd : this.killCommands) {
                String parsed = cmd.replace("{player}", killer.getName()).replace("{victim}", victim.getName());
                Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
            }
        }
    }

    public int getExtraKills() {
        return this.extraKills;
    }
}

