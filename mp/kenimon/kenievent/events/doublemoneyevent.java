/*
 * Decompiled with CFR 0.152.
 */
package mp.kenimon.kenievent.events;

import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;

public class doublemoneyevent
extends baseevent {
    private double moneyMultiplier;

    public doublemoneyevent(kenievent plugin) {
        super(plugin, "double_money");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        this.moneyMultiplier = this.plugin.getConfig().getDouble("events.double_money.money-multiplier", 2.0);
    }

    @Override
    protected void onStart() {
        this.plugin.getMultiplierManager().addMultiplier("double_money", this.moneyMultiplier);
    }

    @Override
    protected void onStop() {
        this.plugin.getMultiplierManager().removeMultiplier("double_money");
    }

    @Override
    protected double getMultiplier() {
        return this.moneyMultiplier;
    }
}

