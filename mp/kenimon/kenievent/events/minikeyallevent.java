/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.configuration.ConfigurationSection
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class minikeyallevent
extends baseevent {
    private List<rewardentry> rewards = new ArrayList<rewardentry>();
    private int rewardIntervalSeconds;
    private int tickCounter;

    public minikeyallevent(kenievent plugin) {
        super(plugin, "minikeyall");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        this.rewards.clear();
        String base = "events.minikeyall.";
        this.rewardIntervalSeconds = this.plugin.getConfig().getInt(base + "reward-interval-seconds", 60);
        ConfigurationSection section = this.plugin.getConfig().getConfigurationSection(base + "rewards");
        if (section == null) {
            return;
        }
        for (String key : section.getKeys(false)) {
            ConfigurationSection rewardSection = section.getConfigurationSection(key);
            if (rewardSection == null) continue;
            double chance = rewardSection.getDouble("chance", 100.0);
            int min = rewardSection.getInt("min", 1);
            int max = rewardSection.getInt("max", 1);
            List commands = rewardSection.getStringList("commands");
            this.rewards.add(new rewardentry(key, chance, min, max, commands));
        }
    }

    @Override
    protected void onStart() {
        this.tickCounter = 0;
    }

    @Override
    protected void onStop() {
        this.tickCounter = 0;
    }

    @Override
    protected void onTick() {
        ++this.tickCounter;
        if (this.tickCounter >= this.rewardIntervalSeconds) {
            this.tickCounter = 0;
            this.rollAndGiveReward();
        }
    }

    private void rollAndGiveReward() {
        if (this.rewards.isEmpty()) {
            return;
        }
        ArrayList<rewardentry> shuffled = new ArrayList<rewardentry>(this.rewards);
        Collections.shuffle(shuffled);
        for (rewardentry reward : shuffled) {
            double roll = ThreadLocalRandom.current().nextDouble(100.0);
            if (roll > reward.chance) continue;
            int amount = reward.min == reward.max ? reward.min : ThreadLocalRandom.current().nextInt(reward.min, reward.max + 1);
            for (String cmd : reward.commands) {
                String parsed = cmd.replace("{amount}", String.valueOf(amount));
                Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
            }
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{reward}", reward.id);
            ph.put("{amount}", String.valueOf(amount));
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.plugin.getMessageManager().send(player, "minikeyall-reward", ph);
            }
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            this.plugin.getMessageManager().send(player, "minikeyall-no-reward");
        }
    }

    private static class rewardentry {
        final String id;
        final double chance;
        final int min;
        final int max;
        final List<String> commands;

        rewardentry(String id, double chance, int min, int max, List<String> commands) {
            this.id = id;
            this.chance = chance;
            this.min = min;
            this.max = max;
            this.commands = commands;
        }
    }
}

