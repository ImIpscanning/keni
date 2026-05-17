/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  org.bukkit.configuration.file.FileConfiguration
 *  org.bukkit.configuration.file.YamlConfiguration
 *  org.bukkit.entity.Player
 */
package mp.kenimon.kenievent.managers;

import java.io.File;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import mp.kenimon.kenievent.kenievent;
import mp.kenimon.kenievent.utils.colorutil;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

public class messagemanager {
    private final kenievent plugin;
    private FileConfiguration messagesConfig;
    private File messagesFile;

    public messagemanager(kenievent plugin) {
        this.plugin = plugin;
        this.loadMessages();
    }

    private void loadMessages() {
        this.messagesFile = new File(this.plugin.getDataFolder(), "messages.yml");
        if (!this.messagesFile.exists()) {
            this.plugin.saveResource("messages.yml", false);
        }
        this.messagesConfig = YamlConfiguration.loadConfiguration((File)this.messagesFile);
    }

    public void reload() {
        this.messagesConfig = YamlConfiguration.loadConfiguration((File)this.messagesFile);
    }

    public String get(String key) {
        String msg = this.messagesConfig.getString(key);
        if (msg == null || msg.isEmpty()) {
            return null;
        }
        String prefix = this.messagesConfig.getString("prefix", "");
        return colorutil.translate(prefix + msg);
    }

    public String getRaw(String key) {
        String msg = this.messagesConfig.getString(key);
        if (msg == null || msg.isEmpty()) {
            return null;
        }
        return colorutil.translate(msg);
    }

    public String getRawOrNull(String key) {
        String msg = this.messagesConfig.getString(key);
        if (msg == null || msg.isEmpty()) {
            return null;
        }
        return colorutil.translate(msg);
    }

    public List<String> getStringList(String key) {
        List list = this.messagesConfig.getStringList(key);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(colorutil::translate).collect(Collectors.toList());
    }

    public List<String> getStringList(String key, Map<String, String> placeholders) {
        List list = this.messagesConfig.getStringList(key);
        if (list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(line -> {
            String result = line;
            for (Map.Entry entry : placeholders.entrySet()) {
                result = result.replace((CharSequence)entry.getKey(), (CharSequence)entry.getValue());
            }
            return colorutil.translate(result);
        }).collect(Collectors.toList());
    }

    public String get(String key, Map<String, String> placeholders) {
        String msg = this.get(key);
        if (msg == null) {
            return null;
        }
        for (Map.Entry<String, String> entry : placeholders.entrySet()) {
            msg = msg.replace(entry.getKey(), entry.getValue());
        }
        return msg;
    }

    public void send(Player player, String key) {
        if (player == null || !player.isOnline()) {
            return;
        }
        String msg = this.get(key);
        if (msg == null) {
            return;
        }
        player.sendMessage(msg);
    }

    public void send(Player player, String key, Map<String, String> placeholders) {
        if (player == null || !player.isOnline()) {
            return;
        }
        String msg = this.get(key, placeholders);
        if (msg == null) {
            return;
        }
        player.sendMessage(msg);
    }

    public void sendList(Player player, String key) {
        if (player == null || !player.isOnline()) {
            return;
        }
        List<String> lines = this.getStringList(key);
        for (String line : lines) {
            player.sendMessage(line);
        }
    }

    public void sendList(Player player, String key, Map<String, String> placeholders) {
        if (player == null || !player.isOnline()) {
            return;
        }
        List<String> lines = this.getStringList(key, placeholders);
        for (String line : lines) {
            player.sendMessage(line);
        }
    }
}

