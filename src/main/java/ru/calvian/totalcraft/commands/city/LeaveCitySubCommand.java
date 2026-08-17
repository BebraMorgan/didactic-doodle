package ru.calvian.totalcraft.commands.city;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.player.PlayerLeaveCityEvent;
import ru.calvian.totalcraft.lib.command.Messages;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.GamePlayerService;

public class LeaveCitySubCommand extends PlayerSubCommand {

    private final GamePlayerService playerService;

    public LeaveCitySubCommand() {
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        GamePlayer gamePlayer = playerService.getPlayer(player.getUniqueId()).orElse(null);

        if (gamePlayer == null || gamePlayer.getCity() == null) {
            sendError(Messages.NO_CITY);
            return;
        }

        City city = gamePlayer.getCity();

        PlayerLeaveCityEvent event = new PlayerLeaveCityEvent(player, gamePlayer, city);
        Bukkit.getPluginManager().callEvent(event);

        if (event.isCancelled()) {
            String message = event.getCancelMessage();
            sendError(message != null ? message : "Действие отменено");
            return;
        }

        try {
            playerService.leaveCity(gamePlayer.getUuid());
            sendSuccess("Вы успешно покинули город '" + city.getName() + "'!");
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
        return "city leave";
    }

    @Override
    public String getName() {
        return "leave";
    }
}