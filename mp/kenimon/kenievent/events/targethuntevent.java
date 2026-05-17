/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.Bukkit
 *  org.bukkit.ChatColor
 *  org.bukkit.Location
 *  org.bukkit.World
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.event.EventHandler
 *  org.bukkit.event.EventPriority
 *  org.bukkit.event.entity.EntityResurrectEvent
 *  org.bukkit.event.entity.PlayerDeathEvent
 *  org.bukkit.event.player.PlayerCommandPreprocessEvent
 *  org.bukkit.event.player.PlayerMoveEvent
 *  org.bukkit.event.player.PlayerQuitEvent
 *  org.bukkit.plugin.Plugin
 *  org.bukkit.potion.PotionEffect
 *  org.bukkit.potion.PotionEffectType
 *  org.bukkit.scoreboard.Scoreboard
 *  org.bukkit.scoreboard.Team
 *  org.bukkit.scoreboard.Team$Option
 *  org.bukkit.scoreboard.Team$OptionStatus
 */
package mp.kenimon.kenievent.events;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.Collectors;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.entity.EntityResurrectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.Plugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scoreboard.Scoreboard;
import org.bukkit.scoreboard.Team;

public class targethuntevent
extends baseevent {
    private Player target;
    private Set<String> blockedRegions = new HashSet<String>();
    private String teleportWorld;
    private double teleportX;
    private double teleportY;
    private double teleportZ;
    private float teleportYaw;
    private float teleportPitch;
    private List<PotionEffectType> targetEffectTypes;
    private List<Integer> targetEffectAmplifiers;
    private boolean glowEnabled;
    private ChatColor glowColor;
    private Team glowTeam;
    private Set<String> commandWhitelist = new HashSet<String>();
    private List<String> killRewardCommands = new ArrayList<String>();
    private boolean surviveRewardsEnabled;
    private List<String> surviveRewardCommands = new ArrayList<String>();
    private int minPlayers;
    private Set<String> excludedSelectionRegions = new HashSet<String>();
    private boolean targetWasKilled;

    public targethuntevent(kenievent plugin) {
        super(plugin, "target_hunt");
        this.targetEffectTypes = new ArrayList<PotionEffectType>();
        this.targetEffectAmplifiers = new ArrayList<Integer>();
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.target_hunt.";
        this.minPlayers = this.plugin.getConfig().getInt(base + "min-players", 1);
        this.blockedRegions = this.plugin.getConfig().getStringList(base + "blocked-regions").stream().map(String::toLowerCase).collect(Collectors.toSet());
        this.excludedSelectionRegions = this.plugin.getConfig().getStringList(base + "excluded-selection-regions").stream().map(String::toLowerCase).collect(Collectors.toSet());
        this.teleportWorld = this.plugin.getConfig().getString(base + "teleport.world", "world");
        this.teleportX = this.plugin.getConfig().getDouble(base + "teleport.x", 0.0);
        this.teleportY = this.plugin.getConfig().getDouble(base + "teleport.y", 64.0);
        this.teleportZ = this.plugin.getConfig().getDouble(base + "teleport.z", 0.0);
        this.teleportYaw = (float)this.plugin.getConfig().getDouble(base + "teleport.yaw", 0.0);
        this.teleportPitch = (float)this.plugin.getConfig().getDouble(base + "teleport.pitch", 0.0);
        this.targetEffectTypes.clear();
        this.targetEffectAmplifiers.clear();
        List effectsList = this.plugin.getConfig().getMapList(base + "target-effects");
        for (Map effectMap : effectsList) {
            PotionEffectType type;
            Object typeObj = effectMap.get("type");
            String typeName = (typeObj != null ? typeObj.toString() : "SPEED").toUpperCase();
            int amplifier = 0;
            Object ampObj = effectMap.get("amplifier");
            if (ampObj instanceof Number) {
                amplifier = ((Number)ampObj).intValue();
            }
            if ((type = PotionEffectType.getByName((String)typeName)) != null) {
                this.targetEffectTypes.add(type);
                this.targetEffectAmplifiers.add(amplifier);
                continue;
            }
            this.plugin.getLogger().warning("Invalid target effect type: " + typeName + ". Skipping.");
        }
        this.glowEnabled = this.plugin.getConfig().getBoolean(base + "target-glow.enabled", true);
        String colorName = this.plugin.getConfig().getString(base + "target-glow.color", "RED").toUpperCase();
        try {
            this.glowColor = ChatColor.valueOf((String)colorName);
        }
        catch (IllegalArgumentException e) {
            this.glowColor = ChatColor.RED;
            this.plugin.getLogger().warning("Invalid glow color '" + colorName + "' for target_hunt. Using RED.");
        }
        this.commandWhitelist = this.plugin.getConfig().getStringList(base + "command-whitelist").stream().map(String::toLowerCase).collect(Collectors.toSet());
        this.killRewardCommands = this.plugin.getConfig().getStringList(base + "kill-reward-commands");
        this.surviveRewardsEnabled = this.plugin.getConfig().getBoolean(base + "survive-rewards.enabled", false);
        this.surviveRewardCommands = this.plugin.getConfig().getStringList(base + "survive-rewards.commands");
    }

    @Override
    protected void onStart() {
        this.targetWasKilled = false;
        if (!this.selectTarget()) {
            Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
                if (this.active) {
                    this.stop();
                }
            }, 1L);
        }
    }

    @Override
    protected void onStop() {
        if (this.target != null && this.target.isOnline() && !this.targetWasKilled) {
            this.handleTargetSurvived();
        }
        this.clearTarget();
    }

    @Override
    protected String formatTitle() {
        return this.bossbarTitle.replace("{time}", this.formatTime(this.remainingSeconds)).replace("{target}", this.target != null ? this.target.getName() : "???");
    }

    private void handleTargetSurvived() {
        if (!this.surviveRewardsEnabled || this.target == null || !this.target.isOnline()) {
            return;
        }
        HashMap<String, String> ph = new HashMap<String, String>();
        ph.put("{target}", this.target.getName());
        this.broadcastMessage("target-survived", ph);
        for (String cmd : this.surviveRewardCommands) {
            String parsed = cmd.replace("{target}", this.target.getName());
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
        }
    }

    private boolean selectTarget() {
        ArrayList<Player> candidates = new ArrayList<Player>();
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (this.target != null && player.getUniqueId().equals(this.target.getUniqueId()) || this.isInExcludedRegion(player)) continue;
            candidates.add(player);
        }
        if (candidates.size() < this.minPlayers) {
            this.broadcastMessage("target-no-players", new HashMap<String, String>());
            return false;
        }
        this.target = (Player)candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
        this.applyTargetEffects(this.target);
        this.teleportToConfigured(this.target);
        this.plugin.getMessageManager().sendList(this.target, "target-selected-message");
        HashMap<String, String> ph = new HashMap<String, String>();
        ph.put("{target}", this.target.getName());
        this.broadcastMessage("target-announce", ph);
        return true;
    }

    private boolean isInExcludedRegion(Player player) {
        if (this.excludedSelectionRegions.isEmpty()) {
            return false;
        }
        if (!this.plugin.getWorldGuardHook().isAvailable()) {
            return false;
        }
        return this.plugin.getWorldGuardHook().isInRegion(player, this.excludedSelectionRegions);
    }

    private void teleportToConfigured(Player player) {
        World world = Bukkit.getWorld((String)this.teleportWorld);
        if (world == null) {
            this.plugin.getLogger().warning("Target hunt teleport world '" + this.teleportWorld + "' not found!");
            return;
        }
        Location loc = new Location(world, this.teleportX, this.teleportY, this.teleportZ, this.teleportYaw, this.teleportPitch);
        Bukkit.getScheduler().runTask((Plugin)this.plugin, () -> player.teleport(loc));
    }

    private void applyTargetEffects(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        if (this.glowEnabled) {
            player.setGlowing(true);
            this.applyGlowColor(player);
        }
        for (int i = 0; i < this.targetEffectTypes.size(); ++i) {
            PotionEffectType type = this.targetEffectTypes.get(i);
            int amplifier = this.targetEffectAmplifiers.get(i);
            player.addPotionEffect(new PotionEffect(type, Integer.MAX_VALUE, amplifier, true, true, true));
        }
    }

    private void removeTargetEffects(Player player) {
        if (player == null || !player.isOnline()) {
            return;
        }
        player.setGlowing(false);
        this.removeGlowColor(player);
        for (PotionEffectType type : this.targetEffectTypes) {
            player.removePotionEffect(type);
        }
    }

    private void applyGlowColor(Player player) {
        Scoreboard scoreboard = Bukkit.getScoreboardManager().getMainScoreboard();
        String teamName = "ke_target_glow";
        this.glowTeam = scoreboard.getTeam(teamName);
        if (this.glowTeam == null) {
            this.glowTeam = scoreboard.registerNewTeam(teamName);
        }
        this.glowTeam.setColor(this.glowColor);
        this.glowTeam.setOption(Team.Option.NAME_TAG_VISIBILITY, Team.OptionStatus.ALWAYS);
        this.glowTeam.addEntry(player.getName());
    }

    private void removeGlowColor(Player player) {
        if (this.glowTeam != null) {
            this.glowTeam.removeEntry(player.getName());
            if (this.glowTeam.getSize() == 0) {
                try {
                    this.glowTeam.unregister();
                }
                catch (IllegalStateException illegalStateException) {
                    // empty catch block
                }
                this.glowTeam = null;
            }
        }
    }

    private void clearTarget() {
        if (this.target != null) {
            this.removeTargetEffects(this.target);
        }
        this.target = null;
    }

    @EventHandler(priority=EventPriority.MONITOR, ignoreCancelled=true)
    public void onTotemPop(EntityResurrectEvent event) {
        if (!this.active || this.target == null) {
            return;
        }
        if (!(event.getEntity() instanceof Player)) {
            return;
        }
        Player player = (Player)event.getEntity();
        if (!player.getUniqueId().equals(this.target.getUniqueId())) {
            return;
        }
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active && this.target != null && this.target.isOnline() && this.target.getUniqueId().equals(player.getUniqueId())) {
                this.applyTargetEffects(this.target);
            }
        }, 5L);
    }

    @EventHandler
    public void onTargetQuit(PlayerQuitEvent event) {
        if (!this.active || this.target == null) {
            return;
        }
        if (!event.getPlayer().getUniqueId().equals(this.target.getUniqueId())) {
            return;
        }
        Player quitter = event.getPlayer();
        this.targetWasKilled = true;
        HashMap<String, String> ph = new HashMap<String, String>();
        ph.put("{target}", quitter.getName());
        this.broadcastMessage("target-disconnected", ph);
        this.removeGlowColor(quitter);
        if (quitter.isOnline()) {
            quitter.setHealth(0.0);
        }
        this.target = null;
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active) {
                this.stop();
            }
        }, 1L);
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onTargetCommand(PlayerCommandPreprocessEvent event) {
        if (!this.active || this.target == null) {
            return;
        }
        if (!event.getPlayer().getUniqueId().equals(this.target.getUniqueId())) {
            return;
        }
        String baseCommand = event.getMessage().substring(1).toLowerCase().split(" ")[0];
        if (this.commandWhitelist.contains(baseCommand)) {
            return;
        }
        event.setCancelled(true);
        this.plugin.getMessageManager().send(event.getPlayer(), "target-no-commands");
    }

    @EventHandler(priority=EventPriority.HIGHEST, ignoreCancelled=true)
    public void onTargetMove(PlayerMoveEvent event) {
        if (!this.active || this.target == null) {
            return;
        }
        if (event.getTo() == null) {
            return;
        }
        if (!event.getPlayer().getUniqueId().equals(this.target.getUniqueId())) {
            return;
        }
        if (event.getFrom().getBlockX() == event.getTo().getBlockX() && event.getFrom().getBlockY() == event.getTo().getBlockY() && event.getFrom().getBlockZ() == event.getTo().getBlockZ()) {
            return;
        }
        if (!this.plugin.getWorldGuardHook().isAvailable()) {
            return;
        }
        if (this.blockedRegions.isEmpty()) {
            return;
        }
        if (this.plugin.getWorldGuardHook().isInRegion(event.getPlayer(), this.blockedRegions)) {
            this.teleportToConfigured(event.getPlayer());
            this.plugin.getMessageManager().send(event.getPlayer(), "target-blocked-region");
        }
    }

    @EventHandler
    public void onTargetDeath(PlayerDeathEvent event) {
        if (!this.active || this.target == null) {
            return;
        }
        Player victim = event.getEntity();
        if (!victim.getUniqueId().equals(this.target.getUniqueId())) {
            return;
        }
        Player killer = victim.getKiller();
        this.targetWasKilled = true;
        this.removeTargetEffects(victim);
        if (killer != null) {
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{target}", this.target.getName());
            ph.put("{killer}", killer.getName());
            this.broadcastMessage("target-killed", ph);
            this.executeKillRewards(killer, victim);
        }
        this.target = null;
        Bukkit.getScheduler().runTaskLater((Plugin)this.plugin, () -> {
            if (this.active) {
                this.stop();
            }
        }, 1L);
    }

    private void executeKillRewards(Player killer, Player victim) {
        if (this.killRewardCommands == null || this.killRewardCommands.isEmpty()) {
            return;
        }
        for (String cmd : this.killRewardCommands) {
            String parsed = cmd.replace("{killer}", killer.getName()).replace("{target}", victim.getName());
            Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
        }
    }
}

