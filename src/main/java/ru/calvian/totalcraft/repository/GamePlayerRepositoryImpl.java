package ru.calvian.totalcraft.repository;

import org.hibernate.SessionFactory;
import ru.calvian.totalcraft.lib.repository.AbstractRepository;
import ru.calvian.totalcraft.lib.repository.GamePlayerRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class GamePlayerRepositoryImpl extends AbstractRepository implements GamePlayerRepository {

    public GamePlayerRepositoryImpl(SessionFactory sessionFactory) {
        super(sessionFactory);
    }

    @Override
    public void save(GamePlayer player) {
        db.execute(session -> session.merge(player));
    }

    @Override
    public Optional<GamePlayer> findByUuid(UUID uuid) {
        return db.query(session ->
                Optional.ofNullable(session.get(GamePlayer.class, uuid))
        );
    }

    @Override
    public Optional<GamePlayer> findByName(String name) {
        return db.query(session ->
                session.createQuery(
                                "FROM GamePlayer WHERE LOWER(name) = LOWER(:name)", GamePlayer.class)
                        .setParameter("name", name)
                        .uniqueResultOptional()
        );
    }

    @Override
    public List<GamePlayer> findAll() {
        return db.query(session ->
                session.createQuery("FROM GamePlayer", GamePlayer.class).list()
        );
    }

    @Override
    public List<GamePlayer> findByCity(City city) {
        return db.query(session ->
                session.createQuery("FROM GamePlayer WHERE city = :city", GamePlayer.class)
                        .setParameter("city", city)
                        .list()
        );
    }

    @Override
    public List<GamePlayer> findWithoutCity() {
        return db.query(session ->
                session.createQuery("FROM GamePlayer WHERE city IS NULL", GamePlayer.class)
                        .list()
        );
    }

    @Override
    public List<GamePlayer> findAllMayors() {
        return db.query(session ->
                session.createQuery(
                                "SELECT DISTINCT c.mayor FROM City c WHERE c.mayor IS NOT NULL",
                                GamePlayer.class)
                        .list()
        );
    }

    @Override
    public List<GamePlayer> findAllLeaders() {
        return db.query(session ->
                session.createQuery(
                                "SELECT DISTINCT s.leader FROM State s WHERE s.leader IS NOT NULL",
                                GamePlayer.class)
                        .list()
        );
    }

    @Override
    public void delete(UUID uuid) {
        db.execute(session -> {
            GamePlayer player = session.get(GamePlayer.class, uuid);
            if (player != null) session.remove(player);
            return null;
        });
    }

    @Override
    public boolean exists(UUID uuid) {
        return db.query(session ->
                session.get(GamePlayer.class, uuid) != null
        );
    }

    @Override
    public long count() {
        return db.query(session -> {
            Long count = session.createQuery("SELECT COUNT(p) FROM GamePlayer p", Long.class)
                    .uniqueResult();
            return count != null ? count : 0;
        });
    }
}