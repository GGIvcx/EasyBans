package de.ivcx.easybans;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.bukkit.Sound;
import org.bukkit.BanEntry;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import com.destroystokyo.paper.profile.PlayerProfile;

import io.papermc.paper.ban.BanListType;
import org.bukkit.ban.ProfileBanList;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import io.papermc.paper.event.player.AsyncChatEvent;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

/** Holder (state per menu) and listener at once (one unused instance is registered). */
public class BanGui implements InventoryHolder, Listener {

    private enum Screen { MAIN, DURATION, REASON, LIST }

    private static final String[] DUR_NAMES = {"1 hour", "6 hours", "12 hours", "1 day", "3 days", "7 days", "14 days", "30 days"};
    private static final long[] DUR_SECS = {3600, 21600, 43200, 86400, 259200, 604800, 1209600, 2592000};
    private static final int[] DUR_SLOTS = {10, 12, 14, 16, 19, 21, 23, 25};
    private static final String[] REASONS = {"Hacking", "Insult", "Spam", "Advertising", "Griefing", "Bug abuse", "Other"};

    private static final long MAX_SECONDS = 10L * 365 * 86400;
    /** Waiting for chat input (event is async). */
    private static final Map<UUID, BanGui> PENDING = new ConcurrentHashMap<>();
    private static final Map<UUID, PlayerProfile> PROFILES = new ConcurrentHashMap<>();
    private final BanManager banManager;
    private final String target;
    private Screen screen = Screen.MAIN;
    private boolean permanent;
    private long seconds;
    private Inventory inv;
    private int page;
    private boolean fromList; // MAIN was opened from the ban list (page = list page)
    private BanEntry<PlayerProfile>[] slotEntries;

    public BanGui(BanManager banManager, String target) {
        this.banManager = banManager;
        this.target = target;
    }

    public static BanGui list(BanManager banManager) {
        BanGui g = new BanGui(banManager, null);
        g.screen = Screen.LIST;
        return g;
    }

    @Override
    public Inventory getInventory() {
        return inv;
    }

    @SuppressWarnings("unchecked")
    private void openList(Player viewer) {
        boolean info = viewer.hasPermission("easysystems.bans.info");
        Date now = new Date();
        List<BanEntry<PlayerProfile>> all = new ArrayList<>();
        for (BanEntry<? super PlayerProfile> raw : ((ProfileBanList) Bukkit.getBanList(BanListType.PROFILE)).getEntries()) {
            BanEntry<PlayerProfile> e = (BanEntry<PlayerProfile>) raw;
            if (e.getBanTarget() instanceof PlayerProfile pp && pp.getName() != null
                    && (e.getExpiration() == null || e.getExpiration().after(now))) all.add(e);
        }
        all.sort((a, b) -> b.getCreated().compareTo(a.getCreated()));
        int pages = Math.max(1, (all.size() + 44) / 45);
        page = Math.max(0, Math.min(page, pages - 1));
        inv = Bukkit.createInventory(this, 54, Msg.c("<dark_gray>Banned players <gray>(<p>/<n>)", Placeholder.unparsed("p", "" + (page + 1)), Placeholder.unparsed("n", "" + pages)));
        slotEntries = new BanEntry[45];
        int from = page * 45, n = Math.min(45, all.size() - from);
        for (int i = 0; i < n; i++) {
            int row = i / 9, k = n - row * 9;
            int slot = i;
            if (k < 9) { // last, partly filled row: center around column 4
                int c = i % 9;
                int col = k % 2 == 1 ? 4 - k / 2 + c : (c < k / 2 ? 4 - k / 2 + c : 5 + c - k / 2);
                slot = row * 9 + col;
            }
            BanEntry<PlayerProfile> e = all.get(from + i);
            slotEntries[slot] = e;
            List<String> lore = new ArrayList<>();
            if (info) {
                lore.add("<gray>Reason: <yellow><r>");
                lore.add("<gray>By: <yellow><s>");
                lore.add("<gray>Until: <yellow><u>");
                lore.add("<gray>Banned on: <yellow><c>");
                lore.add("");
                lore.add("<dark_gray>» <yellow>Click to manage");
            }
            ItemStack head = item(Material.PLAYER_HEAD, "<gold><n>", lore,
                Placeholder.unparsed("n", e.getBanTarget().getName()),
                Placeholder.unparsed("r", String.valueOf(e.getReason())),
                Placeholder.unparsed("s", String.valueOf(e.getSource())),
                Placeholder.unparsed("u", e.getExpiration() == null ? "Permanent" : TimeUtil.formatDate(e.getExpiration())),
                Placeholder.unparsed("c", TimeUtil.formatDate(e.getCreated())));
            setHead(viewer, slot, head, e.getBanTarget());
        }
        if (all.isEmpty()) inv.setItem(22, item(Material.BARRIER, "<red>No banned players", List.of()));
        if (page > 0) inv.setItem(45, item(Material.ARROW, "<yellow>Previous page", List.of()));
        inv.setItem(49, item(Material.BARRIER, "<red>Close", List.of()));
        if (page < pages - 1) inv.setItem(53, item(Material.ARROW, "<yellow>Next page", List.of()));
    }

