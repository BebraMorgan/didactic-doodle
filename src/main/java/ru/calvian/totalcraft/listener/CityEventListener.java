package ru.calvian.totalcraft.listener;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import ru.calvian.totalcraft.Totalcraft;
import ru.calvian.totalcraft.events.city.CityCreateEvent;
import ru.calvian.totalcraft.events.city.CityDeleteEvent;
import ru.calvian.totalcraft.events.player.PlayerJoinCityEvent;
import ru.calvian.totalcraft.events.player.PlayerLeaveCityEvent;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Листенер для обработки всех событий городов.
 */
public class CityEventListener implements Listener {



    /**
     * Валидация создания города.
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onCityCreateValidate(CityCreateEvent event) {
        GamePlayer player = event.getGamePlayer();
        String cityName = event.getCityName();

        // Проверка 1: Название не должно содержать запрещенные слова
        if (containsForbiddenWords(cityName)) {
            event.setCancelled(true);
            event.setCancelMessage("Название города содержит запрещенные слова");
            return;
        }

        // Проверка 2: Игрок не должен быть мэром другого города
        if (Totalcraft.getDependencies().getGamePlayerService().isMayor(player)) {
            event.setCancelled(true);
            event.setCancelMessage("Вы уже являетесь мэром другого города");
            return;
        }

        // Проверка 3: Игрок должен иметь разрешение на создание города
        if (!event.getBukkitPlayer().hasPermission("totalcraft.city.create")) {
            event.setCancelled(true);
            event.setCancelMessage("У вас нет прав на создание города");
            return;
        }

        // Проверка 4: Кулдаун на создание города (пример)
        if (hasCreateCooldown(player)) {
            long remainingTime = getCreateCooldownTime(player);
            event.setCancelled(true);
            event.setCancelMessage("Вы сможете создать город через " + remainingTime + " секунд");
            return;
        }

        // Логирование
        System.out.println("[TotalCraft] Игрок " + player.getName() +
                " создает город '" + cityName + "'");
    }

    /**
     * Обработка успешного создания города.
     */
    /**
     * Обработка успешного создания города.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCityCreateSuccess(CityCreateEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();

        if (city == null) {
            return;
        }

        Bukkit.broadcastMessage("§6[TotalCraft] §e" + player.getName() +
                " §aсоздал новый город '§e" + city.getName() + "§a'!");

        System.out.println("[TotalCraft Audit] Город '" + city.getName() +
                "' успешно создан игроком " + player.getName());
    }

    // ========================================
    // СОБЫТИЯ УДАЛЕНИЯ ГОРОДА
    // ========================================

    /**
     * Валидация удаления города.
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onCityDeleteValidate(CityDeleteEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();

        if (city.getMayor() == null || !city.getMayor().getUuid().equals(player.getUuid())) {
            event.setCancelled(true);
            event.setCancelMessage("Только мэр может удалить город");
            return;
        }

        // БЕЗОПАСНАЯ ПРОВЕРКА: Используем сервис вместо прямой работы с коллекцией
        int playerCount = Totalcraft.getDependencies()
                .getCityService()
                .getCityPlayers(city.getId())
                .size();

        if (playerCount > 1) {
            event.setCancelled(true);
            event.setCancelMessage("Нельзя удалить город с жителями. Сначала все жители должны покинуть город");
            return;
        }

        if (city.getState() != null) {
            event.setCancelled(true);
            event.setCancelMessage("Нельзя удалить город, входящий в государство. Сначала выведите город из государства");
            return;
        }

        System.out.println("[TotalCraft] Игрок " + player.getName() +
                " удаляет город '" + city.getName() + "'");
    }

    /**
     * Обработка успешного удаления города.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onCityDeleteSuccess(CityDeleteEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();
        String cityName = city.getName();

        // Уведомление всех игроков на сервере
        Bukkit.broadcastMessage("§6[TotalCraft] §cГород '" + cityName +
                "' §cбыл распущен игроком " + player.getName() + "!");

        // Логирование
        System.out.println("[TotalCraft Audit] Город '" + cityName +
                "' успешно удален игроком " + player.getName());

        // Сохранение в статистику
        // statsService.incrementCitiesDeleted(player.getUuid());
    }



    // ========================================
    // СОБЫТИЯ ВСТУПЛЕНИЯ В ГОРОД
    // ========================================

    /**
     * Валидация вступления в город.
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerJoinCityValidate(PlayerJoinCityEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();



        // Проверка 2: Лимит игроков в городе
        int maxPlayers = getMaxPlayersForCity(city);
        if (city.getPlayers().size() >= maxPlayers) {
            event.setCancelled(true);
            event.setCancelMessage("Город переполнен. Максимум " + maxPlayers + " игроков");
            return;
        }


        // Проверка 4: Если это переход из другого города, проверяем ограничения
        if (event.isTransfer()) {
            City previousCity = event.getPreviousCity();

            // Пример: нельзя переходить из города в государство, с которым идет война
            if (previousCity.getState() != null && city.getState() != null) {
                if (isAtWar(previousCity.getState(), city.getState())) {
                    event.setCancelled(true);
                    event.setCancelMessage("Вы не можете перейти в город враждебного государства во время войны");
                    return;
                }
            }
        }

        // Проверка 5: Игрок должен иметь разрешение на вступление
        if (!event.getBukkitPlayer().hasPermission("totalcraft.city.join")) {
            event.setCancelled(true);
            event.setCancelMessage("У вас нет прав на вступление в город");
            return;
        }

        // Логирование
        System.out.println("[TotalCraft] Игрок " + player.getName() +
                " вступает в город " + city.getName());
    }

    /**
     * Обработка успешного вступления в город.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerJoinCitySuccess(PlayerJoinCityEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();

        // Уведомление жителей города
        notifyCityMembers(city, "§e" + player.getName() + " §aприсоединился к городу!");

        // Отправка личного сообщения игроку
        Player bukkitPlayer = event.getBukkitPlayer();
        bukkitPlayer.sendMessage("§aДобро пожаловать в город '" + city.getName() + "'!");

        // Начисление бонусов за вступление (если есть система экономики)
        // economyService.giveJoinBonus(player.getUuid());

        // Логирование
        System.out.println("[TotalCraft Audit] Игрок " + player.getName() +
                " успешно вступил в город " + city.getName());

        // Сохранение в статистику
        // statsService.incrementCityJoins(player.getUuid());
    }

    // ========================================
    // СОБЫТИЯ ВЫХОДА ИЗ ГОРОДА
    // ========================================

    /**
     * Валидация выхода из города.
     */
    @EventHandler(priority = EventPriority.NORMAL)
    public void onPlayerLeaveCityValidate(PlayerLeaveCityEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();

        // Проверка 1: Мэр не может просто выйти из города
        if (city.getMayor() != null && city.getMayor().getUuid().equals(player.getUuid())) {
            event.setCancelled(true);
            event.setCancelMessage("Мэр не может покинуть город. Сначала передайте права другому игроку");
            return;
        }

        // Проверка 2: Кулдаун на выход (пример)
        if (hasLeaveCooldown(player)) {
            long remainingTime = getLeaveCooldownTime(player);
            event.setCancelled(true);
            event.setCancelMessage("Вы сможете покинуть город через " + remainingTime + " секунд");
            return;
        }

        // Проверка 3: Игрок должен иметь разрешение на выход
        if (!event.getBukkitPlayer().hasPermission("totalcraft.city.leave")) {
            event.setCancelled(true);
            event.setCancelMessage("У вас нет прав на выход из города");
            return;
        }

        // Логирование
        System.out.println("[TotalCraft] Игрок " + player.getName() +
                " покидает город " + city.getName());
    }

