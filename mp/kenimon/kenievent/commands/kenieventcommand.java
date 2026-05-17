/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.command.Command
 *  org.bukkit.command.CommandExecutor
 *  org.bukkit.command.CommandSender
 *  org.bukkit.command.TabCompleter
 */
package mp.kenimon.kenievent.commands;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;

public class kenieventcommand
implements CommandExecutor,
TabCompleter {
    private final kenievent plugin;

    public kenieventcommand(kenievent plugin) {
        this.plugin = plugin;
    }

    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        String subCommand;
        if (!sender.hasPermission("kenievent.admin")) {
            sender.sendMessage(this.plugin.getMessageManager().get("no-permission"));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(this.plugin.getMessageManager().get("usage"));
            return true;
        }
        switch (subCommand = args[0].toLowerCase()) {
            case "start": {
                return this.handleStart(sender, args);
            }
            case "stop": {
                return this.handleStop(sender, args);
            }
            case "reload": {
                return this.handleReload(sender);
            }
            case "list": {
                return this.handleList(sender);
            }
            case "ruleta": 
            case "roulette": {
                return this.handleRuleta(sender);
            }
        }
        sender.sendMessage(this.plugin.getMessageManager().get("usage"));
        return true;
    }

    private boolean handleStart(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage(this.plugin.getMessageManager().get("usage"));
            return true;
        }
        String eventId = args[1].toLowerCase();
        baseevent event = this.plugin.getEventManager().getEvent(eventId);
        if (event == null) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", eventId);
            sender.sendMessage(this.plugin.getMessageManager().get("event-not-found", ph));
            return true;
        }
        if (!this.plugin.getConfig().getBoolean("events." + eventId + ".enabled", true)) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", eventId);
            sender.sendMessage(this.plugin.getMessageManager().get("event-disabled", ph));
            return true;
        }
        if (event.isActive()) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", eventId);
            sender.sendMessage(this.plugin.getMessageManager().get("event-already-active", ph));
            return true;
        }
        this.plugin.getEventManager().startEvent(eventId);
        return true;
    }

    private boolean handleStop(CommandSender sender, String[] args) {
        if (args.length < 2) {
            this.plugin.getEventManager().stopAllEvents();
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", "ALL");
            sender.sendMessage(this.plugin.getMessageManager().get("event-ended", ph));
            return true;
        }
        String eventId = args[1].toLowerCase();
        baseevent event = this.plugin.getEventManager().getEvent(eventId);
        if (event == null) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", eventId);
            sender.sendMessage(this.plugin.getMessageManager().get("event-not-found", ph));
            return true;
        }
        if (!event.isActive()) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", eventId);
            sender.sendMessage(this.plugin.getMessageManager().get("event-not-active", ph));
            return true;
        }
        this.plugin.getEventManager().stopEvent(eventId);
        return true;
    }

    private boolean handleReload(CommandSender sender) {
        this.plugin.reloadPlugin();
        sender.sendMessage(this.plugin.getMessageManager().get("config-reloaded"));
        return true;
    }

    private boolean handleList(CommandSender sender) {
        sender.sendMessage(this.plugin.getMessageManager().getRaw("event-list-header"));
        Map<String, baseevent> allEvents = this.plugin.getEventManager().getAllEvents();
        for (Map.Entry<String, baseevent> entry : allEvents.entrySet()) {
            String status = entry.getValue().isActive() ? this.plugin.getMessageManager().getRaw("event-list-active") : this.plugin.getMessageManager().getRaw("event-list-inactive");
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{event}", entry.getKey());
            ph.put("{status}", status);
            sender.sendMessage(this.plugin.getMessageManager().get("event-list-entry", ph));
        }
        return true;
    }

    private boolean handleRuleta(CommandSender sender) {
        if (this.plugin.getEventManager().isRouletteRunning()) {
            sender.sendMessage(this.plugin.getMessageManager().get("roulette-already-running"));
            return true;
        }
        this.plugin.getEventManager().startRoulette();
        sender.sendMessage(this.plugin.getMessageManager().get("roulette-started"));
        return true;
    }

    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        String sub;
        if (!sender.hasPermission("kenievent.admin")) {
            return Collections.emptyList();
        }
        if (args.length == 1) {
            List<String> subCommands = Arrays.asList("start", "stop", "reload", "list", "ruleta");
            return subCommands.stream().filter(s -> s.startsWith(args[0].toLowerCase())).collect(Collectors.toList());
        }
        if (args.length == 2 && ((sub = args[0].toLowerCase()).equals("start") || sub.equals("stop"))) {
            Set<String> eventIds = this.plugin.getEventManager().getEventIds();
            return eventIds.stream().filter(s -> s.startsWith(args[1].toLowerCase())).collect(Collectors.toList());
        }
        return Collections.emptyList();
    }
}

