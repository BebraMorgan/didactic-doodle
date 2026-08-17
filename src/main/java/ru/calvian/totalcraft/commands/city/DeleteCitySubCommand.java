package ru.calvian.totalcraft.commands.city;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.city.CityDeleteEvent;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.CityService;
import ru.calvian.totalcraft.service.GamePlayerService;

public class DeleteCitySubCommand extends PlayerSubCommand {

    private final CityService cityService;
    private final GamePlayerService playerService;

    public DeleteCitySubCommand() {
        this.cityService = Totalcraft.getDependencies().getCityService();
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        GamePlayer gamePlayer = playerService.getOrCreatePlayer(player);

        if (!playerService.isMayor(gamePlayer)) {
            sendError("Вы не являетесь мэром какого-либо города");
            return;
        }

        // Используем метод с JOIN FETCH для загрузки города с игроками
        City city = cityService.getCityWherePlayerIsMayorWithPlayers(gamePlayer)
                .orElse(null);

        if (city == null) {
            sendError("Не удалось найти ваш город");
            return;
        }

        // Создаем событие
        CityDeleteEvent event = new CityDeleteEvent(player, gamePlayer, city);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            String message = event.getCancelMessage();
            sendError(message != null ? message : "Удаление города отменено");
            return;
        }

        try {
            String cityName = city.getName();
            cityService.deleteCity(city.getId());

            sendSuccess("Город '" + cityName + "' успешно удален");

        } catch (IllegalArgumentException | IllegalStateException e) {
            sendError(e.getMessage());
        }
    }

    @Override
    protected int getMinArgs() {
        return 1;
    }

    @Override
    protected String getUsage() {
        return "city delete";
    }

    @Override
    public String getName() {
        return "delete";
    }
}