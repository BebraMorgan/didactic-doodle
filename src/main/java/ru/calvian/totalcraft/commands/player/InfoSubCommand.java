package ru.calvian.totalcraft.commands.player;

import org.bukkit.entity.Player;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.lib.command.PlayerSubCommand;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.GamePlayerService;

import java.util.Optional;

public class InfoSubCommand extends PlayerSubCommand {

    private final GamePlayerService playerService;

    public InfoSubCommand() {
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    @Override
    protected void executePlayer(Player player, String[] args) {
        GamePlayer gamePlayer = playerService.getOrCreatePlayer(player);

        player.sendMessage("§6§l=== Информация об игроке ===");
        player.sendMessage("§eНик: §f" + gamePlayer.getName());

        Optional<City> cityOpt = playerService.getPlayerCity(gamePlayer.getUuid());
        if (cityOpt.isPresent()) {
            player.sendMessage("§eГород: §f" + cityOpt.get().getName());
        } else {
            player.sendMessage("§eГород: §fОтсутствует");
        }

        String status = "§7Обычный житель";
        if (playerService.isLeader(gamePlayer)) {
            status = "§4§lЛидер государства";
        } else if (playerService.isMayor(gamePlayer)) {
            status = "§9§lМэр города";
        }

        player.sendMessage("§eСтатус: " + status);
        player.sendMessage("§6§l==========================");
    }

    @Override
    protected int getMinArgs() {
        return 1; // Только "info"
    }

    @Override
    protected String getUsage() {
        return "player info";
    }

    @Override
    public String getName() {
        return "info";
    }
}