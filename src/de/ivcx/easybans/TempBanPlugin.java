package de.ivcx.easybans;

import org.bukkit.plugin.java.JavaPlugin;

public class TempBanPlugin extends JavaPlugin {

    private BanManager banManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        Msg.load(getConfig().getString("prefix"));
        // Initialisiere BanManager
        this.banManager = new BanManager();
        
        // Registriere Commands
        getCommand("ban").setExecutor(new BanCommand(banManager));
        
        // Registriere Events
        getServer().getPluginManager().registerEvents(new LoginListener(banManager), this);
        
        getServer().getPluginManager().registerEvents(new BanGui(banManager, null), this);

        // Starte Ban-Checker Task (prüft alle 60 Sekunden)
        getServer().getScheduler().runTaskTimer(this, 
            () -> banManager.checkExpiredBans(), 
            20L, 1200L);
        
        getLogger().info("EasyBans wurde aktiviert.");
    }

    @Override
    public void onDisable() {
        getLogger().info("EasyBans wurde deaktiviert.");
    }

    public BanManager getBanManager() {
        return banManager;
    }
}
