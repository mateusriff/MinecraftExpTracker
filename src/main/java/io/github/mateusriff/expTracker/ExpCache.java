package io.github.mateusriff.expTracker;

import org.bukkit.Chunk;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpCache {
    private final Map<String, Map<Chunk, Integer>> cache = new HashMap<>();

    public void addExp(Player player, int xpAmount) {
        Chunk chunk = player.getChunk();
        cache.computeIfAbsent(player.getName(), k -> new HashMap<>())
                .merge(chunk, xpAmount, Integer::sum);
    }

    public List<ExpRecord> collectRecords() {
        List<ExpRecord> records = new ArrayList<>();
        for (var playerEntry : cache.entrySet()) {
            String playerName = playerEntry.getKey();
            for (var chunkEntry : playerEntry.getValue().entrySet()) {
                records.add(new ExpRecord(playerName, chunkEntry.getKey(), chunkEntry.getValue()));
            }
        }
        return records;
    }

    public void clear() {
        cache.clear();
    }
}
