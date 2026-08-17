package ru.calvian.totalcraft.lib.repository;

import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public interface CityRepository {

    City save(City city);

    Optional<City> findById(Long id);

    Optional<City> findByName(String name);


    List<City> findAll();
    Optional<City> findByNameWithPlayers(String name);

    Optional<City> findByIdWithAllRelations(Long id);
    List<City> findByState(State state);
    Optional<City> findByMayorWithPlayers(GamePlayer mayor);

    List<City> findByProvince(Province province);

    List<City> findByMayor(GamePlayer mayor);

    List<City> findWithoutState();

    void delete(Long id);

    boolean existsByName(String name);

    long count();
}