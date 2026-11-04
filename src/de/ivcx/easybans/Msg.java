package de.ivcx.easybans;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Sound;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/** MiniMessage-Helfer: Präfix, Senden mit Sound. */
final class Msg {

    static final MiniMessage MM = MiniMessage.miniMessage();
    static final String DEFAULT_PREFIX = "<gold>EasyBans</gold> <dark_gray>┃</dark_gray> ";
    private static Component prefix = MM.deserialize(DEFAULT_PREFIX);

    /** Präfix aus der Config laden (einmal geparst, gecacht). */
    static void load(String raw) {
        prefix = MM.deserialize(raw != null ? raw : DEFAULT_PREFIX);
    }

    private Msg() {}

    static Component c(String mm, TagResolver... r) {
        return MM.deserialize(mm, r);
    }

    /** Nachricht mit Präfix, ohne Sound. */
    static void send(CommandSender s, String mm, TagResolver... r) {
        s.sendMessage(prefix.append(c(mm, r)));
    }

    static void ok(CommandSender s, String mm, TagResolver... r) {
        send(s, mm, r);
        sound(s, Sound.ENTITY_EXPERIENCE_ORB_PICKUP);
    }

    static void err(CommandSender s, String mm, TagResolver... r) {
        send(s, mm, r);
        sound(s, Sound.ENTITY_VILLAGER_NO);
    }

    static void sound(CommandSender s, Sound sound) {
        if (s instanceof Player p) p.playSound(p.getLocation(), sound, 1f, 1f);
    }
}
