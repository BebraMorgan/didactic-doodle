package ru.calvian.totalcraft.commands.player;

import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.lib.command.AbstractCommand;

import java.util.stream.Stream;

public class PlayerCommand extends AbstractCommand {

    public PlayerCommand(Totalcraft plugin) {
        super(plugin, "player", Stream.of(new InfoSubCommand()));
    }
}