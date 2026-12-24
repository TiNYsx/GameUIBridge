package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.regex.Pattern;

/**
 * /gub link <label> <value...> - sends the player "<LABEL>: <value>" in chat, clickable when the value is a link.
 * For screen buttons that show a server's links (e.g. a value from GameUI's variables.yml): tellraw with open_url
 * fails on anything that is not a full URL, this never fails.
 *   https://... / http://...   clickable as is
 *   example.com/page           clickable as https://example.com/page
 *   anything else              plain text (no click)
 */
public final class LinkModule implements BridgeModule {

    private static final Pattern DOMAIN = Pattern.compile("^[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)+(/\\S*)?$");

    @Override public String id() { return "link"; }
    @Override public String configKey() { return "link"; }
    @Override public String requiredPlugin() { return null; }
    @Override public void enable(GameUIBridge plugin) {}
    @Override public String placeholder(OfflinePlayer player, String params) { return null; }

    @Override
    public boolean action(Player player, String[] args) {
        if (args.length < 2) return false;
        String label = args[0].replace('_', ' ');
        String value = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();
        Component msg = Component.text(label + ": ", NamedTextColor.GRAY);
        String url = url(value);
        Component v = Component.text(value, NamedTextColor.AQUA);
        if (url != null) v = v.decorate(TextDecoration.UNDERLINED).clickEvent(ClickEvent.openUrl(url))
                .hoverEvent(HoverEvent.showText(Component.text("Open link")));
        else v = v.color(NamedTextColor.WHITE);
        player.sendMessage(msg.append(v));
        return true;
    }

    static String url(String v) {
        if (v.isEmpty() || v.contains(" ")) return null;
        String l = v.toLowerCase(java.util.Locale.ROOT);
        if (l.startsWith("https://") || l.startsWith("http://")) return v.length() > 8 ? v : null;
        return DOMAIN.matcher(v).matches() ? "https://" + v : null;
    }
}
