package dev.tinysx.gameuibridge;

import dev.tinysx.gameuibridge.module.*;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

/** Entry point: loads the modules whose plugin is installed, registers %gub_*% and /gub. */
public final class GameUIBridge extends JavaPlugin {

    private ModuleManager modules;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        modules = new ModuleManager(this, List.of(
                new BattlePassModule(), new JobsModule(), new ODailyQuestsModule(), new EconomyShopModule(),
                new CosmeticsCoreModule(), new HMCCosmeticsModule(), new MythicCosmeticsModule(), new MCPetsModule(),
                new DailyRewardsModule(), new BankPlusModule(), new BetterRTPModule(), new ProfileModule(),
                new PermissionModule()));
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

    public void reload() {
        reloadConfig();
        modules.disableAll();
        modules.enableAll();
    }
}
