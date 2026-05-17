/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Sound
 *  org.bukkit.entity.Player
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.scheduler.BukkitTask
 */
package mp.kenimon.kenievent.managers;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.events.coliseumevent;
import mp.kenimon.kenievent.events.dobleasesinatoevent;
import mp.kenimon.kenievent.events.doubleeventsevent;
import mp.kenimon.kenievent.events.doublemoneyevent;
import mp.kenimon.kenievent.events.keyallevent;
import mp.kenimon.kenievent.events.killcompetitionevent;
import mp.kenimon.kenievent.events.kothcustomevent;
import mp.kenimon.kenievent.events.minikeyallevent;
import mp.kenimon.kenievent.events.miningx2event;
import mp.kenimon.kenievent.events.pinataevent;
import mp.kenimon.kenievent.events.randomeffectevent;
import mp.kenimon.kenievent.events.strength2event;
import mp.kenimon.kenievent.events.targethuntevent;
import mp.kenimon.kenievent.kenievent;
import mp.kenimon.kenievent.utils.colorutil;
import org.bukkit.Bukkit;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

public class eventmanager {
    private final kenievent plugin;
    private final Map<String, baseevent> events = new LinkedHashMap<String, baseevent>();
    private long nextEventTimestamp;
    private BukkitTask rouletteTask;
    private boolean rouletteAnimationRunning;
    private boolean tickSoundEnabled;
    private Sound tickSound;
    private float tickVolume;
    private float tickPitch;
    private boolean winnerSoundEnabled;
    private Sound winnerSound;
    private float winnerVolume;
    private float winnerPitch;

    public eventmanager(kenievent plugin) {
        this.plugin = plugin;
        this.nextEventTimestamp = 0L;
        this.rouletteAnimationRunning = false;
        this.loadSoundConfig();
        this.registerEvents();
    }

    private void loadSoundConfig() {
        this.tickSoundEnabled = this.plugin.getConfig().getBoolean("roulette.sounds.tick.enabled", true);
        this.tickVolume = (float)this.plugin.getConfig().getDouble("roulette.sounds.tick.volume", 0.8);
        this.tickPitch = (float)this.plugin.getConfig().getDouble("roulette.sounds.tick.pitch", 1.2);
        try {
            this.tickSound = Sound.valueOf((String)this.plugin.getConfig().getString("roulette.sounds.tick.sound", "UI_BUTTON_CLICK").toUpperCase());
        }
        catch (IllegalArgumentException e) {
            this.tickSound = Sound.UI_BUTTON_CLICK;
            this.plugin.getLogger().warning("Invalid roulette tick sound. Using UI_BUTTON_CLICK.");
        }
        this.winnerSoundEnabled = this.plugin.getConfig().getBoolean("roulette.sounds.winner.enabled", true);
        this.winnerVolume = (float)this.plugin.getConfig().getDouble("roulette.sounds.winner.volume", 1.0);
        this.winnerPitch = (float)this.plugin.getConfig().getDouble("roulette.sounds.winner.pitch", 1.0);
        try {
            this.winnerSound = Sound.valueOf((String)this.plugin.getConfig().getString("roulette.sounds.winner.sound", "ENTITY_PLAYER_LEVELUP").toUpperCase());
        }
        catch (IllegalArgumentException e) {
            this.winnerSound = Sound.ENTITY_PLAYER_LEVELUP;
            this.plugin.getLogger().warning("Invalid roulette winner sound. Using ENTITY_PLAYER_LEVELUP.");
        }
    }

    private void registerEvents() {
        this.events.clear();
        this.registerEvent(new miningx2event(this.plugin));
        this.registerEvent(new randomeffectevent(this.plugin));
        this.registerEvent(new dobleasesinatoevent(this.plugin));
        this.registerEvent(new doublemoneyevent(this.plugin));
        this.registerEvent(new doubleeventsevent(this.plugin));
        this.registerEvent(new targethuntevent(this.plugin));
        this.registerEvent(new keyallevent(this.plugin));
        this.registerEvent(new kothcustomevent(this.plugin));
        this.registerEvent(new coliseumevent(this.plugin));
        this.registerEvent(new pinataevent(this.plugin));
        this.registerEvent(new strength2event(this.plugin));
        this.registerEvent(new killcompetitionevent(this.plugin));
        this.registerEvent(new minikeyallevent(this.plugin));
        this.scheduleNextEvent();
    }

    private void registerEvent(baseevent event) {
        event.init();
        this.events.put(event.getEventId(), event);
    }

    public boolean startEvent(String eventId) {
        baseevent event = this.events.get(eventId.toLowerCase());
        if (event == null) {
            return false;
        }
        if (event.isActive()) {
            return false;
        }
        if (!this.plugin.getConfig().getBoolean("events." + eventId + ".enabled", true)) {
            return false;
        }
        event.start();
        return true;
    }

    public boolean stopEvent(String eventId) {
        baseevent event = this.events.get(eventId.toLowerCase());
        if (event == null) {
            return false;
        }
        if (!event.isActive()) {
            return false;
        }
        event.stop();
        return true;
    }

    public void stopAllEvents() {
        for (baseevent event : this.events.values()) {
            if (!event.isActive()) continue;
            event.stop();
        }
    }

    public baseevent getEvent(String eventId) {
        return this.events.get(eventId.toLowerCase());
    }

    public Map<String, baseevent> getAllEvents() {
        return Collections.unmodifiableMap(this.events);
    }

    public List<baseevent> getActiveEvents() {
        ArrayList<baseevent> active = new ArrayList<baseevent>();
        for (baseevent event : this.events.values()) {
            if (!event.isActive()) continue;
            active.add(event);
        }
        return active;
    }

