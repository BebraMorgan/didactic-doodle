package ru.calvian.totalcraft.lib.repository;

import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GamePlayerRepository {

    void save(GamePlayer player);

    Optional<GamePlayer> findByUuid(UUID uuid);

    Optional<GamePlayer> findByName(String name);

    List<GamePlayer> findAll();

    List<GamePlayer> findByCity(City city);

    List<GamePlayer> findWithoutCity();

    List<GamePlayer> findAllMayors();

    List<GamePlayer> findAllLeaders();

    void delete(UUID uuid);

    boolean exists(UUID uuid);

    long count();
}
