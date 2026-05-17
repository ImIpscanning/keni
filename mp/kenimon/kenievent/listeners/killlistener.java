/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.Listener
 *  org.bukkit.event.entity.PlayerDeathEvent
 */
package mp.kenimon.kenievent.listeners;

import java.util.HashMap;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.events.dobleasesinatoevent;
import mp.kenimon.kenievent.events.killcompetitionevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;

public class killlistener
implements Listener {
    private final kenievent plugin;

    public killlistener(kenievent plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority=EventPriority.NORMAL, ignoreCancelled=true)
    public void onPlayerKill(PlayerDeathEvent event) {
        baseevent compEvent;
        baseevent dobleEvent;
        Player victim = event.getEntity();
        Player killer = victim.getKiller();
        if (killer == null) {
            return;
        }
        if (killer.getUniqueId().equals(victim.getUniqueId())) {
            return;
        }
        double money = this.plugin.getMultiplierManager().calculateKillMoney();
        if (money > 0.0) {
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)("eco give " + killer.getName() + " " + String.format("%.2f", money)));
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{amount}", String.format("%.2f", money));
            ph.put("{victim}", victim.getName());
            this.plugin.getMessageManager().send(killer, "kill-money-earned", ph);
        }
        if ((dobleEvent = this.plugin.getEventManager().getEvent("dobleasesinato")) instanceof dobleasesinatoevent && dobleEvent.isActive()) {
            dobleasesinatoevent doble = (dobleasesinatoevent)dobleEvent;
            doble.executeKillLogic(killer, victim);
            HashMap<String, String> doblePh = new HashMap<String, String>();
            doblePh.put("{victim}", victim.getName());
            doblePh.put("{extra_kills}", String.valueOf(doble.getExtraKills()));
            this.plugin.getMessageManager().send(killer, "dobleasesinato-kill", doblePh);
        }
        if ((compEvent = this.plugin.getEventManager().getEvent("killcompetition")) instanceof killcompetitionevent && compEvent.isActive()) {
            ((killcompetitionevent)compEvent).addKill(killer);
        }
        this.plugin.getDatabaseManager().updatePlayerStats(killer.getUniqueId(), killer.getName(), "global", 1, money);
    }
}

