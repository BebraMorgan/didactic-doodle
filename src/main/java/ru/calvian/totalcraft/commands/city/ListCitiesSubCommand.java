package ru.calvian.totalcraft.commands.city;

import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.service.CityService;

import java.util.List;

public class ListCitiesSubCommand extends PlayerSubCommand {

    private final CityService cityService;

    public ListCitiesSubCommand() {
        this.cityService = Totalcraft.getDependencies().getCityService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        List<City> cities = cityService.getAllCities();

        if (cities.isEmpty()) {
            sendInfo("Городов пока не существует");
            return;
        }

        sendInfo("=== Список городов (" + cities.size() + ") ===");

        int count = 0;
        for (City city : cities) {
            if (count >= 10) {
                sendInfo("... и еще " + (cities.size() - 10) + " городов");
                break;
            }

            // Загружаем город с игроками для получения актуального размера коллекции
            City cityWithPlayers = cityService.getCityWithAllRelations(city.getId()).orElse(city);

            String mayorName = cityWithPlayers.getMayor() != null ?
                    cityWithPlayers.getMayor().getName() : "нет";
            sendInfo("§e" + city.getName() + " §7- Мэр: " + mayorName +
                    " §7- Жителей: " + cityWithPlayers.getPlayers().size());
            count++;
        }
    }

    @Override
    protected int getMinArgs() {
        return 1;
    }

    @Override
    protected String getUsage() {
        return "city list";
    }

    @Override
    public String getName() {
        return "list";
    }
}