    public boolean isEventActive(String eventId) {
        baseevent event = this.events.get(eventId.toLowerCase());
        return event != null && event.isActive();
    }

    public void reload() {
        this.stopAllEvents();
        if (this.rouletteTask != null) {
            this.rouletteTask.cancel();
            this.rouletteTask = null;
        }
        this.loadSoundConfig();
        this.registerEvents();
    }

    public Set<String> getEventIds() {
        return Collections.unmodifiableSet(this.events.keySet());
    }

    private void scheduleNextEvent() {
        int intervalSeconds = this.plugin.getConfig().getInt("roulette.interval-seconds", 0);
        if (intervalSeconds <= 0) {
            return;
        }
        this.nextEventTimestamp = System.currentTimeMillis() + (long)intervalSeconds * 1000L;
        if (this.rouletteTask != null) {
            this.rouletteTask.cancel();
        }
        this.rouletteTask = Bukkit.getScheduler().runTaskTimer((Plugin)this.plugin, () -> {
            if (this.rouletteAnimationRunning) {
                return;
            }
            long now = System.currentTimeMillis();
            if (now >= this.nextEventTimestamp) {
                this.startRoulette();
            }
        }, 20L, 20L);
    }

    public void startRoulette() {
        if (this.rouletteAnimationRunning) {
            return;
        }
        List<String> pool = this.getAvailableRouletteEvents();
        if (pool.isEmpty()) {
            this.plugin.getLogger().warning("No available events for roulette.");
            this.reschedule();
            return;
        }
        String winner = pool.get(ThreadLocalRandom.current().nextInt(pool.size()));
        this.rouletteAnimationRunning = true;
        this.runRouletteAnimation(pool, winner);
    }

    private List<String> getAvailableRouletteEvents() {
        List pool = this.plugin.getConfig().getStringList("roulette.event-pool");
        ArrayList<String> available = new ArrayList<String>();
        for (String id : pool) {
            baseevent evt = this.events.get(id.toLowerCase());
            if (evt == null || evt.isActive() || !this.plugin.getConfig().getBoolean("events." + id + ".enabled", true)) continue;
            available.add(id);
        }
        return available;
    }

    private void runRouletteAnimation(List<String> pool, String winner) {
        String rouletteTitle = this.plugin.getMessageManager().getRawOrNull("roulette-title");
        if (rouletteTitle == null) {
            rouletteTitle = "&6&l\ud83c\udfb0 RULETA \ud83c\udfb0";
        }
        int totalCycles = 20;
        String finalTitle = rouletteTitle;
        ArrayList<String> sequence = new ArrayList<String>();
        for (int i = 0; i < totalCycles - 1; ++i) {
            sequence.add(pool.get(ThreadLocalRandom.current().nextInt(pool.size())));
        }
        sequence.add(winner);
        ArrayList<Long> delays = new ArrayList<Long>();
        for (int i = 0; i < totalCycles; ++i) {
            long delay = 2L + (long)((double)i * 0.5);
            delays.add(Math.min(delay, 10L));
        }
        this.animateStep(sequence, delays, 0, finalTitle);
    }

    private void animateStep(List<String> sequence, List<Long> delays, int index, String rouletteTitle) {
        if (index >= sequence.size()) {
            String winner = sequence.get(sequence.size() - 1);
            String winnerTitle = this.plugin.getMessageManager().getRawOrNull("roulette-winner-title");
            String winnerSubtitle = this.plugin.getMessageManager().getRawOrNull("roulette-winner-subtitle");
            if (winnerTitle == null) {
                winnerTitle = "&a&l\u00a1EVENTO SELECCIONADO!";
            }
            if (winnerSubtitle == null) {
                winnerSubtitle = "&e{event}";
            }
            winnerTitle = colorutil.translate(winnerTitle.replace("{event}", winner));
            winnerSubtitle = colorutil.translate(winnerSubtitle.replace("{event}", winner));
            for (Player player : Bukkit.getOnlinePlayers()) {
                player.sendTitle(winnerTitle, winnerSubtitle, 5, 60, 20);
                if (!this.winnerSoundEnabled) continue;
                player.playSound(player.getLocation(), this.winnerSound, this.winnerVolume, this.winnerPitch);
            }
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                this.startEvent(winner);
                this.rouletteAnimationRunning = false;
                this.reschedule();
            }, 40L);
            return;
        }
        String eventName = sequence.get(index);
        boolean isLast = index == sequence.size() - 1;
        String subtitle = isLast ? "&a\u25b6 " + eventName + " \u25c0" : "&7" + eventName;
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle(colorutil.translate(rouletteTitle), colorutil.translate(subtitle), 0, 20, 0);
            if (!this.tickSoundEnabled) continue;
            player.playSound(player.getLocation(), this.tickSound, this.tickVolume, this.tickPitch);
        }
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> this.animateStep(sequence, delays, index + 1, rouletteTitle), delays.get(index).longValue());
    }

    private void reschedule() {
        int intervalSeconds = this.plugin.getConfig().getInt("roulette.interval-seconds", 0);
        if (intervalSeconds > 0) {
            this.nextEventTimestamp = System.currentTimeMillis() + (long)intervalSeconds * 1000L;
        }
    }

    public long getSecondsUntilNextEvent() {
        if (this.nextEventTimestamp <= 0L) {
            return -1L;
        }
        long diff = (this.nextEventTimestamp - System.currentTimeMillis()) / 1000L;
        return Math.max(0L, diff);
    }

    public boolean isRouletteRunning() {
        return this.rouletteAnimationRunning;
    }
}

