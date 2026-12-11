package de.ivcx.easybans;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import java.util.List;

public class BanCommand implements CommandExecutor, TabCompleter {

    private final BanManager banManager;

    public BanCommand(BanManager banManager) {
        this.banManager = banManager;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player p)) {
            Msg.send(sender, "<red>This command is for players only.");
            return true;
        }
        if (!p.hasPermission("easysystems.bans.use")) {
            Msg.err(p, "<red>You don't have permission to do that.");
            return true;
        }
        if (args.length == 0) {
            BanGui.list(banManager).open(p);
            return true;
        }
        if (args.length != 1) {
            Msg.err(p, "<red>Usage: <yellow>/ban [player]");
            return true;
        }
        if (Bukkit.getOfflinePlayerIfCached(args[0]) == null && !banManager.isBanned(args[0])) {
            Msg.err(p, "<red>Player <yellow><name></yellow> was not found. They must have joined at least once.", Placeholder.unparsed("name", args[0]));
            return true;
        }
        new BanGui(banManager, args[0]).open(p);
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) return List.of();
        String prefix = args[0].toLowerCase();
        return Bukkit.getOnlinePlayers().stream().map(Player::getName)
                .filter(n -> n.toLowerCase().startsWith(prefix)).toList();
    }
}
