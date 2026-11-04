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

    /** Cache-Treffer, sonst Suche in der Banliste (Spieler evtl. nicht mehr im usercache). */
    private PlayerProfile findProfile(String playerName) {
        OfflinePlayer player = findPlayer(playerName);
        if (player != null) return player.getPlayerProfile();
        for (org.bukkit.BanEntry<? super PlayerProfile> e : getProfileBanList().getEntries()) {
            if (e.getBanTarget() instanceof PlayerProfile p && playerName.equalsIgnoreCase(p.getName())) return p;
        }
        return null;
    }

    /**
     * Bannt einen Spieler temporär
     * @param playerName Name des Spielers
     * @param duration Dauer in Sekunden, <= 0 = permanent
     * @param reason Grund für den Ban
     * @param source Wer den Ban ausgesprochen hat
     * @return true wenn erfolgreich
     */
    public boolean banPlayer(String playerName, long duration, String reason, String source) {
        PlayerProfile profile = findProfile(playerName);
        
        if (profile == null || profile.getId() == null) { // nie nur per Name bannen
            return false;
        }

        ProfileBanList banList = getProfileBanList();
        Date expires = duration <= 0 ? null : Date.from(Instant.now().plusSeconds(duration)); // <= 0 = permanent
        
        banList.addBan(profile, reason, expires, source);
        
        // Kicke den Spieler falls online
        Player onlinePlayer = Bukkit.getPlayer(profile.getId());
        if (onlinePlayer != null && onlinePlayer.isOnline()) {
            onlinePlayer.kick(screen("DU WURDEST GEBANNT!", reason, null, new Date(), expires));
        }
        
        return true;
    }

    /** Ban-Eintrag oder null. */
    public org.bukkit.BanEntry<PlayerProfile> getBanEntry(String playerName) {
        PlayerProfile profile = findProfile(playerName);
        return profile == null ? null : getProfileBanList().getBanEntry(profile);
    }

    /**
     * Entfernt einen Ban
     * @param playerName Name des Spielers
     * @return true wenn erfolgreich
     */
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

    /**
     * Prüft ob ein Spieler gebannt ist
     * @param playerName Name des Spielers
     * @return true wenn gebannt
     */
    public boolean isBanned(String playerName) {
        PlayerProfile profile = findProfile(playerName);
        
        return profile != null && getProfileBanList().isBanned(profile);
    }

    /** Kick-/Login-Bildschirm. source == null: Ausstellender wird nicht angezeigt. */
    private static Component screen(String title, String reason, String source, Date created, Date expires) {
        StringBuilder sb = new StringBuilder("<gold>EasyBans</gold>\n<red><bold>" + title + "</bold>\n\n");
        sb.append("<dark_gray>»</dark_gray> <gray>Grund: <yellow><reason>\n");
        if (source != null) sb.append("<dark_gray>»</dark_gray> <gray>Gebannt von: <yellow><source>\n");
        sb.append("<dark_gray>»</dark_gray> <gray>Erstellt: <yellow><created>\n");
        if (expires != null) {
            sb.append("<dark_gray>»</dark_gray> <gray>Läuft ab: <yellow><expires>\n");
            sb.append("<dark_gray>»</dark_gray> <gray>Verbleibend: <yellow><remaining>");
        } else {
            sb.append("<dark_gray>»</dark_gray> <gray>Läuft ab: <yellow>Permanent");
        }
        return Msg.c(sb.toString(),
            Placeholder.unparsed("reason", String.valueOf(reason)),
            Placeholder.unparsed("source", String.valueOf(source)),
            Placeholder.unparsed("created", TimeUtil.formatDate(created)),
            Placeholder.unparsed("expires", expires == null ? "" : TimeUtil.formatDate(expires)),
            Placeholder.unparsed("remaining", expires == null ? "" : TimeUtil.formatDuration((expires.getTime() - System.currentTimeMillis()) / 1000)));
    }

    /**
     * Ban-Bildschirm anhand des Profils, null wenn nicht gebannt
     * @param withSource true, um den Ausstellenden (Staff) anzuzeigen; false für Nachrichten an den Spieler
     */
    public Component getBanInfo(PlayerProfile profile, String playerName, boolean withSource) {
        ProfileBanList banList = getProfileBanList();
        
        if (!banList.isBanned(profile)) {
            return null;
        }
        
        org.bukkit.BanEntry<PlayerProfile> e = banList.getBanEntry(profile);
        if (e == null) {
            return null;
        }
        return screen("DU BIST GEBANNT!", e.getReason(), withSource ? e.getSource() : null, e.getCreated(), e.getExpiration());
    }

    /**
     * Prüft und entfernt abgelaufene Bans
     */
    public void checkExpiredBans() {
        ProfileBanList banList = getProfileBanList();
        Date now = new Date();
        
        // Verwende eine Liste um ConcurrentModificationException zu vermeiden
        java.util.List<PlayerProfile> toUnban = new java.util.ArrayList<>();
        
        for (org.bukkit.BanEntry<? super PlayerProfile> entry : banList.getEntries()) {
            if (entry.getExpiration() != null && entry.getExpiration().before(now)) {
                toUnban.add((PlayerProfile) entry.getBanTarget());
            }
        }
        
        // Entbanne alle abgelaufenen Spieler
        for (PlayerProfile profile : toUnban) {
            banList.pardon(profile);
        }
    }
}
