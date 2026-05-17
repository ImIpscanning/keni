/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  me.catalysmrl.catamines.api.events.CataMineBlockBreakEvent
 *  me.catalysmrl.catamines.mine.components.composition.CataMineBlock
 *  me.catalysmrl.catamines.mine.components.composition.drop.CataMineItem
 *  org.bukkit.Bukkit
 *  org.bukkit.Location
 *  org.bukkit.Material
 *  org.bukkit.block.Block
 *  org.bukkit.enchantments.Enchantment
 *  org.bukkit.entity.Entity
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.HandlerList
 *  org.bukkit.event.Listener
 *  org.bukkit.event.block.BlockBreakEvent
 *  org.bukkit.inventory.ItemStack
 *  org.bukkit.plugin.Plugin
 */
package mp.kenimon.kenievent.events;

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import me.catalysmrl.catamines.api.events.CataMineBlockBreakEvent;
import me.catalysmrl.catamines.mine.components.composition.CataMineBlock;
import me.catalysmrl.catamines.mine.components.composition.drop.CataMineItem;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

public class miningx2event
extends baseevent {
    private int multiplier;
    private Set<Material> blacklistedBlocks = new HashSet<Material>();
    private boolean respectFortune;
    private boolean respectSilkTouch;
    private boolean autopickupEnabled;
    private boolean worldguardEnabled;
    private Set<String> blacklistedRegions = new HashSet<String>();
    private Set<String> whitelistedRegions = new HashSet<String>();
    private boolean cataminesEnabled;
    private Listener cataMinesListener;

    public miningx2event(kenievent plugin) {
        super(plugin, "mining_x2");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.mining_x2.";
        this.multiplier = this.plugin.getConfig().getInt(base + "multiplier", 2);
        this.respectFortune = this.plugin.getConfig().getBoolean(base + "respect-fortune", true);
        this.respectSilkTouch = this.plugin.getConfig().getBoolean(base + "respect-silk-touch", true);
        this.autopickupEnabled = this.plugin.getConfig().getBoolean("autopickup-enabled", true);
        this.worldguardEnabled = this.plugin.getConfig().getBoolean(base + "worldguard.enabled", true);
        boolean configCatamines = this.plugin.getConfig().getBoolean(base + "catamines.enabled", false);
        boolean bl = this.cataminesEnabled = configCatamines && this.isCataMinesAvailable();
        if (configCatamines && !this.cataminesEnabled) {
            this.plugin.getLogger().warning("CataMines integration enabled in config but CataMines plugin not found!");
        }
        this.blacklistedBlocks = this.plugin.getConfig().getStringList(base + "blacklisted-blocks").stream().map(s -> {
            try {
                return Material.valueOf((String)s.toUpperCase());
            }
            catch (IllegalArgumentException e) {
                return null;
            }
        }).filter(Objects::nonNull).collect(Collectors.toSet());
        this.blacklistedRegions = this.plugin.getConfig().getStringList(base + "worldguard.blacklisted-regions").stream().map(String::toLowerCase).collect(Collectors.toSet());
        this.whitelistedRegions = this.plugin.getConfig().getStringList(base + "worldguard.whitelisted-regions").stream().map(String::toLowerCase).collect(Collectors.toSet());
    }

    @Override
    protected void onStart() {
        this.plugin.getMultiplierManager().addMultiplier("mining_x2", this.multiplier);
        if (this.cataminesEnabled) {
            this.registerCataMinesListener();
        }
    }

    @Override
    protected void onStop() {
        this.plugin.getMultiplierManager().removeMultiplier("mining_x2");
        if (this.cataMinesListener != null) {
            HandlerList.unregisterAll((Listener)this.cataMinesListener);
            this.cataMinesListener = null;
        }
    }

    @Override
    protected double getMultiplier() {
        return this.multiplier;
    }

    private void registerCataMinesListener() {
        try {
            this.cataMinesListener = new CataMinesHandler();
            Bukkit.getPluginManager().registerEvents(this.cataMinesListener, (Plugin)this.plugin);
            this.plugin.getLogger().info("CataMines integration enabled for Mining x2.");
        }
        catch (Exception | NoClassDefFoundError e) {
            this.plugin.getLogger().warning("Failed to register CataMines listener: " + e.getMessage());
            this.cataminesEnabled = false;
        }
    }

    @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
    public void onBlockBreak(BlockBreakEvent event) {
        if (!this.active) {
            return;
        }
        if (this.cataminesEnabled) {
            return;
        }
        Player player = event.getPlayer();
        Block block = event.getBlock();
        if (this.blacklistedBlocks.contains(block.getType())) {
            return;
        }
        if (!this.checkWorldGuardRegions(block.getLocation())) {
            return;
        }
        ItemStack tool = player.getInventory().getItemInMainHand();
        if (this.respectSilkTouch && tool != null && tool.containsEnchantment(Enchantment.SILK_TOUCH)) {
            return;
        }
        this.duplicateNormalDrops(player, event, tool);
    }

    private void duplicateNormalDrops(Player player, BlockBreakEvent event, ItemStack tool) {
        Collection drops = this.respectFortune ? event.getBlock().getDrops(tool, (Entity)player) : event.getBlock().getDrops(tool);
        if (drops.isEmpty()) {
            return;
        }
        event.setDropItems(false);
        double miningMult = this.plugin.getMultiplierManager().getMiningMultiplier();
        for (ItemStack drop : drops) {
            ItemStack multiplied = drop.clone();
            multiplied.setAmount((int)((double)drop.getAmount() * miningMult));
            this.giveItemToPlayer(player, multiplied, event.getBlock().getLocation());
        }
    }

    private void giveItemToPlayer(Player player, ItemStack item, Location location) {
        boolean hasAutopickup;
        boolean bl = hasAutopickup = this.autopickupEnabled && Bukkit.getPluginManager().getPlugin("AutoPickup") != null;
        if (hasAutopickup) {
            HashMap overflow = player.getInventory().addItem(new ItemStack[]{item});
            for (ItemStack leftover : overflow.values()) {
                player.getWorld().dropItemNaturally(location, leftover);
            }
        } else {
            player.getWorld().dropItemNaturally(location, item);
        }
    }

    private boolean checkWorldGuardRegions(Location location) {
        if (!this.worldguardEnabled || !this.plugin.getWorldGuardHook().isAvailable()) {
            return true;
        }
        if (!this.whitelistedRegions.isEmpty() && !this.plugin.getWorldGuardHook().isInBlacklistedRegion(location, this.whitelistedRegions)) {
            return false;
        }
        return this.blacklistedRegions.isEmpty() || !this.plugin.getWorldGuardHook().isInBlacklistedRegion(location, this.blacklistedRegions);
    }

    private boolean isCataMinesAvailable() {
        return Bukkit.getPluginManager().getPlugin("CataMines") != null;
    }

    private class CataMinesHandler
    implements Listener {
        private CataMinesHandler() {
        }

        @EventHandler(priority=EventPriority.HIGH, ignoreCancelled=true)
        public void onCataMineBreak(CataMineBlockBreakEvent event) {
            if (!miningx2event.this.active) {
                return;
            }
            BlockBreakEvent bukkitEvent = event.getBlockBreakEvent();
            Player player = bukkitEvent.getPlayer();
            Block block = bukkitEvent.getBlock();
            if (miningx2event.this.blacklistedBlocks.contains(block.getType())) {
                return;
            }
            if (!miningx2event.this.checkWorldGuardRegions(block.getLocation())) {
                return;
            }
            ItemStack tool = player.getInventory().getItemInMainHand();
            if (miningx2event.this.respectSilkTouch && tool != null && tool.containsEnchantment(Enchantment.SILK_TOUCH)) {
                return;
            }
            CataMineBlock cataMineBlock = event.getCataMineBlock();
            List items = cataMineBlock.getItems();
            if (items != null && !items.isEmpty()) {
                for (CataMineItem cataMineItem : items) {
                    int extraAmount;
                    ItemStack itemStack = cataMineItem.getItem();
                    if (itemStack == null || itemStack.getType() == Material.AIR || (extraAmount = itemStack.getAmount() * (miningx2event.this.multiplier - 1)) <= 0) continue;
                    ItemStack extraDrop = itemStack.clone();
                    extraDrop.setAmount(extraAmount);
                    miningx2event.this.giveItemToPlayer(player, extraDrop, block.getLocation());
                }
            } else {
                miningx2event.this.duplicateNormalDrops(player, bukkitEvent, tool);
            }
        }
    }
}

