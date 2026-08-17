package ru.calvian.totalcraft.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Getter
@Setter
@NoArgsConstructor
@ToString(exclude = {"cities", "provinces", "leader"})
@Table(name = "states")
public class State {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @OneToMany(mappedBy = "state",  cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<City> cities = new HashSet<>();

    @OneToMany(mappedBy = "state",  cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private Set<Province> provinces = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "leader_id")
    private GamePlayer leader;

    public State(String name) {
        this.name = name;
    }

    public State(String name, GamePlayer leader) {
        this.name = name;
        this.leader = leader;
    }

    public void addCity(City city) {
        this.cities.add(city);
        city.setState(this);
    }

    public void removeCity(City city) {
        this.cities.remove(city);
        city.setState(null);
    }

    public void addProvince(Province province) {
        this.provinces.add(province);
        province.setState(this);
    }

    public void removeProvince(Province province) {
        this.provinces.remove(province);
        province.setState(null);
    }

}