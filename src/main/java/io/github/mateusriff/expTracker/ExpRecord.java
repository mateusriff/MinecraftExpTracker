package io.github.mateusriff.expTracker;

import org.bukkit.Chunk;

public record ExpRecord(String playerName, Chunk chunk, int exp) {}
