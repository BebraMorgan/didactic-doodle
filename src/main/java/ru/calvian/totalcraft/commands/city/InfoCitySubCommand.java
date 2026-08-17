package ru.calvian.totalcraft.commands.city;

import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.lib.command.Messages;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.CityService;

import java.util.Optional;

public class InfoCitySubCommand extends PlayerSubCommand {

    private final CityService cityService;

    public InfoCitySubCommand() {
        this.cityService = Totalcraft.getDependencies().getCityService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        String cityName = args.length > 1 ? args[1] : null;

        Optional<City> cityOpt;

        if (cityName != null) {
            // ИСПОЛЬЗУЕМ НОВЫЙ МЕТОД с JOIN FETCH
            cityOpt = cityService.getCityByNameWithPlayers(cityName);
        } else {
            // Если название не указано, показываем информацию о текущем городе игрока
            GamePlayer gamePlayer = Totalcraft.getDependencies()
                    .getGamePlayerService()
                    .getOrCreatePlayer(player);

            if (gamePlayer.getCity() == null) {
                sendError("Вы не состоите в городе. Укажите название города");
                return;
            }

            // Загружаем город со всеми связями
            cityOpt = cityService.getCityWithAllRelations(gamePlayer.getCity().getId());
        }

        if (cityOpt.isEmpty()) {
            sendError(Messages.CITY_NOT_FOUND);
            return;
        }

        City city = cityOpt.get();

        sendInfo("=== Информация о городе: " + city.getName() + " ===");
        sendInfo("ID: " + city.getId());

        if (city.getMayor() != null) {
            sendInfo("Мэр: " + city.getMayor().getName());
        } else {
            sendInfo("Мэр: не назначен");
        }

        // ТЕПЕРЬ ЭТО РАБОТАЕТ БЕЗ ОШИБОК!
        sendInfo("Жителей: " + city.getPlayers().size());

        if (city.getState() != null) {
            sendInfo("Государство: " + city.getState().getName());
        } else {
            sendInfo("Государство: независимый город");
        }

        if (city.getProvince() != null) {
            sendInfo("Провинция: " + city.getProvince().getName());
        }
    }

    @Override
    protected int getMinArgs() {
        return 1;
    }

    @Override
    protected String getUsage() {
        return "city info [название]";
    }

    @Override
    public String getName() {
        return "info";
    }
}