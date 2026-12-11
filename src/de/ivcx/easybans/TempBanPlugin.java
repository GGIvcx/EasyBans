package de.ivcx.easybans;

import org.bukkit.plugin.java.JavaPlugin;

public class TempBanPlugin extends JavaPlugin {

    private BanManager banManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Msg.load(getConfig().getString("prefix"));
        this.banManager = new BanManager();
        
        getCommand("ban").setExecutor(new BanCommand(banManager));
        
        getServer().getPluginManager().registerEvents(new LoginListener(banManager), this);
        
        getServer().getPluginManager().registerEvents(new BanGui(banManager, null), this);

        getServer().getScheduler().runTaskTimer(this, 
            () -> banManager.checkExpiredBans(), 
            20L, 1200L);
        
        getLogger().info("EasyBans enabled.");
    }

    @Override
    public void onDisable() {
        getLogger().info("EasyBans disabled.");
    }

    public BanManager getBanManager() {
        return banManager;
    }
}