    /**
     * Обработка успешного выхода из города.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onPlayerLeaveCitySuccess(PlayerLeaveCityEvent event) {
        GamePlayer player = event.getGamePlayer();
        City city = event.getCity();

        // Уведомление жителей города
        notifyCityMembers(city, "§e" + player.getName() + " §cпокинул город");

        // Отправка личного сообщения игроку
        Player bukkitPlayer = event.getBukkitPlayer();
        bukkitPlayer.sendMessage("§7Вы покинули город '" + city.getName() + "'");

        // Сброс бонусов города (если есть система экономики)
        // economyService.removeCityBonuses(player.getUuid());

        // Логирование
        System.out.println("[TotalCraft Audit] Игрок " + player.getName() +
                " успешно покинул город " + city.getName());

        // Сохранение в статистику
        // statsService.incrementCityLeaves(player.getUuid());
    }

    // ========================================
    // ВСПОМОГАТЕЛЬНЫЕ МЕТОДЫ
    // ========================================

    private boolean containsForbiddenWords(String text) {
        // Пример: проверка на запрещенные слова
        String lowerText = text.toLowerCase();
        return lowerText.contains("admin") ||
                lowerText.contains("moder") ||
                lowerText.contains("server");
    }

    private boolean hasCreateCooldown(GamePlayer player) {
        // Здесь должна быть логика проверки кулдауна на создание города
        return false;
    }

    private long getCreateCooldownTime(GamePlayer player) {
        // Здесь должна быть логика получения времени кулдауна
        return 0;
    }

    private boolean hasDeleteCooldown(City city) {
        // Здесь должна быть логика проверки кулдауна на удаление города
        return false;
    }

    private long getDeleteCooldownTime(City city) {
        // Здесь должна быть логика получения времени кулдауна
        return 0;
    }

    private boolean hasLeaveCooldown(GamePlayer player) {
        // Здесь должна быть логика проверки кулдауна на выход из города
        return false;
    }

    private long getLeaveCooldownTime(GamePlayer player) {
        // Здесь должна быть логика получения времени кулдауна
        return 0;
    }

    private int getMaxPlayersForCity(City city) {
        // Здесь должна быть логика получения лимита игроков для города
        // Может зависеть от уровня города, ранга мэра и т.д.
        return 100;
    }

    private boolean isAtWar(Object state1, Object state2) {
        // Здесь должна быть логика проверки войны между государствами
        return false;
    }

    private void notifyCityMembers(City city, String message) {
        // Уведомление всех жителей города, которые онлайн
        city.getPlayers().forEach(gamePlayer -> {
            Player bukkitPlayer = Bukkit.getPlayer(gamePlayer.getUuid());
            if (bukkitPlayer != null && bukkitPlayer.isOnline()) {
                bukkitPlayer.sendMessage(message);
            }
        });
    }
}