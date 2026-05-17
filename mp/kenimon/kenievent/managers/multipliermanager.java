/*
 * Decompiled with CFR 0.152.
 */
package mp.kenimon.kenievent.managers;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import mp.kenimon.kenievent.kenievent;

public class multipliermanager {
    private final kenievent plugin;
    private final Map<String, Double> activeMultipliers = new ConcurrentHashMap<String, Double>();
    private double baseMoneyPerKill;

    public multipliermanager(kenievent plugin) {
        this.plugin = plugin;
        this.reload();
    }

    public void reload() {
        this.baseMoneyPerKill = this.plugin.getConfig().getDouble("base-money-per-kill", 50.0);
    }

    public void addMultiplier(String source, double multiplier) {
        this.activeMultipliers.put(source, multiplier);
    }

    public void removeMultiplier(String source) {
        this.activeMultipliers.remove(source);
    }

    public double calculateKillMoney() {
        double totalMultiplier = 1.0;
        for (double mult : this.activeMultipliers.values()) {
            totalMultiplier += mult - 1.0;
        }
        return this.baseMoneyPerKill * totalMultiplier;
    }

    public double getMiningMultiplier() {
        Double mult = this.activeMultipliers.get("mining_x2");
        return mult != null ? mult : 1.0;
    }

    public double getBaseMoneyPerKill() {
        return this.baseMoneyPerKill;
    }

    public boolean isMultiplierActive(String source) {
        return this.activeMultipliers.containsKey(source);
    }

    public double getTotalKillMultiplier() {
        double total = 1.0;
        for (double mult : this.activeMultipliers.values()) {
            total += mult - 1.0;
        }
        return total;
    }
}

