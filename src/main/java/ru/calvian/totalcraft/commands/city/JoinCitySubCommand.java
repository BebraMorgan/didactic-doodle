package ru.calvian.totalcraft.commands.city;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.player.PlayerJoinCityEvent;
import ru.calvian.totalcraft.lib.command.Messages;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.CityService;
import ru.calvian.totalcraft.service.GamePlayerService;

import java.util.Optional;

public class JoinCitySubCommand extends PlayerSubCommand {

    private final CityService cityService;
    private final GamePlayerService playerService;

    public JoinCitySubCommand() {
        this.cityService = Totalcraft.getDependencies().getCityService();
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        String cityName = args[1];

        Optional<City> cityOpt = cityService.getCityByName(cityName);
        if (cityOpt.isEmpty()) {
            sendError(Messages.CITY_NOT_FOUND);
            return;
        }

        GamePlayer gamePlayer = playerService.getOrCreatePlayer(player);

        if (gamePlayer.getCity() != null) {
            sendError(String.format(Messages.ALREADY_IN_CITY, gamePlayer.getCity().getName()));
            return;
        }

        City city = cityOpt.get();
        City previousCity = gamePlayer.getCity();

        PlayerJoinCityEvent event = new PlayerJoinCityEvent(player, gamePlayer, city, previousCity);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            String message = event.getCancelMessage();
            sendError(message != null ? message : "Действие отменено");
            return;
        }

        try {
            playerService.joinCity(gamePlayer.getUuid(), city.getId());
            sendSuccess(String.format("Вы успешно вступили в город '%s'!", city.getName()));
        } catch (IllegalArgumentException | IllegalStateException e) {
            sendError(e.getMessage());
        }
    }

    @Override
    protected int getMinArgs() {
        return 2;
    }

    @Override
    protected String getUsage() {
        return "city join <название>";
    }

    @Override
    public String getName() {
        return "join";
    }
}