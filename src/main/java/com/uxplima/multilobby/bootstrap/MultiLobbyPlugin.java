package com.uxplima.multilobby.bootstrap;

import org.bukkit.plugin.java.JavaPlugin;

import org.bstats.bukkit.Metrics;

public class MultiLobbyPlugin extends JavaPlugin {

    private static final int METRICS_ID = 34252;

    @Override
    public void onEnable() {
        new PluginModule(this).wire();
        startMetrics();
    }

    private void startMetrics() {
        if (METRICS_ID <= 0) {
            return;
        }
        new Metrics(this, METRICS_ID);
    }
}
