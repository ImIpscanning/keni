/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.player.PlayerJoinEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.event.player.PlayerRespawnEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerRespawnEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

public class randomeffectevent
extends baseevent {
    private int effectDuration;
    private int effectAmplifier;
    private Set<String> blacklistedEffects;
    private List<PotionEffectType> validEffects;
    private final Map<UUID, PotionEffectType> playerEffects = new ConcurrentHashMap<UUID, PotionEffectType>();

    public randomeffectevent(kenievent plugin) {
        super(plugin, "randomeffect");
        this.blacklistedEffects = new HashSet<String>();
        this.validEffects = new ArrayList<PotionEffectType>();
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.randomeffect.";
        this.effectDuration = this.plugin.getConfig().getInt(base + "effect-duration", 200);
        this.effectAmplifier = this.plugin.getConfig().getInt(base + "effect-amplifier", 1);
        this.blacklistedEffects = this.plugin.getConfig().getStringList(base + "blacklisted-effects").stream().map(s -> s.toUpperCase().replace(" ", "_").replace("MINECRAFT:", "")).collect(Collectors.toSet());
        this.buildValidEffects();
    }

    private void buildValidEffects() {
        this.validEffects = new ArrayList<PotionEffectType>();
        for (PotionEffectType type : PotionEffectType.values()) {
            boolean isBlacklisted;
            if (type == null) continue;
            String legacyName = type.getName().toUpperCase().replace(" ", "_");
            String keyName = type.getKey().getKey().toUpperCase().replace(" ", "_");
            boolean bl = isBlacklisted = this.blacklistedEffects.contains(legacyName) || this.blacklistedEffects.contains(keyName);
            if (!isBlacklisted) {
                for (String blacklisted : this.blacklistedEffects) {
                    if (!legacyName.equalsIgnoreCase(blacklisted) && !keyName.equalsIgnoreCase(blacklisted)) continue;
                    isBlacklisted = true;
                    break;
                }
            }
            if (isBlacklisted) continue;
            this.validEffects.add(type);
        }
        this.plugin.getLogger().info("[RandomEffect] Loaded " + this.validEffects.size() + " valid effects. Blacklisted: " + String.valueOf(this.blacklistedEffects));
    }

    @Override
    protected void onStart() {
        this.playerEffects.clear();
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.applyRandomEffect(player);
        }
    }

    @Override
    protected void onStop() {
        for (Map.Entry<UUID, PotionEffectType> entry : this.playerEffects.entrySet()) {
            Player player = Bukkit.getPlayer((UUID)entry.getKey());
            if (player == null || !player.isOnline()) continue;
            player.removePotionEffect(entry.getValue());
        }
        this.playerEffects.clear();
    }

    @EventHandler(priority=EventPriority.NORMAL)
    public void onPlayerRespawn(PlayerRespawnEvent event) {
        if (!this.active) {
            return;
        }
        Player player = event.getPlayer();
        this.removeCurrentEffect(player);
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active && player.isOnline()) {
                this.applyRandomEffect(player);
            }
        }, 5L);
    }

    @EventHandler
    public void onPlayerQuit(PlayerQuitEvent event) {
        if (!this.active) {
            return;
        }
        this.removeCurrentEffect(event.getPlayer());
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        if (!this.active) {
            return;
        }
        Player player = event.getPlayer();
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active && player.isOnline()) {
                this.applyRandomEffect(player);
            }
        }, 10L);
    }

    private void removeCurrentEffect(Player player) {
        PotionEffectType current = this.playerEffects.remove(player.getUniqueId());
        if (current != null && player.isOnline()) {
            player.removePotionEffect(current);
        }
    }

    private void applyRandomEffect(Player player) {
        if (this.validEffects.isEmpty()) {
            return;
        }
        this.removeCurrentEffect(player);
        PotionEffectType randomType = this.validEffects.get(ThreadLocalRandom.current().nextInt(this.validEffects.size()));
        PotionEffect effect = new PotionEffect(randomType, this.effectDuration, this.effectAmplifier, true, true, true);
        player.addPotionEffect(effect);
        this.playerEffects.put(player.getUniqueId(), randomType);
        HashMap<String, String> ph = new HashMap<String, String>();
        ph.put("{effect}", this.formatEffectName(randomType.getName()));
        this.plugin.getMessageManager().send(player, "randomeffect-applied", ph);
    }

    private String formatEffectName(String name) {
        return name.toLowerCase().replace("_", " ");
    }
}

