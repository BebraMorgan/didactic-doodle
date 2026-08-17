package ru.calvian.totalcraft.listener;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.service.GamePlayerService;

/**
 * Листенер для обработки событий подключения игроков к серверу.
 */
public class PlayerJoinListener implements Listener {

    private final GamePlayerService playerService;

    public PlayerJoinListener() {
        this.playerService = Totalcraft.getDependencies().getGamePlayerService();
    }

    /**
     * Обрабатывает вход игрока на сервер.
     * Создает запись в БД, если игрок зашел впервые.
     */
    @EventHandler(priority = EventPriority.HIGH)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player bukkitPlayer = event.getPlayer();

        try {
            GamePlayer gamePlayer = playerService.getOrCreatePlayer(bukkitPlayer);

            if (gamePlayer.getCity() != null) {
                bukkitPlayer.sendMessage("§7Вы состоите в городе: §e" + gamePlayer.getCity().getName());
            }

        } catch (Exception e) {
            Totalcraft.getInstance().getLogger().severe("Ошибка при создании/загрузке игрока " + bukkitPlayer.getName() + ": " + e.getMessage());
            e.printStackTrace();
        }
    }
}