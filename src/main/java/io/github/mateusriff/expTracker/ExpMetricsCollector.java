package io.github.mateusriff.expTracker;

import com.influxdb.client.InfluxDBClient;
import com.influxdb.client.InfluxDBClientFactory;
import com.influxdb.client.WriteApiBlocking;
import com.influxdb.client.domain.WritePrecision;
import com.influxdb.client.write.Point;
import org.bukkit.Chunk;
import org.bukkit.entity.Player;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ExpMetricsCollector {
    private final InfluxDBClient client;
    private final WriteApiBlocking writeApi;
    private final String bucket;
    private final String org;

    public ExpMetricsCollector(String url, String token, String org, String bucket) {
        this.client = InfluxDBClientFactory.create(url, token.toCharArray(), org, bucket);
        this.writeApi = client.getWriteApiBlocking();
        this.bucket = bucket;
        this.org = org;
    }

    // Single write (still available if needed)
    public void writePlayerExpGain(Player player, int exp) {
        writeBatch(List.of(new ExpRecord(player.getName(), player.getChunk(), exp)));
    }

    // Batch write
    public void writeBatch(List<ExpRecord> records) {
        List<Point> points = new ArrayList<>();
        for (ExpRecord record : records) {
            Chunk chunk = record.chunk();
            Map<String, String> tags = new HashMap<>();
            tags.put("player", record.playerName());
            tags.put("world", chunk.getWorld().getName());
            tags.put("chunkX", String.valueOf(chunk.getX()));
            tags.put("chunkZ", String.valueOf(chunk.getZ()));

            Point point = Point
                    .measurement("exp")
                    .addTags(tags)
                    .addField("exp", record.exp())
                    .time(Instant.now(), WritePrecision.NS);

            points.add(point);
        }

        if (!points.isEmpty()) {
            writeApi.writePoints(bucket, org, points);
        }
    }

    public void close() {
        client.close();
    }
}
