package io.github.mateusriff.expTracker;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerExpChangeEvent;


public class ExpListener implements Listener {

    private final ExpCache cache;

    public ExpListener(ExpCache cache) {
        this.cache = cache;
    }

    @EventHandler
    public void onPlayerExpChangeEvent(PlayerExpChangeEvent event) {
        Player player = event.getPlayer();
        int amount = event.getAmount();

        if (amount <= 0) return;

        cache.addExp(player, amount);
    }

}
