package ru.calvian.totalcraft.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name = "cities")
public class City {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "city", cascade = {CascadeType.PERSIST, CascadeType.MERGE, CascadeType.REMOVE})
    private final Set<GamePlayer> players = new HashSet<>();

    @ManyToOne
    @JoinColumn(name = "state_id")
    private State state;

    @OneToOne
    @JoinColumn(name = "province_id")
    private Province province;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "mayor_id")
    private GamePlayer mayor;

    public City(String name) {
        this.name = name;
    }

    public void addPlayer(GamePlayer player) {
        this.players.add(player);
        player.setCity(this);
    }

    public void removePlayer(GamePlayer player) {
        this.players.remove(player);
        player.setCity(null);
    }

}