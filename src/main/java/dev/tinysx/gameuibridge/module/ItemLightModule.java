package dev.tinysx.gameuibridge.module;

import dev.hexacore.gameui.api.GameUIApiProvider;
import dev.hexacore.gameui.api.ShaderExtension;
import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import java.util.Locale;

/**
 * Items and pinned models on GameUI screens are drawn with Minecraft's world lighting, so a flat item shows at about
 * 74% of its colours (measured in game) and block sides even darker. This adds a small shader step to GameUI's pack:
 * for GameUI's own screen items only (GameUI places them far below the world), the light is raised by
 * {@code modules.item-light.factor} but never above the item's own colour, so a flat item looks as it does in the
 * inventory and blocks keep their lighter top. Applies from the next GameUI pack build (restart).
 */
public final class ItemLightModule implements BridgeModule {

    private static boolean registered;

    @Override public String id() { return "itemlight"; }
    @Override public String configKey() { return "item-light"; }
    @Override public String requiredPlugin() { return "GameUI"; }

    @Override
    public void enable(GameUIBridge plugin) {
        if (registered) return;                       // the pack is built once; /gub reload changes nothing here
        double factor = plugin.getConfig().getDouble("modules.item-light.factor", 1.36);
        try {
            var api = GameUIApiProvider.find().orElse(null);
            if (api == null || api.getShaderApi() == null) return;
            String f = String.format(Locale.ROOT, "%.4f", Math.max(1.0, Math.min(3.0, factor)));
            api.getShaderApi().register(plugin, ShaderExtension.builder()
                    .id("gameuibridge:item_light")
                    // GameUI puts its screen items and pinned models below y -20000 (camera relative); world items never are
                    .itemVertexSource("""
                        bool ${ns}itemVertex() {
                            if (Position.y > -20000.0) {
                                return false;
                            }
                            vertexColor = vec4(min(vertexColor.rgb * %s, Color.rgb), vertexColor.a);
                            return false;
                        }
                        """.formatted(f))
                    .build());
            registered = true;
            plugin.getLogger().info("Item light: GameUI screen items drawn " + f + "x brighter (up to their own colours).");
        } catch (Throwable t) {
            plugin.getLogger().warning("Could not add the item light shader: " + t);
        }
    }

    @Override public String placeholder(OfflinePlayer player, String params) { return null; }
    @Override public boolean action(Player player, String[] args) { return false; }
}
