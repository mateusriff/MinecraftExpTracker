package io.github.mateusriff.expTracker;

import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;

import static org.bukkit.Bukkit.getScheduler;


public final class ExpTracker extends JavaPlugin {
    private ExpCache cache;
    private ExpMetricsCollector collector;

    @Override
    public void onEnable() {
        cache = new ExpCache();
        collector = new ExpMetricsCollector(
                "YOUR_URL_HERE",
                "YOUR_TOKEN_HERE",
                "YOUR_ORG_HERE",
                "YOUR_BUCKET_HERE"
        );

        getServer().getPluginManager().registerEvents(new ExpListener(cache), this);
        getScheduler().runTaskTimerAsynchronously(
                this,
                this::flushCacheToDatabase,
                1200L,
                1200L
        );
    }

    private void flushCacheToDatabase() {
        List<ExpRecord> records = cache.collectRecords();
        if (!records.isEmpty()) {
            collector.writeBatch(records);
            cache.clear();

            getLogger().info("Flushed " + records.size() + " XP records to the database.");
        }
    }

    @Override
    public void onDisable() {
        flushCacheToDatabase();
        collector.close();
    }
}
