package ru.calvian.totalcraft.lib.repository;

import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;
import org.locationtech.jts.geom.Point;

import java.util.List;
import java.util.Optional;

public interface ProvinceRepository {

    Province save(Province province);

    Optional<Province> findById(Long id);

    Optional<Province> findByName(String name);
    List<Province> findAllWithAllRelations();

    List<Province> findAll();

    List<Province> findByCountry(String country);

    List<Province> findByState(State state);

    List<Province> findWithoutState();

    List<Province> findWithoutCity();

    Optional<Province> findByCity(City city);

    Optional<Province> findByCityId(Long cityId);

    void delete(Long id);

    Optional<Province> findByLocation(Point point);

    boolean existsByName(String name);

    long count();
}
