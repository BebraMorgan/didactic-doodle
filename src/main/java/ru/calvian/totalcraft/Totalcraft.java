package ru.calvian.totalcraft;

import lombok.Getter;
import org.bukkit.plugin.java.JavaPlugin;
import ru.calvian.totalcraft.commands.city.CityCommand;
import ru.calvian.totalcraft.core.DependencyManager;
import ru.calvian.totalcraft.listener.CityEventListener;
import ru.calvian.totalcraft.listener.CityMapRenderListener;
import ru.calvian.totalcraft.listener.PlayerJoinListener;
import ru.calvian.totalcraft.map.MapRenderService;
import ru.calvian.totalcraft.map.SquareMapManager;
import ru.calvian.totalcraft.utils.HibernateUtil;

@Getter
public final class Totalcraft extends JavaPlugin {
    @Getter
    private static Totalcraft instance;
    private static DependencyManager dependencyManager;
    private MapRenderService mapRenderService;
    private SquareMapManager mapManager;

    @Override
    public void onEnable() {
        instance = this;
        getLogger().info("Enabling TotalCraft...");

        HibernateUtil.init();

        dependencyManager = new DependencyManager();
        getLogger().info("Dependencies initialized.");

        this.mapManager = new SquareMapManager();
        this.mapManager.init();

        this.mapRenderService = new MapRenderService(mapManager, dependencyManager.getProvinceService(), dependencyManager.getCityService());
        this.mapRenderService.initializeAndRender();
        new CityCommand(this);
        getServer().getPluginManager().registerEvents(new CityMapRenderListener(), this);
        getServer().getPluginManager().registerEvents(new CityEventListener(), this);
        getServer().getPluginManager().registerEvents(new PlayerJoinListener(), this);
        getLogger().info("TotalCraft enabled successfully.");
    }

    @Override
    public void onDisable() {
        getLogger().info("Disabling TotalCraft...");

        if (mapRenderService != null) {
            mapRenderService.shutdown();
        }

        if (dependencyManager != null) {
            dependencyManager.shutdown();
        }

        instance = null;
        getLogger().info("TotalCraft disabled successfully.");
    }

    public static DependencyManager getDependencies() {
        if (instance == null) {
            throw new IllegalStateException("TotalCraft plugin is not enabled yet!");
        }
        return instance.dependencyManager;
    }
}