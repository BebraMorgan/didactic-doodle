package ru.calvian.totalcraft.service;

import ru.calvian.totalcraft.lib.repository.CityRepository;
import ru.calvian.totalcraft.lib.repository.GamePlayerRepository;
import ru.calvian.totalcraft.lib.repository.ProvinceRepository;
import ru.calvian.totalcraft.lib.repository.StateRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;
import org.locationtech.jts.geom.Point;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

public class CityService {

    private final CityRepository cityRepository;
    private final GamePlayerRepository playerRepository;
    private final StateRepository stateRepository;
    private final ProvinceRepository provinceRepository;

    public CityService(CityRepository cityRepository,
                       GamePlayerRepository playerRepository,
                       StateRepository stateRepository,
                       ProvinceRepository provinceRepository) {
        this.cityRepository = cityRepository;
        this.playerRepository = playerRepository;
        this.stateRepository = stateRepository;
        this.provinceRepository = provinceRepository;
    }

    /**
     * Создает новый город и назначает основателя мэром.
     *
     * @param name     название города
     * @param founder  основатель (будет назначен мэром и добавлен в жители)
     * @param location координаты создания города (JTS Point)
     * @return созданный город
     * @throws IllegalArgumentException если название занято, координаты вне провинций или основатель null
     * @throws IllegalStateException    если основатель уже мэр или провинция уже занята
     */
    public City createCity(String name, GamePlayer founder, Point location) {
        if (founder == null) {
            throw new IllegalArgumentException("Основатель не может быть null");
        }

        if (cityRepository.existsByName(name)) {
            throw new IllegalArgumentException("Город с названием '" + name + "' уже существует");
        }

        if (getCityWherePlayerIsMayor(founder).isPresent()) {
            throw new IllegalStateException("Игрок уже является мэром другого города");
        }

        Optional<Province> provinceOpt = provinceRepository.findByLocation(location);
        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Указанные координаты находятся вне границ известных провинций");
        }

        Province province = provinceOpt.get();

        if (province.getCity() != null) {
            throw new IllegalStateException("В этой провинции уже существует город");
        }

        City city = new City(name);
        city.setMayor(founder);

        if (founder.getCity() != null) {
            City oldCity = founder.getCity();
            oldCity.removePlayer(founder);
            cityRepository.save(oldCity);
        }

        city.addPlayer(founder);

        city.setProvince(province);
        province.setCity(city);

