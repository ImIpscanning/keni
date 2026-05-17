/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.md_5.bungee.api.ChatColor
 */
package mp.kenimon.kenievent.utils;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.md_5.bungee.api.ChatColor;

public final class colorutil {
    private static final Pattern HEX_PATTERN = Pattern.compile("&#([A-Fa-f0-9]{6})");

    private colorutil() {
    }

    public static String translate(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        Matcher matcher = HEX_PATTERN.matcher(text);
        StringBuilder sb = new StringBuilder();
        while (matcher.find()) {
            String hex = matcher.group(1);
            ChatColor color = ChatColor.of((String)("#" + hex));
            matcher.appendReplacement(sb, color.toString());
        }
        matcher.appendTail(sb);
        return ChatColor.translateAlternateColorCodes((char)'&', (String)sb.toString());
    }
}

