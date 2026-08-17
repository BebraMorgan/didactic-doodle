package ru.calvian.totalcraft.service;

import org.bukkit.entity.Player;
import ru.calvian.totalcraft.lib.repository.CityRepository;
import ru.calvian.totalcraft.lib.repository.GamePlayerRepository;
import ru.calvian.totalcraft.lib.repository.StateRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GamePlayerService {

    private final GamePlayerRepository playerRepository;
    private final CityRepository cityRepository;
    private final StateRepository stateRepository;

    public GamePlayerService(GamePlayerRepository playerRepository,
                             CityRepository cityRepository,
                             StateRepository stateRepository) {
        this.playerRepository = playerRepository;
        this.cityRepository = cityRepository;
        this.stateRepository = stateRepository;
    }

    /**
     * Получает или создаёт игрока при входе на сервер.
     * Обновляет имя, если оно изменилось.
     *
     * @param bukkitPlayer Bukkit-игрок
     * @return сущность игрока из БД (созданная или существующая)
     * @throws IllegalArgumentException если bukkitPlayer == null
     */
    public GamePlayer getOrCreatePlayer(Player bukkitPlayer) {
        if (bukkitPlayer == null) {
            throw new IllegalArgumentException("Bukkit player cannot be null");
        }

        UUID uuid = bukkitPlayer.getUniqueId();
        String name = bukkitPlayer.getName();

        Optional<GamePlayer> existing = playerRepository.findByUuid(uuid);

        if (existing.isPresent()) {
            GamePlayer player = existing.get();
            if (!name.equals(player.getName())) {
                player.setName(name);
                playerRepository.save(player);
            }
            return player;
        }

        GamePlayer newPlayer = new GamePlayer(uuid, name);
        playerRepository.save(newPlayer);
        return newPlayer;
    }

    /**
     * Находит игрока по UUID.
     */
    public Optional<GamePlayer> getPlayer(UUID uuid) {
        if (uuid == null) return Optional.empty();
        return playerRepository.findByUuid(uuid);
    }

    /**
     * Находит игрока по имени (без учёта регистра).
     */
    public Optional<GamePlayer> getPlayerByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return playerRepository.findByName(name);
    }

    /**
     * Возвращает город, в котором состоит игрок (если есть).
     */
    public Optional<City> getPlayerCity(UUID playerUuid) {
        return playerRepository.findByUuid(playerUuid)
                .map(GamePlayer::getCity);
    }

    /**
     * Возвращает всех игроков указанного города.
     */
    public List<GamePlayer> getCityMembers(Long cityId) {
        return cityRepository.findById(cityId)
                .map(playerRepository::findByCity)
                .orElse(List.of());
    }

    /**
     * Проверяет, является ли игрок мэром какого-либо города.
     */
    public boolean isMayor(UUID playerUuid) {
        return playerRepository.findByUuid(playerUuid)
                .map(this::isMayor)
                .orElse(false);
    }

    /**
     * Проверяет, является ли игрок мэром какого-либо города.
     */
    public boolean isMayor(GamePlayer player) {
        if (player == null) return false;
        return !cityRepository.findByMayor(player).isEmpty();
    }

    /**
     * Проверяет, является ли игрок лидером какого-либо государства.
     */
    public boolean isLeader(UUID playerUuid) {
        return playerRepository.findByUuid(playerUuid)
                .map(this::isLeader)
                .orElse(false);
    }

    /**
     * Проверяет, является ли игрок лидером какого-либо государства.
     */
    public boolean isLeader(GamePlayer player) {
        if (player == null) return false;
        return stateRepository.findByLeader(player).isPresent();
    }

    /**
     * Проверяет, имеет ли игрок VIP-статус (мэр или лидер).
     */
    public boolean isVIP(GamePlayer player) {
        return isMayor(player) || isLeader(player);
    }

    /**
     * Возвращает город, которым управляет игрок (если он мэр).
     */
    public Optional<City> getCityWherePlayerIsMayor(GamePlayer player) {
        if (player == null) return Optional.empty();
        List<City> cities = cityRepository.findByMayor(player);
        return cities.isEmpty() ? Optional.empty() : Optional.of(cities.get(0));
    }

    /**
     * Возвращает государство, которым управляет игрок (если он лидер).
     */
    public Optional<State> getStateWherePlayerIsLeader(GamePlayer player) {
        if (player == null) return Optional.empty();
        return stateRepository.findByLeader(player);
    }

    /**
     * Возвращает всех игроков без города.
     */
    public List<GamePlayer> getPlayersWithoutCity() {
        return playerRepository.findWithoutCity();
    }

    /**
     * Удаляет игрока из БД.
     *
     * @param uuid UUID игрока
     * @throws IllegalArgumentException если игрок не найден
     */
    public void deletePlayer(UUID uuid) {
        if (!playerRepository.exists(uuid)) {
            throw new IllegalArgumentException("Игрок с UUID " + uuid + " не найден");
        }
        playerRepository.delete(uuid);
    }

    /**
     * Возвращает общее количество зарегистрированных игроков.
     */
    public long getPlayersCount() {
        return playerRepository.count();
    }

    /**
     * Вступает игрока в город.
     *
     * @param playerUuid UUID игрока
     * @param cityId     ID города
     * @throws IllegalArgumentException если игрок или город не найдены
     * @throws IllegalStateException    если игрок уже состоит в городе
     */
    public void joinCity(UUID playerUuid, Long cityId) {
        Optional<GamePlayer> playerOpt = playerRepository.findByUuid(playerUuid);
        Optional<City> cityOpt = cityRepository.findById(cityId);

        if (playerOpt.isEmpty()) {
            throw new IllegalArgumentException("Игрок с UUID " + playerUuid + " не найден");
        }

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        GamePlayer player = playerOpt.get();
        City city = cityOpt.get();

        if (player.getCity() != null) {
            throw new IllegalStateException("Игрок уже состоит в городе '" + player.getCity().getName() + "'");
        }

        player.setCity(city);
        city.addPlayer(player);

        playerRepository.save(player);
        cityRepository.save(city);
    }

    /**
     * Выводит игрока из города.
     *
     * @param playerUuid UUID игрока
     * @throws IllegalArgumentException если игрок не найден
     * @throws IllegalStateException    если игрок не состоит в городе или является мэром
     */
    public void leaveCity(UUID playerUuid) {
        Optional<GamePlayer> playerOpt = playerRepository.findByUuid(playerUuid);

        if (playerOpt.isEmpty()) {
            throw new IllegalArgumentException("Игрок с UUID " + playerUuid + " не найден");
        }

        GamePlayer player = playerOpt.get();

        if (player.getCity() == null) {
            throw new IllegalStateException("Игрок не состоит в городе");
        }

        City city = player.getCity();

        if (city.getMayor() != null && city.getMayor().getUuid().equals(playerUuid)) {
            throw new IllegalStateException("Мэр не может покинуть город. Сначала передайте права другому игроку");
        }

        city.removePlayer(player);
        player.setCity(null);

        cityRepository.save(city);
        playerRepository.save(player);
    }
}