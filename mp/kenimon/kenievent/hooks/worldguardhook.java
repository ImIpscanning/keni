/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.hooks;

import java.lang.reflect.Method;
import java.util.Set;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;

public class worldguardhook {
    private final kenievent plugin;
    private boolean available;
    private Object regionContainer;
    private Method getRegionManagerMethod;
    private Method getApplicableRegionsMethod;

    public worldguardhook(kenievent plugin) {
        this.plugin = plugin;
        this.available = false;
        this.hookIntoWorldGuard();
    }

    private void hookIntoWorldGuard() {
        if (Bukkit.getPluginManager().getPlugin("WorldGuard") == null) {
            this.plugin.getLogger().info("WorldGuard not found. Region features disabled.");
            return;
        }
        try {
            Class<?> wgClass = Class.forName("com.sk89q.worldguard.WorldGuard");
            Object wgInstance = wgClass.getMethod("getInstance", new Class[0]).invoke(null, new Object[0]);
            Object platform = wgClass.getMethod("getPlatform", new Class[0]).invoke(wgInstance, new Object[0]);
            this.regionContainer = platform.getClass().getMethod("getRegionContainer", new Class[0]).invoke(platform, new Object[0]);
            this.getRegionManagerMethod = this.regionContainer.getClass().getMethod("get", Class.forName("com.sk89q.worldedit.world.World"));
            this.available = true;
            this.plugin.getLogger().info("WorldGuard hooked successfully (v7+).");
        }
        catch (Exception e) {
            this.plugin.getLogger().warning("WorldGuard hook failed: " + e.getMessage());
            this.available = false;
        }
    }

    public boolean isInRegion(Player player, Set<String> regionNames) {
        if (!this.available || regionNames == null || regionNames.isEmpty()) {
            return false;
        }
        try {
            return this.isInRegionInternal(player.getLocation(), regionNames);
        }
        catch (Exception e) {
            this.plugin.getLogger().warning("Error checking region for player " + player.getName() + ": " + e.getMessage());
            return false;
        }
    }

    private boolean isInRegionInternal(Location loc, Set<String> regionNames) throws Exception {
        Class<?> bukkitAdapterClass = Class.forName("com.sk89q.worldedit.bukkit.BukkitAdapter");
        Method adaptWorldMethod = bukkitAdapterClass.getMethod("adapt", World.class);
        Object weWorld = adaptWorldMethod.invoke(null, loc.getWorld());
        Object regionManager = this.getRegionManagerMethod.invoke(this.regionContainer, weWorld);
        if (regionManager == null) {
            return false;
        }
        Class<?> bv3Class = Class.forName("com.sk89q.worldedit.math.BlockVector3");
        Method atMethod = bv3Class.getMethod("at", Integer.TYPE, Integer.TYPE, Integer.TYPE);
        Object blockVector = atMethod.invoke(null, loc.getBlockX(), loc.getBlockY(), loc.getBlockZ());
        Method getApplicable = regionManager.getClass().getMethod("getApplicableRegions", bv3Class);
        Object applicableRegionSet = getApplicable.invoke(regionManager, blockVector);
        Method getRegions = applicableRegionSet.getClass().getMethod("getRegions", new Class[0]);
        Iterable regions = (Iterable)getRegions.invoke(applicableRegionSet, new Object[0]);
        for (Object region : regions) {
            Method getIdMethod = region.getClass().getMethod("getId", new Class[0]);
            String regionId = (String)getIdMethod.invoke(region, new Object[0]);
            if (!regionNames.contains(regionId.toLowerCase())) continue;
            return true;
        }
        return false;
    }

    public boolean isInBlacklistedRegion(Location loc, Set<String> blacklistedRegions) {
        if (!this.available || blacklistedRegions == null || blacklistedRegions.isEmpty()) {
            return false;
        }
        try {
            return this.isInRegionInternal(loc, blacklistedRegions);
        }
        catch (Exception e) {
            return false;
        }
    }

    public boolean isAvailable() {
        return this.available;
    }
}

