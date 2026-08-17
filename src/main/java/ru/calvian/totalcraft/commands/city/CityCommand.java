package ru.calvian.totalcraft.commands.city;

import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.lib.command.AbstractCommand;

import java.util.stream.Stream;

public class CityCommand extends AbstractCommand {

    public CityCommand(Totalcraft plugin) {
        super(plugin, "city", Stream.of(
                new CreateCitySubCommand(),
                new DeleteCitySubCommand(),
                new JoinCitySubCommand(),
                new LeaveCitySubCommand(),
                new InfoCitySubCommand(),
                new ListCitiesSubCommand()
        ));
    }
}