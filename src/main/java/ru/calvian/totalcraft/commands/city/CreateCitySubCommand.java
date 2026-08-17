package ru.calvian.totalcraft.commands.city;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.locationtech.jts.geom.Point;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.city.CityCreateEvent;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.CityService;
import ru.calvian.totalcraft.service.GamePlayerService;
import ru.calvian.totalcraft.utils.GeometryUtil;

import java.util.Arrays;

public class CreateCitySubCommand extends PlayerSubCommand {

    private final CityService cityService;
    private final GamePlayerService playerService;

    public CreateCitySubCommand() {
        this.cityService = Totalcraft.getDependencies().getCityService();
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        String cityName = String.join(" ", Arrays.copyOfRange(args, 1, args.length)).trim();

        GamePlayer gamePlayer = playerService.getOrCreatePlayer(player);

        if (playerService.isMayor(gamePlayer)) {
            sendError("Вы уже являетесь мэром другого города");
            return;
        }

        try {

            Location location = player.getLocation();
            Point point = GeometryUtil.point(location.getX(), location.getZ());

            City city = cityService.createCity(cityName, gamePlayer, point);

            CityCreateEvent event = new CityCreateEvent(player, gamePlayer, cityName);
            event.setCity(city);
            Bukkit.getPluginManager().callEvent(event);

            sendSuccess("Город '" + cityName + "' успешно создан!");
            sendInfo("Вы назначены мэром города");

        } catch (IllegalArgumentException | IllegalStateException e) {
            sendError(e.getMessage());
        } catch (Exception e) {
            sendError("Произошла внутренняя ошибка при создании города.");
            e.printStackTrace();
        }
    }

    @Override
    protected int getMinArgs() {
        return 2;
    }

    @Override
    protected String getUsage() {
        return "city create <название>";
    }

    @Override
    public String getName() {
        return "create";
    }
}