package de.ivcx.easybans;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import com.destroystokyo.paper.profile.PlayerProfile;
import io.papermc.paper.ban.BanListType;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.ban.ProfileBanList;

import java.time.Instant;
import java.util.Date;

public class BanManager {
    
    private ProfileBanList getProfileBanList() {
        return Bukkit.getBanList(BanListType.PROFILE);
    }

    private OfflinePlayer findPlayer(String playerName) {
        return Bukkit.getOfflinePlayerIfCached(playerName);
    }

    /** Cache hit, otherwise searches the ban list (player may no longer be in the usercache). */
    private PlayerProfile findProfile(String playerName) {
        OfflinePlayer player = findPlayer(playerName);
        if (player != null) return player.getPlayerProfile();
        for (org.bukkit.BanEntry<? super PlayerProfile> e : getProfileBanList().getEntries()) {
            if (e.getBanTarget() instanceof PlayerProfile p && playerName.equalsIgnoreCase(p.getName())) return p;
        }
        return null;
    }

    public boolean banPlayer(String playerName, long duration, String reason, String source) {
        PlayerProfile profile = findProfile(playerName);
        
        if (profile == null || profile.getId() == null) { // never ban by name only
            return false;
        }

        ProfileBanList banList = getProfileBanList();
        Date expires = duration <= 0 ? null : Date.from(Instant.now().plusSeconds(duration));
        
        banList.addBan(profile, reason, expires, source);
        
        Player onlinePlayer = Bukkit.getPlayer(profile.getId());
        if (onlinePlayer != null && onlinePlayer.isOnline()) {
            onlinePlayer.kick(screen("YOU HAVE BEEN BANNED!", reason, null, new Date(), expires));
        }
        
        return true;
    }

    public org.bukkit.BanEntry<PlayerProfile> getBanEntry(String playerName) {
        PlayerProfile profile = findProfile(playerName);
        return profile == null ? null : getProfileBanList().getBanEntry(profile);
    }

    public boolean unbanPlayer(String playerName) {
        PlayerProfile profile = findProfile(playerName);
        
        if (profile == null) {
            return false;
        }
        
        ProfileBanList banList = getProfileBanList();
        
        if (!banList.isBanned(profile)) {
            return false;
        }
        
        banList.pardon(profile);
        return true;
    }

    public boolean isBanned(String playerName) {
        PlayerProfile profile = findProfile(playerName);
        
        return profile != null && getProfileBanList().isBanned(profile);
    }

    /** Kick/login screen. source == null: issuer is not shown. */
    private static Component screen(String title, String reason, String source, Date created, Date expires) {
        StringBuilder sb = new StringBuilder("<gold>EasyBans</gold>\n<red><bold>" + title + "</bold>\n\n");
        sb.append("<dark_gray>»</dark_gray> <gray>Reason: <yellow><reason>\n");
        if (source != null) sb.append("<dark_gray>»</dark_gray> <gray>Banned by: <yellow><source>\n");
        sb.append("<dark_gray>»</dark_gray> <gray>Created: <yellow><created>\n");
        if (expires != null) {
            sb.append("<dark_gray>»</dark_gray> <gray>Expires: <yellow><expires>\n");
            sb.append("<dark_gray>»</dark_gray> <gray>Remaining: <yellow><remaining>");
        } else {
            sb.append("<dark_gray>»</dark_gray> <gray>Expires: <yellow>Permanent");
        }
        return Msg.c(sb.toString(),
            Placeholder.unparsed("reason", String.valueOf(reason)),
            Placeholder.unparsed("source", String.valueOf(source)),
            Placeholder.unparsed("created", TimeUtil.formatDate(created)),
            Placeholder.unparsed("expires", expires == null ? "" : TimeUtil.formatDate(expires)),
            Placeholder.unparsed("remaining", expires == null ? "" : TimeUtil.formatDuration((expires.getTime() - System.currentTimeMillis()) / 1000)));
    }

    /** withSource: show the issuer (staff only, not the banned player). */
    public Component getBanInfo(PlayerProfile profile, String playerName, boolean withSource) {
        ProfileBanList banList = getProfileBanList();
        
        if (!banList.isBanned(profile)) {
            return null;
        }
        
        org.bukkit.BanEntry<PlayerProfile> e = banList.getBanEntry(profile);
        if (e == null) {
            return null;
        }
        return screen("YOU ARE BANNED!", e.getReason(), withSource ? e.getSource() : null, e.getCreated(), e.getExpiration());
    }

    public void checkExpiredBans() {
        ProfileBanList banList = getProfileBanList();
        Date now = new Date();
        
        // copy to avoid ConcurrentModificationException
        java.util.List<PlayerProfile> toUnban = new java.util.ArrayList<>();
        
        for (org.bukkit.BanEntry<? super PlayerProfile> entry : banList.getEntries()) {
            if (entry.getExpiration() != null && entry.getExpiration().before(now)) {
                toUnban.add((PlayerProfile) entry.getBanTarget());
            }
        }
        
        for (PlayerProfile profile : toUnban) {
            banList.pardon(profile);
        }
    }
}
