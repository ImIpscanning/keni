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
import java.util.HashMap;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;

public class keyallevent
extends baseevent {
    private List<rewardentry> rewards = new ArrayList<rewardentry>();

    public keyallevent(kenievent plugin) {
        super(plugin, "keyall");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        this.rewards.clear();
        ConfigurationSection section = this.plugin.getConfig().getConfigurationSection("events.keyall.rewards");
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
        boolean anyRewardGiven = false;
        for (rewardentry reward : this.rewards) {
            double roll = ThreadLocalRandom.current().nextDouble(100.0);
            if (roll > reward.chance) continue;
            int amount = reward.min == reward.max ? reward.min : ThreadLocalRandom.current().nextInt(reward.min, reward.max + 1);
            for (String cmd : reward.commands) {
                String parsed = cmd.replace("{amount}", String.valueOf(amount));
                Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
            }
            anyRewardGiven = true;
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{reward}", reward.id);
            ph.put("{amount}", String.valueOf(amount));
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.plugin.getMessageManager().send(player, "keyall-reward", ph);
            }
        }
        if (!anyRewardGiven) {
            for (Player player : Bukkit.getOnlinePlayers()) {
                this.plugin.getMessageManager().send(player, "keyall-no-reward");
            }
        }
    }

    @Override
    protected void onStop() {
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