    public void open(Player viewer) {
        PENDING.remove(viewer.getUniqueId()); // new/other menu: drop pending chat input
        Component title = Msg.c(switch (screen) {
            case LIST -> "";
            case MAIN -> "<dark_gray>Ban: <gold><t>";
            case DURATION -> "<dark_gray>Select duration";
            case REASON -> "<dark_gray>Select reason";
        }, Placeholder.unparsed("t", String.valueOf(target)));
        if (screen != Screen.LIST) inv = Bukkit.createInventory(this, screen == Screen.MAIN ? 27 : 36, title);
        switch (screen) {
            case LIST -> openList(viewer);
            case MAIN -> {
                boolean info = viewer.hasPermission("easysystems.bans.info");
                BanEntry<PlayerProfile> ban = info ? banManager.getBanEntry(target) : null;
                List<String> lore = new ArrayList<>();
                if (info) {
                    lore.add("<gray>Banned: <yellow>" + (ban != null ? "Yes" : "No"));
                    if (ban != null) {
                        lore.add("<gray>Reason: <yellow><r>");
                        lore.add("<gray>By: <yellow><s>");
                        lore.add("<gray>Until: <yellow><u>");
                    }
                }
                ItemStack head = item(Material.PLAYER_HEAD, "<gold><n>", lore,
                    Placeholder.unparsed("n", target),
                    Placeholder.unparsed("r", ban == null ? "" : String.valueOf(ban.getReason())),
                    Placeholder.unparsed("s", ban == null ? "" : String.valueOf(ban.getSource())),
                    Placeholder.unparsed("u", ban == null ? "" : ban.getExpiration() == null ? "Permanent" : TimeUtil.formatDate(ban.getExpiration())));
                OfflinePlayer op = Bukkit.getOfflinePlayerIfCached(target);
                setHead(viewer, 4, head, op != null ? Bukkit.createProfile(op.getUniqueId(), op.getName()) : Bukkit.createProfile(target));
                List<ItemStack> btns = new ArrayList<>();
                if (viewer.hasPermission("easysystems.bans.use")) {
                    btns.add(item(Material.TNT, "<red>Ban permanently", List.of("", "<dark_gray>» <yellow>Click to ban")));
                    btns.add(item(Material.CLOCK, "<red>Ban temporarily", List.of("", "<dark_gray>» <yellow>Click to ban")));
                }
                if (viewer.hasPermission("easysystems.bans.unban") && banManager.isBanned(target)) {
                    btns.add(item(Material.LIME_DYE, "<green>Unban", List.of("", "<dark_gray>» <yellow>Click to unban")));
                }
                int[] pos = switch (btns.size()) { case 1 -> new int[]{13}; case 2 -> new int[]{11, 15}; default -> new int[]{11, 13, 15}; };
                for (int i = 0; i < btns.size(); i++) inv.setItem(pos[i], btns.get(i));
                if (fromList) inv.setItem(22, item(Material.ARROW, "<yellow>Back", List.of()));
                else inv.setItem(22, item(Material.BARRIER, "<red>Close", List.of()));
            }
            case DURATION -> {
                for (int i = 0; i < DUR_NAMES.length; i++) inv.setItem(DUR_SLOTS[i], item(Material.CLOCK, "<yellow>" + DUR_NAMES[i], List.of()));
                inv.setItem(31, item(Material.ARROW, "<yellow>Back", List.of()));
                inv.setItem(22, item(Material.NAME_TAG, "<aqua>Custom time", List.of()));
            }
            case REASON -> {
                for (int i = 0; i < REASONS.length; i++) inv.setItem(10 + i, item(Material.PAPER, "<yellow>" + REASONS[i], List.of()));
                inv.setItem(31, item(Material.ARROW, "<yellow>Back", List.of()));
                inv.setItem(22, item(Material.WRITABLE_BOOK, "<aqua>Custom reason", List.of()));
            }
        }
        ItemStack pane = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        pane.editMeta(m -> m.displayName(Component.empty()));
        for (int i = 0; i < inv.getSize(); i++) if (inv.getItem(i) == null) inv.setItem(i, pane);
        viewer.openInventory(inv);
    }

