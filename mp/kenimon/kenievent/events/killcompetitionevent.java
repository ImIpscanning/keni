/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.papermc.paper.scoreboard.numbers.NumberFormat
 *  org.bukkit.Bukkit
 *  org.bukkit.command.CommandSender
 *  org.bukkit.entity.Player
 *  org.bukkit.scoreboard.Criteria
 *  org.bukkit.scoreboard.DisplaySlot
 *  org.bukkit.scoreboard.Objective
 *  org.bukkit.scoreboard.Scoreboard
 */
package mp.kenimon.kenievent.events;

import io.papermc.paper.scoreboard.numbers.NumberFormat;
import java.util.Arrays;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;
import mp.kenimon.kenievent.events.baseevent;
import mp.kenimon.kenievent.kenievent;
import mp.kenimon.kenievent.utils.colorutil;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scoreboard.Criteria;
import org.bukkit.scoreboard.DisplaySlot;
import org.bukkit.scoreboard.Objective;
import org.bukkit.scoreboard.Scoreboard;

public class killcompetitionevent
extends baseevent {
    private final Map<UUID, Integer> killCounts = new ConcurrentHashMap<UUID, Integer>();
    private final Map<UUID, String> playerNames = new ConcurrentHashMap<UUID, String>();
    private Scoreboard scoreboard;
    private Objective objective;
    private int topCount;
    private Map<Integer, List<String>> rewardCommands = new LinkedHashMap<Integer, List<String>>();
    private List<String> scoreboardLines;
    private String scoreboardTitle;
    private int scoreboardUpdateInterval;

    public killcompetitionevent(kenievent plugin) {
        super(plugin, "killcompetition");
    }

    @Override
    protected void loadConfig() {
        super.loadConfig();
        String base = "events.killcompetition.";
        this.topCount = this.plugin.getConfig().getInt(base + "top-count", 3);
        this.scoreboardUpdateInterval = this.plugin.getConfig().getInt(base + "scoreboard-update-interval", 20);
        this.rewardCommands.clear();
        for (int i = 1; i <= this.topCount; ++i) {
            List cmds = this.plugin.getConfig().getStringList(base + "rewards.position-" + i);
            if (cmds.isEmpty()) continue;
            this.rewardCommands.put(i, cmds);
        }
        this.scoreboardTitle = this.plugin.getMessageManager().getRawOrNull("killcompetition-scoreboard-title");
        if (this.scoreboardTitle == null) {
            this.scoreboardTitle = colorutil.translate("&#FF4444&l\u2694 Kill Competition \u2694");
        }
    }

    @Override
    protected void onStart() {
        this.killCounts.clear();
        this.playerNames.clear();
        this.createScoreboard();
    }

    @Override
    protected void onStop() {
        this.giveRewards();
        this.removeScoreboard();
        this.killCounts.clear();
        this.playerNames.clear();
    }

    @Override
    protected void onTick() {
        if (this.remainingSeconds % Math.max(1, this.scoreboardUpdateInterval / 20) == 0) {
            this.updateScoreboard();
        }
    }

    public void addKill(Player killer) {
        if (!this.active) {
            return;
        }
        UUID uuid = killer.getUniqueId();
        this.killCounts.merge(uuid, 1, Integer::sum);
        this.playerNames.put(uuid, killer.getName());
    }

    public List<Map.Entry<UUID, Integer>> getTopPlayers() {
        return this.killCounts.entrySet().stream().sorted(Map.Entry.comparingByValue().reversed()).limit(this.topCount).collect(Collectors.toList());
    }

    public int getKills(UUID uuid) {
        return this.killCounts.getOrDefault(uuid, 0);
    }

    private void createScoreboard() {
        this.scoreboard = Bukkit.getScoreboardManager().getNewScoreboard();
        this.objective = this.scoreboard.registerNewObjective("ke_killcomp", Criteria.DUMMY, colorutil.translate(this.scoreboardTitle));
        this.objective.setDisplaySlot(DisplaySlot.SIDEBAR);
        try {
            this.objective.numberFormat(NumberFormat.blank());
        }
        catch (NoClassDefFoundError | NoSuchMethodError ignored) {
            this.plugin.getLogger().info("Server does not support NumberFormat. Scoreboard numbers will be visible.");
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.setScoreboard(this.scoreboard);
        }
        this.updateScoreboard();
    }

    private void updateScoreboard() {
        if (this.scoreboard == null || this.objective == null) {
            return;
        }
        for (String entry : this.scoreboard.getEntries()) {
            this.scoreboard.resetScores(entry);
        }
        List<String> template = this.plugin.getMessageManager().getStringList("killcompetition-scoreboard-lines");
        if (template.isEmpty()) {
            template = Arrays.asList("", "&e\u23f1 Tiempo: &f{time}", "", "&6\u2460 &f{top_1_name} &7- &e{top_1_kills} kills", "&7\u2461 &f{top_2_name} &7- &e{top_2_kills} kills", "&8\u2462 &f{top_3_name} &7- &e{top_3_kills} kills", "", "&aTu: &f{player_kills} kills", "");
        }
        List<Map.Entry<UUID, Integer>> top = this.getTopPlayers();
        int score = template.size();
        for (String line : template) {
            String processed = line.replace("{time}", this.formatTime(this.remainingSeconds));
            for (int i = 1; i <= this.topCount; ++i) {
                if (i <= top.size()) {
                    Map.Entry<UUID, Integer> entry = top.get(i - 1);
                    String name = this.playerNames.getOrDefault(entry.getKey(), "---");
                    processed = processed.replace("{top_" + i + "_name}", name).replace("{top_" + i + "_kills}", String.valueOf(entry.getValue()));
                    continue;
                }
                processed = processed.replace("{top_" + i + "_name}", "---").replace("{top_" + i + "_kills}", "0");
            }
            processed = processed.replace("{player_kills}", "0");
            String finalLine = this.getUniquePrefix(score) + colorutil.translate(processed);
            this.objective.getScore(finalLine).setScore(score);
            --score;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getScoreboard() == this.scoreboard) continue;
            player.setScoreboard(this.scoreboard);
        }
    }

    private void removeScoreboard() {
        if (this.scoreboard == null) {
            return;
        }
        for (Player player : Bukkit.getOnlinePlayers()) {
            if (player.getScoreboard() != this.scoreboard) continue;
            player.setScoreboard(Bukkit.getScoreboardManager().getMainScoreboard());
        }
        if (this.objective != null) {
            try {
                this.objective.unregister();
            }
            catch (IllegalStateException illegalStateException) {
                // empty catch block
            }
        }
        this.scoreboard = null;
        this.objective = null;
    }

    private String getUniquePrefix(int index) {
        StringBuilder prefix = new StringBuilder();
        String hex = Integer.toHexString(index);
        for (char c : hex.toCharArray()) {
            prefix.append("\u00a7").append(c);
        }
        prefix.append("\u00a7r");
        return prefix.toString();
    }

    private void giveRewards() {
        List<Map.Entry<UUID, Integer>> top = this.getTopPlayers();
        for (int i = 0; i < top.size(); ++i) {
            List<String> cmds;
            int position = i + 1;
            Map.Entry<UUID, Integer> entry = top.get(i);
            String playerName = this.playerNames.getOrDefault(entry.getKey(), "???");
            int kills = entry.getValue();
            if (kills <= 0 || (cmds = this.rewardCommands.get(position)) == null || cmds.isEmpty()) continue;
            for (String cmd : cmds) {
                String parsed = cmd.replace("{player}", playerName).replace("{kills}", String.valueOf(kills)).replace("{position}", String.valueOf(position));
                Bukkit.dispatchCommand((CommandSender)Bukkit.getConsoleSender(), (String)parsed);
            }
            Player winner = Bukkit.getPlayer((UUID)entry.getKey());
            if (winner == null || !winner.isOnline()) continue;
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{position}", String.valueOf(position));
            ph.put("{kills}", String.valueOf(kills));
            this.plugin.getMessageManager().send(winner, "killcompetition-reward", ph);
        }
        this.broadcastResults(top);
    }

    private void broadcastResults(List<Map.Entry<UUID, Integer>> top) {
        String header = this.plugin.getMessageManager().getRaw("killcompetition-results-header");
        if (header != null) {
            Bukkit.broadcastMessage((String)header);
        }
        for (int i = 0; i < top.size(); ++i) {
            Map.Entry<UUID, Integer> entry = top.get(i);
            String name = this.playerNames.getOrDefault(entry.getKey(), "???");
            HashMap<String, String> ph = new HashMap<String, String>();
            ph.put("{position}", String.valueOf(i + 1));
            ph.put("{player}", name);
            ph.put("{kills}", String.valueOf(entry.getValue()));
            String line = this.plugin.getMessageManager().get("killcompetition-results-entry", ph);
            if (line == null) continue;
            Bukkit.broadcastMessage((String)line);
        }
    }
}

