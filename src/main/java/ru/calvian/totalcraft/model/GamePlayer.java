package ru.calvian.totalcraft.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "players")
public class GamePlayer {

    @Id
    @Column(nullable = false, updatable = false)
    private UUID uuid;

    private String name;

    @ManyToOne
    @JoinColumn(name = "city_id")
    private City city;

    public GamePlayer(UUID uuid, String name) {
        this.uuid = uuid;
        this.name = name;
    }

}