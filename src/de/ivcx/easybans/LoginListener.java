package de.ivcx.easybans;

import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;

public class LoginListener implements Listener {

    private final BanManager banManager;

    public LoginListener(BanManager banManager) {
        this.banManager = banManager;
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPlayerLogin(AsyncPlayerPreLoginEvent event) {
        var banInfo = banManager.getBanInfo(event.getPlayerProfile(), event.getName(), false);

        if (banInfo != null) {
            event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_BANNED,
                banInfo);
        }
    }
}
