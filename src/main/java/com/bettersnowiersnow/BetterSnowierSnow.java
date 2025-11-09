package com.bettersnowiersnow;

import com.bettersnowiersnow.command.ReloadCommand;
import com.bettersnowiersnow.config.Settings;
import com.bettersnowiersnow.event.*;
import com.bettersnowiersnow.utils.Utilities;
import com.tcoded.folialib.FoliaLib;
import org.bstats.bukkit.Metrics;
import org.bukkit.Bukkit;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.Objects;

/**
 * Make snow act more realistically!
 * Inspired by the Snowier Snow plugin by hobblyhobo
 */
public final class BetterSnowierSnow extends JavaPlugin {

    /**
     * Plugin Instance
     */
    private static BetterSnowierSnow instance;

    /**
     * FoliaLib Instance for cross-platform scheduler compatibility
     */
    private static FoliaLib foliaLib;

    /**
     * Enable the plugin
     */
    @Override
    public void onEnable() {
        instance = this;
        foliaLib = new FoliaLib(this);
        saveDefaultConfig();
        reloadConfig();
        getConfig().options().copyDefaults(true);
        saveConfig();
        this.registerEvents();
        this.registerTasks();
        if(Settings.metrics) {
            new Metrics(this, 9912);
        }
        ReloadCommand reloadCommand = new ReloadCommand();
        Objects.requireNonNull(this.getCommand("bettersnow")).setExecutor(reloadCommand);
        Objects.requireNonNull(this.getCommand("bettersnow")).setTabCompleter(reloadCommand);
    }

    /**
     * Load the configuration
     */
    @Override
    public void reloadConfig() {
        super.reloadConfig();
        Settings.load();
    }

    /**
     * Disable the plugin
     */
    @Override
    public void onDisable() {
        // Cancel all FoliaLib scheduled tasks
        if(foliaLib != null) {
            foliaLib.getScheduler().cancelAllTasks();
        }
        // Clear the task map
        if(Settings.snowPoseTasks != null) {
            Settings.snowPoseTasks.clear();
        }
    }

    /**
     * Register Plugin Events
     */
    private void registerEvents() {
        PluginManager pluginManager = getServer().getPluginManager();
        if(Settings.snowGravity) {
            pluginManager.registerEvents(new SnowFallingEvent(), this);
        }
        if(Settings.noSnowyGrassDecay) {
            pluginManager.registerEvents(new SnowyGrassDecayEvent(), this);
        }
        if(Settings.noSnowyGrassSpread) {
            pluginManager.registerEvents(new SnowyGrassSpreadEvent(), this);
        }
        if(Settings.slownessOnSnow) {
            pluginManager.registerEvents(new SnowSlownessEvent(), this);
        }
        pluginManager.registerEvents(new SnowMeltEvent(), this);
        if(Settings.excludedChunks != null && !Settings.excludedChunks.isEmpty()) {
            pluginManager.registerEvents(new SnowPoseEvent(), this);
        }
    }

    /**
     * Register Plugin Tasks
     */
    private void registerTasks() {
        getServer().getWorlds().stream()
                .filter(world -> Utilities.getLoadedChunks().stream().anyMatch(chunk -> chunk.getWorld().getName().equalsIgnoreCase(world.getName())))
                .forEach(world -> Utilities.runSnowPoseTaskForWorld(world.getName()));
    }

    /**
     * Get the Plugin Instance
     *
     * @return Plugin Instance
     */
    public static BetterSnowierSnow getInstance() {
        return instance;
    }

    /**
     * Get the FoliaLib Instance
     *
     * @return FoliaLib Instance
     */
    public static FoliaLib getFoliaLib() {
        return foliaLib;
    }
}
