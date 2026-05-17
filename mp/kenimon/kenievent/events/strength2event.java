/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityResurrectEvent
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package mp.kenimon.kenievent.events;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class strength2event
extends baseevent {
    private int effectAmplifier;
    private final Set<UUID> affectedPlayers = new HashSet<UUID>();

    public strength2event(kenievent plugin) {
        super(plugin, "strength2");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        this.effectAmplifier = this.plugin.getConfig().getInt("events.strength2.effect-amplifier", 1);
    }

    @Override
    protected void onStart() {
        this.affectedPlayers.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.applyEffect(player);
        }
    }

    @Override
    protected void onStop() {
        for (UUID uuid : this.affectedPlayers) {
            Player player = Bukkit.getPlayer((UUID)uuid);
            if (player == null || !player.isOnline()) continue;
            player.removePotionEffect(PotionEffectType.INCREASE_DAMAGE);
        }
        this.affectedPlayers.clear();
    }

    @Override
    protected void onTick() {
        for (UUID uuid : this.affectedPlayers) {
            Player player = Bukkit.getPlayer((UUID)uuid);
            if (player == null || !player.isOnline() || player.hasPotionEffect(PotionEffectType.INCREASE_DAMAGE)) continue;
            this.applyEffect(player);
        }
    }

    @EventHandler(priority=EventPriority.NORMAL)
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!this.active) {
            return;
        }
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active && event.getPlayer().isOnline()) {
                this.applyEffect(event.getPlayer());
            }
        }, 5L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!this.active) {
            return;
        }
        UUID uuid = event.getPlayer().getUniqueId();
        this.affectedPlayers.remove(uuid);
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onTotemPop(EntityResurrectEvent event) {
        if (!this.active) {
            return;
        }
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        if (!this.affectedPlayers.contains(player.getUniqueId())) {
            return;
        }
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active && player.isOnline()) {
                this.applyEffect(player);
            }
        }, 1L);
    }

    private void applyEffect(Player player) {
        int durationTicks = this.remainingSeconds * 20;
        if (durationTicks <= 0) {
            durationTicks = this.duration * 20;
        }
        player.addPotionEffect(new PotionEffect(PotionEffectType.INCREASE_DAMAGE, durationTicks, this.effectAmplifier, true, true, true));
        this.affectedPlayers.add(player.getUniqueId());
    }
}

