package ru.calvian.totalcraft.service;

import ru.calvian.totalcraft.lib.repository.CityRepository;
import ru.calvian.totalcraft.lib.repository.ProvinceRepository;
import ru.calvian.totalcraft.lib.repository.StateRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public class StateService {

    private final StateRepository stateRepository;
    private final CityRepository cityRepository;
    private final ProvinceRepository provinceRepository;

    public StateService(StateRepository stateRepository,
                        CityRepository cityRepository,
                        ProvinceRepository provinceRepository) {
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
        this.provinceRepository = provinceRepository;
    }

    /**
     * Создает новое государство.
     *
     * @param name название государства
     * @return созданное государство
     * @throws IllegalArgumentException если название пустое или государство с таким именем уже существует
     */
    public State createState(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название государства не может быть пустым");
        }

        if (stateRepository.existsByName(name)) {
            throw new IllegalArgumentException("Государство с названием '" + name + "' уже существует");
        }

        State state = new State(name);
        return stateRepository.save(state);
    }

    /**
     * Находит государство по ID.
     */
    public Optional<State> getState(Long id) {
        if (id == null) return Optional.empty();
        return stateRepository.findById(id);
    }

    /**
     * Находит государство по названию.
     */
    public Optional<State> getStateByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return stateRepository.findByName(name);
    }

    /**
     * Находит государство, которым управляет игрок (если он лидер).
     */
    public Optional<State> getStateByLeader(GamePlayer leader) {
        if (leader == null) return Optional.empty();
        return stateRepository.findByLeader(leader);
    }

    /**
     * Возвращает все государства.
     */
    public List<State> getAllStates() {
        return stateRepository.findAll();
    }

    /**
     * Добавляет город в государство.
     * Если город уже в другом государстве, он будет автоматически перемещен.
     *
     * @param stateId ID государства
     * @param cityId ID города
     * @throws IllegalArgumentException если государство или город не найдены
     * @throws IllegalStateException если город уже входит в это государство
     */
    public void addCityToState(Long stateId, Long cityId) {
        if (stateId == null || cityId == null) {
            throw new IllegalArgumentException("ID государства и города не могут быть null");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);
        Optional<City> cityOpt = cityRepository.findById(cityId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        State state = stateOpt.get();
        City city = cityOpt.get();

        if (city.getState() != null && city.getState().getId().equals(stateId)) {
            throw new IllegalStateException("Город уже входит в это государство");
        }

        if (city.getState() != null) {
            State oldState = city.getState();
            oldState.removeCity(city);
            stateRepository.save(oldState);
        }

        state.addCity(city);
        cityRepository.save(city);
    }

    /**
     * Удаляет город из государства.
     *
     * @param cityId ID города
     * @throws IllegalArgumentException если город не найден
     * @throws IllegalStateException если город не входит в государство
     */
    public void removeCityFromState(Long cityId) {
        if (cityId == null) {
            throw new IllegalArgumentException("ID города не может быть null");
        }

        Optional<City> cityOpt = cityRepository.findById(cityId);

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        City city = cityOpt.get();

        if (city.getState() == null) {
            throw new IllegalStateException("Город не входит в государство");
        }

        State state = city.getState();
        state.removeCity(city);
        stateRepository.save(state);
    }

    /**
     * Добавляет провинцию в государство.
     * Если провинция уже в другом государстве, она будет автоматически перемещена.
     *
     * @param stateId ID государства
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если государство или провинция не найдены
     * @throws IllegalStateException если провинция уже входит в это государство
     */
    public void addProvinceToState(Long stateId, Long provinceId) {
        if (stateId == null || provinceId == null) {
            throw new IllegalArgumentException("ID государства и провинции не могут быть null");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);
        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        State state = stateOpt.get();
        Province province = provinceOpt.get();

        if (province.getState() != null && province.getState().getId().equals(stateId)) {
            throw new IllegalStateException("Провинция уже входит в это государство");
        }

        if (province.getState() != null) {
            State oldState = province.getState();
            oldState.removeProvince(province);
            stateRepository.save(oldState);
        }

        state.addProvince(province);
        provinceRepository.save(province);
    }

    /**
     * Удаляет провинцию из государства.
     *
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если провинция не найдена
     * @throws IllegalStateException если провинция не входит в государство
     */
    public void removeProvinceFromState(Long provinceId) {
        if (provinceId == null) {
            throw new IllegalArgumentException("ID провинции не может быть null");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        Province province = provinceOpt.get();

        if (province.getState() == null) {
            throw new IllegalStateException("Провинция не входит в государство");
        }

        State state = province.getState();
        state.removeProvince(province);
        stateRepository.save(state);
    }

    /**
     * Назначает лидера государства.
     *
     * @param stateId ID государства
     * @param leader игрок, который станет лидером
     * @throws IllegalArgumentException если государство не найдено или лидер null
     * @throws IllegalStateException если игрок уже является лидером другого государства
     */
    public void setLeader(Long stateId, GamePlayer leader) {
        if (stateId == null) {
            throw new IllegalArgumentException("ID государства не может быть null");
        }

        if (leader == null) {
            throw new IllegalArgumentException("Лидер не может быть null");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        Optional<State> existingState = stateRepository.findByLeader(leader);
        if (existingState.isPresent() && !existingState.get().getId().equals(stateId)) {
            throw new IllegalStateException("Игрок уже является лидером другого государства");
        }

        State state = stateOpt.get();
        state.setLeader(leader);
        stateRepository.save(state);
    }

    /**
     * Убирает лидера государства.
     *
     * @param stateId ID государства
     * @throws IllegalArgumentException если государство не найдено
     * @throws IllegalStateException если у государства нет лидера
     */
    public void removeLeader(Long stateId) {
        if (stateId == null) {
            throw new IllegalArgumentException("ID государства не может быть null");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        State state = stateOpt.get();

        if (state.getLeader() == null) {
            throw new IllegalStateException("У государства нет лидера");
        }

        state.setLeader(null);
        stateRepository.save(state);
    }

    /**
     * Возвращает все города государства.
     */
    public List<City> getStateCities(Long stateId) {
        return stateRepository.findById(stateId)
                .map(cityRepository::findByState)
                .orElse(List.of());
    }

    /**
     * Возвращает все провинции государства.
     */
    public List<Province> getStateProvinces(Long stateId) {
        return stateRepository.findById(stateId)
                .map(provinceRepository::findByState)
                .orElse(List.of());
    }

    /**
     * Переименовывает государство.
     *
     * @param stateId ID государства
     * @param newName новое название
     * @throws IllegalArgumentException если государство не найдено или название пустое/занятое
     */
    public void renameState(Long stateId, String newName) {
        if (stateId == null) {
            throw new IllegalArgumentException("ID государства не может быть null");
        }

        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Название государства не может быть пустым");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        State state = stateOpt.get();

        if (state.getName().equalsIgnoreCase(newName)) {
            return;
        }

        if (stateRepository.existsByName(newName)) {
            throw new IllegalArgumentException("Государство с названием '" + newName + "' уже существует");
        }

        state.setName(newName);
        stateRepository.save(state);
    }

    /**
     * Удаляет государство.
     * Все города и провинции останутся в БД, но их ссылка на государство будет обнулена.
     *
     * @param stateId ID государства
     * @throws IllegalArgumentException если государство не найдено
     */
    public void deleteState(Long stateId) {
        if (stateId == null) {
            throw new IllegalArgumentException("ID государства не может быть null");
        }

        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        stateRepository.delete(stateId);
    }

    /**
     * Проверяет, существует ли государство с таким названием.
     */
    public boolean stateExists(String name) {
        if (name == null || name.isBlank()) return false;
        return stateRepository.existsByName(name);
    }

    /**
     * Возвращает количество государств.
     */
    public long getStatesCount() {
        return stateRepository.count();
    }
}