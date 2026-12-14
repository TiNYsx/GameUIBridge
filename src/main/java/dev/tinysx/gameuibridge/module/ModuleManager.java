package dev.tinysx.gameuibridge.module;

import dev.tinysx.gameuibridge.GameUIBridge;
import org.bukkit.Bukkit;

import java.util.*;

public final class ModuleManager {

    private final GameUIBridge plugin;
    private final List<BridgeModule> all;
    private final Map<String, BridgeModule> active = new LinkedHashMap<>();

    public ModuleManager(GameUIBridge plugin, List<BridgeModule> all) {
        this.plugin = plugin;
        this.all = all;
    }

    public void enableAll() {
        for (BridgeModule m : all) {
            boolean on = plugin.getConfig().getBoolean("modules." + m.configKey() + ".enabled", true);
            String need = m.requiredPlugin();
            if (!on || (need != null && !Bukkit.getPluginManager().isPluginEnabled(need))) continue;
            try {
                m.enable(plugin);
                active.put(m.id(), m);
            } catch (Throwable t) {   // a plugin update that changed its API must not break the other modules
                plugin.getLogger().warning("Module " + m.id() + " could not start: " + t);
            }
        }
    }

    public void disableAll() {
        active.values().forEach(BridgeModule::disable);
        active.clear();
    }

    public BridgeModule get(String id) { return active.get(id); }

    public Collection<String> activeIds() { return active.keySet(); }

    public List<BridgeModule> all() { return all; }
}
