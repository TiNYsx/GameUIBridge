package dev.tinysx.gameuibridge;

import dev.tinysx.gameuibridge.module.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/** Entry point: loads the modules whose plugin is installed, registers %gub_*% and /gub. */
public final class GameUIBridge extends JavaPlugin {

    private ModuleManager modules;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        // A module is only created when its plugin is installed: its class refers to that plugin's API,
        // which would not load on a server without it.
        List<BridgeModule> found = new ArrayList<>();
        add(found, "BattlePass", BattlePassModule::new);
        add(found, "Jobs", JobsModule::new);
        add(found, "ODailyQuests", ODailyQuestsModule::new);
        add(found, "EconomyShopGUI", EconomyShopModule::new);
        add(found, "CosmeticsCore", CosmeticsCoreModule::new);
        add(found, "HMCCosmetics", HMCCosmeticsModule::new);
        add(found, "MythicCosmetics", MythicCosmeticsModule::new);
        add(found, "MCPets", MCPetsModule::new);
        add(found, "DailyRewards", DailyRewardsModule::new);
        add(found, "BankPlus", BankPlusModule::new);
        add(found, "BetterRTP", BetterRTPModule::new);
        add(found, null, PermissionModule::new);
        modules = new ModuleManager(this, found);
        modules.enableAll();
        new BridgeExpansion(this, modules).register();
        var cmd = new BridgeCommand(this, modules);
        getCommand("gameuibridge").setExecutor(cmd);
        getCommand("gameuibridge").setTabCompleter(cmd);
        getLogger().info("Active modules: " + modules.activeIds());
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

    public void reload() {
        reloadConfig();
        modules.disableAll();
        modules.enableAll();
    }
}