        return cityRepository.save(city);
    }

    /**
     * Передает права мэра другому игроку.
     * Новый мэр обязательно должен быть жителем города.
     *
     * @param cityId   ID города
     * @param newMayor новый мэр
     * @throws IllegalArgumentException если город не найден, новый мэр не является жителем
     * @throws IllegalStateException    если игрок уже является текущим мэром
     */
    public void transferMayorship(Long cityId, GamePlayer newMayor) {
        Optional<City> cityOpt = cityRepository.findById(cityId);
        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        City city = cityOpt.get();

        if (!city.getPlayers().contains(newMayor)) {
            throw new IllegalArgumentException("Игрок не является жителем города");
        }

        if (city.getMayor() != null && city.getMayor().getUuid().equals(newMayor.getUuid())) {
            throw new IllegalStateException("Игрок уже является мэром этого города");
        }

        city.setMayor(newMayor);
        cityRepository.save(city);
    }

    /**
     * Проверяет, является ли игрок мэром указанного города.
     */
    public boolean isMayor(Long cityId, GamePlayer player) {
        return cityRepository.findById(cityId)
                .map(city -> city.getMayor() != null &&
                        city.getMayor().getUuid().equals(player.getUuid()))
                .orElse(false);
    }

    /**
     * Получает город, которым управляет игрок (если он мэр).
     * Возвращает первый найденный город (обычно игрок может быть мэром только одного города).
     */
    public Optional<City> getCityWherePlayerIsMayor(GamePlayer player) {
        List<City> cities = cityRepository.findByMayor(player);
        return cities.isEmpty() ? Optional.empty() : Optional.of(cities.get(0));
    }

    /**
     * Находит город по ID.
     */
    public Optional<City> getCity(Long id) {
        return cityRepository.findById(id);
    }

    /**
     * Находит город по названию (без учета регистра).
     */
    public Optional<City> getCityByName(String name) {
        return cityRepository.findByName(name);
    }

    /**
     * Возвращает все города.
     */
    public List<City> getAllCities() {
        return cityRepository.findAll();
    }

    /**
     * Возвращает все города указанного государства.
     */
    public List<City> getCitiesByState(Long stateId) {
        return stateRepository.findById(stateId)
                .map(cityRepository::findByState)
                .orElse(List.of());
    }

    /**
     * Возвращает всех игроков города.
     */
    public List<GamePlayer> getCityPlayers(Long cityId) {
        return cityRepository.findById(cityId)
                .map(playerRepository::findByCity)
                .orElse(List.of());
    }



    /**
     * Присоединяет город к государству.
     *
     * @param cityId  ID города
     * @param stateId ID государства
     * @throws IllegalArgumentException если город или государство не найдены
     * @throws IllegalStateException    если город уже входит в это государство
     */
    public void joinState(Long cityId, Long stateId) {
        Optional<City> cityOpt = cityRepository.findById(cityId);
        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        City city = cityOpt.get();
        State state = stateOpt.get();

        if (city.getState() != null && city.getState().getId().equals(stateId)) {
            throw new IllegalStateException("Город уже входит в это государство");
        }

        if (city.getState() != null) {
            State oldState = city.getState();
            oldState.removeCity(city);
            stateRepository.save(oldState);
        }

        city.setState(state);
        state.addCity(city);
        cityRepository.save(city);
    }

    /**
     * Отсоединяет город от государства.
     *
     * @param cityId ID города
     * @throws IllegalArgumentException если город не найден
     * @throws IllegalStateException    если город не входит в государство
     */
    public void leaveState(Long cityId) {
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

        city.setState(null);
        cityRepository.save(city);
    }

    /**
     * Находит город по названию с загруженной коллекцией игроков.
     * Используется для случаев, когда нужно сразу получить информацию об игроках.
     */
    public Optional<City> getCityByNameWithPlayers(String name) {
        return cityRepository.findByNameWithPlayers(name);
    }

    /**
     * Находит город по ID со всеми связями (игроки, мэр, государство, провинция).
     * Используется для детального отображения информации о городе.
     */
    public Optional<City> getCityWithAllRelations(Long id) {
        return cityRepository.findByIdWithAllRelations(id);
    }

    public Optional<City> getCityWherePlayerIsMayorWithPlayers(GamePlayer player) {
        if (player == null) return Optional.empty();
        return cityRepository.findByMayorWithPlayers(player);
    }

    /**
     * Назначает провинцию городу.
     *
     * @param cityId     ID города
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если город или провинция не найдены
     * @throws IllegalStateException    если провинция уже назначена этому городу
     */
    public void setProvince(Long cityId, Long provinceId) {
        Optional<City> cityOpt = cityRepository.findById(cityId);
        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        City city = cityOpt.get();
        Province province = provinceOpt.get();

        // Если провинция уже назначена этому городу
        if (city.getProvince() != null && city.getProvince().getId().equals(provinceId)) {
            throw new IllegalStateException("Провинция уже назначена этому городу");
        }

        city.setProvince(province);
        province.setCity(city);
        cityRepository.save(city);
    }

    /**
     * Удаляет город.
     * Все игроки города будут выведены из него (ссылка обнулится).
     *
     * @param cityId ID города
     * @throws IllegalArgumentException если город не найден
     * @throws IllegalStateException    если город входит в государство
     */
    public void deleteCity(Long cityId) {
        if (cityId == null) {
            throw new IllegalArgumentException("ID города не может быть null");
        }

        Optional<City> cityOpt = cityRepository.findByIdWithAllRelations(cityId);

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        City city = cityOpt.get();

        if (city.getState() != null) {
            throw new IllegalStateException("Нельзя удалить город, входящий в государство");
        }

        for (GamePlayer player : new HashSet<>(city.getPlayers())) {
            player.setCity(null);
            playerRepository.save(player);
        }

        if (city.getMayor() != null) {
            city.setMayor(null);
        }

        cityRepository.delete(cityId);
    }
    /**
     * Переименовывает город.
     *
     * @param cityId  ID города
     * @param newName новое название
     * @throws IllegalArgumentException если город не найден или название уже занято
     */
    public void renameCity(Long cityId, String newName) {
        if (cityRepository.existsByName(newName)) {
            throw new IllegalArgumentException("Город с названием '" + newName + "' уже существует");
        }

        Optional<City> cityOpt = cityRepository.findById(cityId);

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        City city = cityOpt.get();
        city.setName(newName);
        cityRepository.save(city);
    }

    /**
     * Проверяет, существует ли город с таким названием.
     */
    public boolean cityExists(String name) {
        return cityRepository.existsByName(name);
    }

    /**
     * Возвращает количество городов.
     */
    public long getCitiesCount() {
        return cityRepository.count();
    }
}