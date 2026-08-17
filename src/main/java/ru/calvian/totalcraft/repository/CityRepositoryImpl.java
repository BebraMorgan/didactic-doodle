package ru.calvian.totalcraft.repository;

import org.hibernate.SessionFactory;
import ru.calvian.totalcraft.lib.repository.AbstractRepository;
import ru.calvian.totalcraft.lib.repository.CityRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public class CityRepositoryImpl extends AbstractRepository implements CityRepository {

    public CityRepositoryImpl(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    @Override
    public City save(City city) {
        return db.execute(session -> session.merge(city));
    }

    @Override
    public Optional<City> findById(Long id) {
        return db.query(session ->
                Optional.ofNullable(session.get(City.class, id))
        );
    }

    @Override
    public Optional<City> findByName(String name) {
        return db.query(session ->
                session.createQuery(
                                "FROM City WHERE LOWER(name) = LOWER(:name)", City.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    // НОВАЯ РЕАЛИЗАЦИЯ: Загрузка города с игроками через JOIN FETCH
    @Override
    public Optional<City> findByNameWithPlayers(String name) {
        return db.query(session ->
                session.createQuery(
                                "SELECT DISTINCT c FROM City c " +
                                        "LEFT JOIN FETCH c.players " +
                                        "WHERE LOWER(c.name) = LOWER(:name)", City.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    // НОВАЯ РЕАЛИЗАЦИЯ: Загрузка города со всеми связями
    @Override
    public Optional<City> findByIdWithAllRelations(Long id) {
        return db.query(session ->
                session.createQuery(
                                "SELECT DISTINCT c FROM City c " +
                                        "LEFT JOIN FETCH c.players " +
                                        "LEFT JOIN FETCH c.mayor " +
                                        "LEFT JOIN FETCH c.state " +
                                        "LEFT JOIN FETCH c.province " +
                                        "WHERE c.id = :id", City.class)
                        .setParameter("id", id)
                        .uniqueResultOptional()
        );
    }



    @Override
    public List<City> findAll() {
        return db.query(session ->
                session.createQuery("FROM City", City.class).list()
        );
    }

    @Override
    public List<City> findByState(State state) {
        return db.query(session ->
                session.createQuery("FROM City WHERE state = :state", City.class)
                        .setParameter("state", state)
                        .list()
        );
    }

    @Override
    public Optional<City> findByMayorWithPlayers(GamePlayer mayor) {
        return db.query(session ->
                session.createQuery(
                                "SELECT DISTINCT c FROM City c " +
                                        "LEFT JOIN FETCH c.players " +
                                        "LEFT JOIN FETCH c.mayor " +
                                        "WHERE c.mayor = :mayor", City.class)
                        .setParameter("mayor", mayor)
                        .uniqueResultOptional()
        );
    }

    @Override
    public List<City> findByProvince(Province province) {
        return db.query(session ->
                session.createQuery("FROM City WHERE province = :province", City.class)
                        .setParameter("province", province)
                        .list()
        );
    }

    @Override
    public List<City> findByMayor(GamePlayer mayor) {
        return db.query(session ->
                session.createQuery("FROM City WHERE mayor = :mayor", City.class)
                        .setParameter("mayor", mayor)
                        .list()
        );
    }

    @Override
    public List<City> findWithoutState() {
        return db.query(session ->
                session.createQuery("FROM City WHERE state IS NULL", City.class)
                        .list()
        );
    }

    @Override
    public void delete(Long id) {
        db.execute(session -> {
            City city = session.get(City.class, id);
            if (city != null) session.remove(city);
            return null;
        });
    }

    @Override
    public boolean existsByName(String name) {
        return db.query(session -> {
            Long count = session.createQuery(
                            "SELECT COUNT(c) FROM City c WHERE LOWER(c.name) = LOWER(:name)", Long.class)
                    .setParameter("name", name)
                    .uniqueResult();

            return count != null && count > 0;
        });
    }

    @Override
    public long count() {
        return db.query(session -> {
            Long count = session.createQuery("SELECT COUNT(c) FROM City c", Long.class)
                    .uniqueResult();
            return count != null ? count : 0;
        });
    }
}