    private static ItemStack item(Material mat, String name, List<String> lore, TagResolver... r) {
        ItemStack it = new ItemStack(mat);
        it.editMeta(m -> {
            m.displayName(Msg.c("<!italic>" + name, r));
            if (!lore.isEmpty()) m.lore(lore.stream().map(l -> Msg.c("<!italic>" + l, r)).toList());
        });
        return it;
    }

    @EventHandler
    public void onDrag(InventoryDragEvent e) {
        if (e.getInventory().getHolder() instanceof BanGui) e.setCancelled(true);
    }

    @EventHandler
    public void onClick(InventoryClickEvent e) {
        if (!(e.getInventory().getHolder() instanceof BanGui g)) return;
        e.setCancelled(true);
        if (e.getClickedInventory() != e.getInventory() || !(e.getWhoClicked() instanceof Player p)) return;
        if (e.getCurrentItem() == null) return;
        if (e.getCurrentItem().getType() == Material.GRAY_STAINED_GLASS_PANE) return;
        Material t = e.getCurrentItem().getType(); // inactive items: head in main menu, empty state
        if ((g.screen == Screen.MAIN && t == Material.PLAYER_HEAD) || (g.screen == Screen.LIST && t == Material.BARRIER && e.getSlot() != 49)) return;
        Msg.sound(p, Sound.UI_BUTTON_CLICK);
        int slot = e.getSlot();
        boolean use = p.hasPermission("easysystems.bans.use");

        switch (g.screen) {
            case LIST -> {
                if (!use) return;
                if (slot == 49) p.closeInventory();
                else if (slot == 45 && g.page > 0) { g.page--; g.open(p); }
                else if (slot == 53 && e.getCurrentItem().getType() == Material.ARROW) { g.page++; g.open(p); }
                else if (slot < 45 && g.slotEntries[slot] != null) {
                    BanGui main = new BanGui(banManager, g.slotEntries[slot].getBanTarget().getName());
                    main.fromList = true;
                    main.page = g.page;
                    main.open(p);
                }
            }
            case MAIN -> {
                Material m = e.getCurrentItem().getType();
                if (m == Material.TNT && use) { g.permanent = true; g.screen = Screen.REASON; g.open(p); }
                else if (m == Material.CLOCK && use) { g.permanent = false; g.screen = Screen.DURATION; g.open(p); }
                else if (m == Material.LIME_DYE && p.hasPermission("easysystems.bans.unban")) {
                    boolean ok = banManager.unbanPlayer(g.target);
                    p.closeInventory();
                    if (ok) Msg.ok(p, "<green>Player <yellow><name></yellow> was unbanned.", Placeholder.unparsed("name", g.target));
                    else Msg.err(p, "<red>Player <yellow><name></yellow> is not banned.", Placeholder.unparsed("name", g.target));
                } else if (m == Material.ARROW && use && g.fromList) { g.screen = Screen.LIST; g.open(p); }
                else if (m == Material.BARRIER) p.closeInventory();
            }
            case DURATION -> {
                if (!use) return;
                int d = java.util.Arrays.binarySearch(DUR_SLOTS, slot);
                if (d >= 0) { g.seconds = DUR_SECS[d]; g.screen = Screen.REASON; g.open(p); }
                else if (slot == 31) { g.screen = Screen.MAIN; g.open(p); }
                else if (slot == 22) g.ask(p, "<gray>Enter the time in chat <dark_gray>(</dark_gray><yellow>e.g. 1d12h, 30m, 2w</yellow><dark_gray>)</dark_gray>. <dark_gray>(</dark_gray><yellow>cancel</yellow><dark_gray>)</dark_gray>");
            }
            case REASON -> {
                if (!use) return;
                if (slot >= 10 && slot < 10 + REASONS.length) g.ban(p, REASONS[slot - 10]);
                else if (slot == 31) { g.screen = g.permanent ? Screen.MAIN : Screen.DURATION; g.open(p); }
                else if (slot == 22) g.ask(p, "<gray>Enter the reason in chat. <dark_gray>(</dark_gray><yellow>cancel</yellow><dark_gray>)</dark_gray>");
            }
        }
    }

