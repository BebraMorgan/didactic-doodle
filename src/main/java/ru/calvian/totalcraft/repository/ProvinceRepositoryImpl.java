package ru.calvian.totalcraft.repository;

import org.hibernate.SessionFactory;
import org.locationtech.jts.geom.Point;
import ru.calvian.totalcraft.lib.repository.AbstractRepository;
import ru.calvian.totalcraft.lib.repository.ProvinceRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public class ProvinceRepositoryImpl extends AbstractRepository implements ProvinceRepository {

    public ProvinceRepositoryImpl(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    @Override
    public Province save(Province province) {
        return db.execute(session -> session.merge(province));
    }

    @Override
    public Optional<Province> findById(Long id) {
        return db.query(session ->
                Optional.ofNullable(session.get(Province.class, id))
        );
    }
    @Override
    public List<Province> findAllWithAllRelations() {
        return db.query(session -> {
            List<Province> provinces = session.createQuery(
                    "SELECT DISTINCT p FROM Province p " +
                            "LEFT JOIN FETCH p.state " +
                            "LEFT JOIN FETCH p.city c " +
                            "LEFT JOIN FETCH c.mayor " +
                            "LEFT JOIN FETCH c.state " +
                            "LEFT JOIN FETCH c.players", Province.class
            ).list();

            for (Province province : provinces) {
                if (province.getCity() != null) {
                    City city = province.getCity();
                    if (city.getMayor() != null) {
                        org.hibernate.Hibernate.initialize(city.getMayor());
                    }
                    if (city.getState() != null) {
                        org.hibernate.Hibernate.initialize(city.getState());
                    }
                    org.hibernate.Hibernate.initialize(city.getPlayers());
                }
                if (province.getState() != null) {
                    org.hibernate.Hibernate.initialize(province.getState());
                }
            }

            return provinces;
        });
    }


    @Override
    public Optional<Province> findByName(String name) {
        return db.query(session ->
                session.createQuery(
                                "FROM Province WHERE LOWER(name) = LOWER(:name)", Province.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    @Override
    public List<Province> findAll() {
        return db.query(session ->
                session.createQuery("FROM Province", Province.class).list()
        );
    }

    @Override
    public List<Province> findByCountry(String country) {
        return db.query(session ->
                session.createQuery(
                                "FROM Province WHERE LOWER(country) = LOWER(:country)", Province.class)
                        .setParameter("country", country)
                        .list()
        );
    }

    @Override
    public List<Province> findByState(State state) {
        return db.query(session ->
                session.createQuery("FROM Province WHERE state = :state", Province.class)
                        .setParameter("state", state)
                        .list()
        );
    }

    @Override
    public List<Province> findWithoutState() {
        return db.query(session ->
                session.createQuery("FROM Province WHERE state IS NULL", Province.class)
                        .list()
        );
    }

    @Override
    public List<Province> findWithoutCity() {
        return db.query(session ->
                session.createQuery("FROM Province WHERE city IS NULL", Province.class)
                        .list()
        );
    }

    @Override
    public Optional<Province> findByCity(City city) {
        return db.query(session ->
                session.createQuery("FROM Province WHERE city = :city", Province.class)
                        .setParameter("city", city)
                        .uniqueResultOptional()
        );
    }

    @Override
    public Optional<Province> findByCityId(Long cityId) {
        return db.query(session ->
                session.createQuery("FROM Province WHERE city.id = :cityId", Province.class)
                        .setParameter("cityId", cityId)
                        .uniqueResultOptional()
        );
    }

    @Override
    public void delete(Long id) {
        db.execute(session -> {
            Province province = session.get(Province.class, id);
            if (province != null) session.remove(province);
            return null;
        });
    }

    @Override
    public Optional<Province> findByLocation(Point point) {
        return db.query(session ->
                session.createQuery(
                                "SELECT p FROM Province p WHERE ST_Contains(p.boundary, :point) = true",
                                Province.class)
                        .setParameter("point", point)
                        .uniqueResultOptional()
        );
    }

    @Override
    public boolean existsByName(String name) {
        return db.query(session -> {
            Long count = session.createQuery(
                            "SELECT COUNT(p) FROM Province p WHERE LOWER(p.name) = LOWER(:name)", Long.class)
                    .setParameter("name", name)
                    .uniqueResult();

            return count != null && count > 0;
        });
    }

    @Override
    public long count() {
        return db.query(session -> {
            Long count = session.createQuery("SELECT COUNT(p) FROM Province p", Long.class)
                    .uniqueResult();
            return count != null ? count : 0;
        });
    }
}