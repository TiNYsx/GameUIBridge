package dev.tinysx.gameuibridge;

import dev.tinysx.gameuibridge.module.*;
import org.bstats.bukkit.Metrics;
import org.bstats.charts.AdvancedPie;
import org.bstats.charts.SimplePie;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Entry point: loads the modules whose plugin is installed, registers %gub_*% and /gub. */
public final class GameUIBridge extends JavaPlugin {

    private ModuleManager modules;

    @Override
    public void onLoad() {
        saveDefaultConfig();
        // pet models as GameUI item models: written before GameUI reads contents/ and builds its pack
        if (getConfig().getBoolean("modules.pet-model.enabled", true)) {
            try { PetModelModule.writeIconModelsEarly(this); } catch (Throwable t) { getLogger().warning("Pet icon models: " + t); }
        }
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        updateConfig();
        applyPackSettings();
        // A module is only created when its plugin is installed: its class refers to that plugin's API,
        // which would not load on a server without it.
        List<BridgeModule> found = new ArrayList<>();
        add(found, "BattlePass", BattlePassModule::new);
        add(found, "Jobs", JobsModule::new);
        add(found, "ODailyQuests", ODailyQuestsModule::new);
        add(found, "EconomyShopGUI", EconomyShopModule::new);
        add(found, "CosmeticsCore", CosmeticsCoreModule::new);
        add(found, "HMCCosmetics", HMCCosmeticsModule::new);
        add(found, "MCPets", MCPetsModule::new);
        add(found, "DailyRewards", DailyRewardsModule::new);
        add(found, "GameUI", PreviewModule::new);
        add(found, "BetterModel", PetModelModule::new);
        add(found, "GameUI", ItemLightModule::new);
        add(found, null, PermissionModule::new);
        add(found, null, PlayerInfoModule::new);
        add(found, null, LinkModule::new);
        modules = new ModuleManager(this, found);
        modules.enableAll();
        new BridgeExpansion(this, modules).register();
        var cmd = new BridgeCommand(this, modules);
        getCommand("gameuibridge").setExecutor(cmd);
        getCommand("gameuibridge").setTabCompleter(cmd);
        getLogger().info("Active modules: " + modules.activeIds());
        startMetrics();
    }

    /** bStats (https://bstats.org/plugin/bukkit/GameUIBridge/36116); server owners can turn it off in plugins/bStats/config.yml. */
    private void startMetrics() {
        try {
            Metrics metrics = new Metrics(this, 36116);
            metrics.addCustomChart(new AdvancedPie("active_modules", () -> {
                java.util.Map<String, Integer> m = new java.util.HashMap<>();
                for (String id : modules.activeIds()) m.put(id, 1);
                return m;
            }));
            metrics.addCustomChart(new SimplePie("gameui_version", () -> {
                var gui = getServer().getPluginManager().getPlugin("GameUI");
                return gui == null ? "none" : gui.getPluginMeta().getVersion();
            }));
        } catch (Throwable t) {
            getLogger().fine("bStats not started: " + t);
        }
    }

    @Override
    public void onDisable() {
        if (modules != null) modules.disableAll();
    }

    private void add(List<BridgeModule> out, String plugin, Supplier<BridgeModule> make) {
        if (plugin != null && !getServer().getPluginManager().isPluginEnabled(plugin)) return;
        try {
            out.add(make.get());
        } catch (Throwable t) {   // e.g. a plugin version with a different API
            getLogger().warning("Could not load the " + plugin + " module: " + t);
        }
    }

    /** config.yml layout version. 2: the profile picture's tested view (3/4, facing the viewer) */
    private static final int CONFIG_VERSION = 2;

    /** Bukkit never overwrites an existing config.yml, so an update brings no new defaults by itself. Configs from
     *  an older version (no config-version) get the profile picture's current defaults; config.yml is copied to
     *  config.v1.yml first. Everything else the owner set stays as it is. */
    private void updateConfig() {
        int v = getConfig().getInt("config-version", 1);
        if (v >= CONFIG_VERSION) return;
        var def = getConfig().getDefaults();
        try {
            java.io.File f = new java.io.File(getDataFolder(), "config.yml");
            java.nio.file.Files.copy(f.toPath(), new java.io.File(getDataFolder(), "config.v" + v + ".yml").toPath(),
                    java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            getLogger().warning("Could not back up config.yml: " + e);
        }
        String sec = "modules.preview.profile";
        if (def != null && def.isConfigurationSection(sec)) {
            for (String k : def.getConfigurationSection(sec).getKeys(false)) getConfig().set(sec + "." + k, def.get(sec + "." + k));
        }
        getConfig().set("config-version", CONFIG_VERSION);
        saveConfig();
        getLogger().info("config.yml updated to version " + CONFIG_VERSION + ": profile picture set to the default view (old file: config.v" + v + ".yml).");
    }

    /** preview-settings.yml, shipped by a screen pack next to config.yml: its values replace config.yml's (in memory only). */
    public static final String PACK_SETTINGS = "preview-settings.yml";

    private void applyPackSettings() {
        java.io.File f = new java.io.File(getDataFolder(), PACK_SETTINGS);
        if (!f.isFile()) return;
        var pack = org.bukkit.configuration.file.YamlConfiguration.loadConfiguration(f);
        int n = 0;
        for (String key : pack.getKeys(true)) {
            if (pack.isConfigurationSection(key)) continue;
            getConfig().set(key, pack.get(key));
            n++;
        }
        getLogger().info("Using " + PACK_SETTINGS + " (" + n + " values).");
    }

    public void reload() {
        reloadConfig();
        applyPackSettings();
        modules.disableAll();
        modules.enableAll();
    }
}
