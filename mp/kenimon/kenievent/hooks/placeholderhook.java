/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.clip.placeholderapi.expansion.PlaceholderExpansion
 *  org.bukkit.entity.Player
 *  org.jetbrains.annotations.NotNull
 *  org.jetbrains.annotations.Nullable
 */
package mp.kenimon.kenievent.hooks;

import java.util.List;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.events.doubleeventsevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class placeholderhook
extends PlaceholderExpansion {
    private final kenievent plugin;

    public placeholderhook(kenievent plugin) {
        this.plugin = plugin;
    }

    @NotNull
    public String getIdentifier() {
        return "kenievent";
    }

    @NotNull
    public String getAuthor() {
        return "Kenimon";
    }

    @NotNull
    public String getVersion() {
        return this.plugin.getDescription().getVersion();
    }

    public boolean persist() {
        return true;
    }

    public boolean canRegister() {
        return true;
    }

    @Nullable
    public String onPlaceholderRequest(Player player, @NotNull String params) {
        if (params.equalsIgnoreCase("next_event_time")) {
            long seconds = this.plugin.getEventManager().getSecondsUntilNextEvent();
            if (seconds < 0L) {
                return this.plugin.getMessageManager().getRaw("placeholder-no-scheduled");
            }
            return String.valueOf(seconds);
        }
        if (params.equalsIgnoreCase("next_event_time_formatted")) {
            long seconds = this.plugin.getEventManager().getSecondsUntilNextEvent();
            if (seconds < 0L) {
                return this.plugin.getMessageManager().getRaw("placeholder-no-scheduled");
            }
            long mins = seconds / 60L;
            long secs = seconds % 60L;
            return String.format("%02d:%02d", mins, secs);
        }
        if (params.equalsIgnoreCase("active_events")) {
            List<baseevent> active = this.plugin.getEventManager().getActiveEvents();
            if (active.isEmpty()) {
                return this.plugin.getMessageManager().getRaw("placeholder-no-active");
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < active.size(); ++i) {
                if (i > 0) {
                    sb.append(", ");
                }
                sb.append(active.get(i).getEventId());
            }
            return sb.toString();
        }
        if (params.startsWith("is_active_")) {
            String eventId = params.substring("is_active_".length());
            return this.plugin.getEventManager().isEventActive(eventId) ? "true" : "false";
        }
        if (params.equalsIgnoreCase("double_events_list")) {
            baseevent evt = this.plugin.getEventManager().getEvent("double_events");
            if (evt instanceof doubleeventsevent && evt.isActive()) {
                doubleeventsevent de = (doubleeventsevent)evt;
                List<String> subEvents = de.getActivatedSubEvents();
                if (subEvents.isEmpty()) {
                    return this.plugin.getMessageManager().getRaw("placeholder-no-active");
                }
                return String.join((CharSequence)", ", subEvents);
            }
            return this.plugin.getMessageManager().getRaw("placeholder-no-active");
        }
        return null;
    }
}

