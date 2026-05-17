/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class doubleeventsevent
extends baseevent {
    private int eventsToSelect;
    private List<String> incompatible;
    private final List<String> activatedSubEvents = new ArrayList<String>();

    public doubleeventsevent(kenievent plugin) {
        super(plugin, "double_events");
        this.hasBossbar = false;
        this.incompatible = new ArrayList<String>();
    }

    @Override
    protected void loadConfig() {
        this.duration = this.plugin.getConfig().getInt("events.double_events.duration", 900);
        this.eventsToSelect = this.plugin.getConfig().getInt("events.double_events.events-to-select", 2);
        this.incompatible = this.plugin.getConfig().getStringList("events.double_events.incompatible");
        this.startCommands = this.plugin.getConfig().getStringList("events.double_events.start-commands");
        this.endCommands = this.plugin.getConfig().getStringList("events.double_events.end-commands");
    }

    @Override
    protected void onStart() {
        this.activatedSubEvents.clear();
        ArrayList<String> available = new ArrayList<String>();
        for (Map.Entry<String, baseevent> entry : this.plugin.getEventManager().getAllEvents().entrySet()) {
            String id = entry.getKey();
            baseevent evt = entry.getValue();
            if (id.equals("double_events") || evt.isActive() || !this.plugin.getConfig().getBoolean("events." + id + ".enabled", true)) continue;
            available.add(id);
        }
        Collections.shuffle(available);
        for (String eventId : available) {
            baseevent event;
            if (this.activatedSubEvents.size() >= this.eventsToSelect) break;
            if (this.isIncompatible(eventId) || (event = this.plugin.getEventManager().getEvent(eventId)) == null) continue;
            event.setSuppressBroadcast(true);
            event.start();
            this.activatedSubEvents.add(eventId);
        }
        if (!this.activatedSubEvents.isEmpty()) {
            String eventsStr = String.join((CharSequence)", ", this.activatedSubEvents);
            this.sendDoubleEventsTitle(eventsStr);
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{events}", eventsStr);
            String msg = this.plugin.getMessageManager().get("double-events-started", ph);
            if (msg != null) {
                Bukkit.broadcastMessage((String)msg);
            }
        }
    }

    @Override
    protected void sendEventTitle() {
    }

    @Override
    protected void onStop() {
        for (String eventId : this.activatedSubEvents) {
            baseevent event = this.plugin.getEventManager().getEvent(eventId);
            if (event == null || !event.isActive()) continue;
            event.setSuppressBroadcast(true);
            event.stop();
        }
        this.activatedSubEvents.clear();
    }

    private void sendDoubleEventsTitle(String eventsStr) {
        String title = this.plugin.getMessageManager().getRawOrNull("event-title-double_events");
        String subtitle = this.plugin.getMessageManager().getRawOrNull("event-subtitle-double_events");
        if (title == null && subtitle == null) {
            return;
        }
        String finalTitle = title != null ? title : "";
        String finalSubtitle = subtitle != null ? subtitle.replace("{events}", eventsStr) : "";
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.sendTitle(finalTitle, finalSubtitle, 10, 60, 20);
        }
    }

    private boolean isIncompatible(String eventId) {
        for (String pair : this.incompatible) {
            String[] parts = pair.split(",");
            if (parts.length != 2) continue;
            String a = parts[0].trim();
            String b = parts[1].trim();
            if (eventId.equals(a) && this.activatedSubEvents.contains(b)) {
                return true;
            }
            if (!eventId.equals(b) || !this.activatedSubEvents.contains(a)) continue;
            return true;
        }
        return false;
    }

    public List<String> getActivatedSubEvents() {
        return Collections.unmodifiableList(this.activatedSubEvents);
    }
}