    private void ask(Player p, String msg) {
        p.closeInventory();
        PENDING.put(p.getUniqueId(), this);
        Msg.send(p, msg);
    }

    @EventHandler
    public void onChat(AsyncChatEvent e) {
        Player p = e.getPlayer();
        BanGui g = PENDING.get(p.getUniqueId());
        if (g == null) return;
        e.setCancelled(true);
        String text = PlainTextComponentSerializer.plainText().serialize(e.message()).trim();
        Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(BanGui.class), () -> {
            if (!p.isOnline() || PENDING.get(p.getUniqueId()) != g) return;
            if (text.equalsIgnoreCase("cancel")) { PENDING.remove(p.getUniqueId()); Msg.send(p, "<gray>Input cancelled."); g.open(p); return; }
            if (!p.hasPermission("easysystems.bans.use")) { PENDING.remove(p.getUniqueId()); Msg.err(p, "<red>You don't have permission to do that."); return; }
            if (g.screen == Screen.DURATION) {
                long s = TimeUtil.parseTime(text);
                if (s <= 0 || s > MAX_SECONDS) { Msg.err(p, "<red>Invalid time. Example: <yellow>1d12h</yellow>, <yellow>30m</yellow>, <yellow>2w</yellow> (max. 10 years)."); return; }
                PENDING.remove(p.getUniqueId());
                g.seconds = s; g.screen = Screen.REASON; g.open(p);
            } else {
                if (text.isEmpty()) { Msg.err(p, "<red>The reason must not be empty."); return; }
                PENDING.remove(p.getUniqueId());
                g.ban(p, text.length() > 100 ? text.substring(0, 100) : text);
            }
        });
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent e) {
        PENDING.remove(e.getPlayer().getUniqueId());
    }

    /** Sets the head immediately; if textures are missing, the profile is completed async (cache/online profile first). */
    private void setHead(Player viewer, int slot, ItemStack head, PlayerProfile pp) {
        UUID id = pp.getId();
        if (!pp.hasTextures()) {
            Player on = id == null ? null : Bukkit.getPlayer(id);
            PlayerProfile done = on != null ? on.getPlayerProfile() : id == null ? null : PROFILES.get(id);
            if (done != null) pp = done;
            else {
                Inventory mine = inv;
                PlayerProfile copy = id != null ? Bukkit.createProfile(id, pp.getName()) : Bukkit.createProfile(pp.getName());
                Bukkit.getScheduler().runTaskAsynchronously(JavaPlugin.getProvidingPlugin(BanGui.class), () -> {
                    if (!copy.complete(true) || !copy.hasTextures()) return;
                    PROFILES.put(copy.getId(), copy);
                    Bukkit.getScheduler().runTask(JavaPlugin.getProvidingPlugin(BanGui.class), () -> {
                        ItemStack cur = mine.getItem(slot);
                        if (viewer.getOpenInventory().getTopInventory() == mine && cur != null && cur.getType() == Material.PLAYER_HEAD) {
                            cur.editMeta(SkullMeta.class, m -> m.setPlayerProfile(copy));
                            mine.setItem(slot, cur);
                        }
                    });
                });
            }
        }
        PlayerProfile fin = pp;
        head.editMeta(SkullMeta.class, m -> m.setPlayerProfile(fin));
        inv.setItem(slot, head);
    }

    private void ban(Player p, String reason) {
        p.closeInventory();
        if (!banManager.banPlayer(target, permanent ? 0 : seconds, reason, p.getName())) {
            Msg.err(p, "<red>Failed to ban the player.");
            return;
        }
        String dur = permanent ? "Permanent" : TimeUtil.formatDuration(seconds);
        TagResolver[] r = {Placeholder.unparsed("name", target), Placeholder.unparsed("staff", p.getName()),
            Placeholder.unparsed("dur", dur), Placeholder.unparsed("reason", reason)};
        Msg.ok(p, "<green>Player <yellow><name></yellow> was banned (<yellow><dur></yellow>).", r);
        for (Player o : Bukkit.getOnlinePlayers()) {
            if (o != p && o.hasPermission("easysystems.bans.use")) {
                Msg.send(o, "<red>Player <yellow><name></yellow> was banned by <yellow><staff></yellow>: <yellow><dur></yellow>", r);
                Msg.send(o, "<red>Reason: <yellow><reason>", r);
            }
        }
    }
}
