/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.hooks;

import java.lang.reflect.Method;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

public class deluxecombathook {
    private final kenievent plugin;
    private boolean available;
    private Object combatManager;
    private Method tagMethod;
    private Method untagMethod;
    private Method isInCombatMethod;

    public deluxecombathook(kenievent plugin) {
        this.plugin = plugin;
        this.available = false;
        this.hook();
    }

    private void hook() {
        if (Bukkit.getPluginManager().getPlugin("DeluxeCombat") == null) {
            this.plugin.getLogger().info("DeluxeCombat not found. Combat tag features disabled.");
            return;
        }
        try {
            Class<?> apiClass = Class.forName("nl.marido.deluxecombat.api.DeluxeCombatAPI");
            Object apiInstance = apiClass.getConstructor(new Class[0]).newInstance(new Object[0]);
            this.isInCombatMethod = apiClass.getMethod("isInCombat", Player.class);
            this.tagMethod = apiClass.getMethod("setInCombat", Player.class);
            this.untagMethod = apiClass.getMethod("removeFromCombat", Player.class);
            this.combatManager = apiInstance;
            this.available = true;
            this.plugin.getLogger().info("DeluxeCombat hooked successfully.");
        }
        catch (Exception e) {
            this.plugin.getLogger().warning("DeluxeCombat hook failed: " + e.getMessage());
            this.available = false;
        }
    }

    public void tagPlayer(Player player) {
        if (!this.available || player == null || !player.isOnline()) {
            return;
        }
        try {
            this.tagMethod.invoke(this.combatManager, player);
        }
        catch (Exception e) {
            this.plugin.getLogger().warning("Failed to tag player " + player.getName() + " with DeluxeCombat: " + e.getMessage());
        }
    }

    public void untagPlayer(Player player) {
        if (!this.available || player == null || !player.isOnline()) {
            return;
        }
        try {
            this.untagMethod.invoke(this.combatManager, player);
        }
        catch (Exception e) {
            this.plugin.getLogger().warning("Failed to untag player " + player.getName() + " from DeluxeCombat: " + e.getMessage());
        }
    }

    public boolean isInCombat(Player player) {
        if (!this.available || player == null) {
            return false;
        }
        try {
            return (Boolean)this.isInCombatMethod.invoke(this.combatManager, player);
        }
        catch (Exception e) {
            return false;
        }
    }

    public boolean isAvailable() {
        return this.available;
    }
}

