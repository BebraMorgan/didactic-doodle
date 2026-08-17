package ru.calvian.totalcraft.lib.repository;

import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public interface StateRepository {

    State save(State state);

    Optional<State> findById(Long id);

    Optional<State> findByName(String name);

    List<State> findAll();

    Optional<State> findByLeader(GamePlayer leader);

    void delete(Long id);

    boolean existsByName(String name);

    long count();
}