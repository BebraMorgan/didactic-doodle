package ru.calvian.totalcraft.service;

import org.locationtech.jts.geom.Point;
import org.locationtech.jts.geom.Polygon;
import ru.calvian.totalcraft.lib.repository.CityRepository;
import ru.calvian.totalcraft.lib.repository.ProvinceRepository;
import ru.calvian.totalcraft.lib.repository.StateRepository;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.List;
import java.util.Optional;

public class ProvinceService {

    private final ProvinceRepository provinceRepository;
    private final StateRepository stateRepository;
    private final CityRepository cityRepository;

    public ProvinceService(ProvinceRepository provinceRepository,
                           StateRepository stateRepository,
                           CityRepository cityRepository) {
        this.provinceRepository = provinceRepository;
        this.stateRepository = stateRepository;
        this.cityRepository = cityRepository;
    }

    /**
     * Создаёт новую провинцию.
     *
     * @param name название провинции
     * @param country название страны (может быть null)
     * @param boundary границы провинции (JTS Polygon)
     * @return созданная провинция
     * @throws IllegalArgumentException если название пустое, границы null или невалидны,
     *                                  или провинция с таким именем уже существует
     */
    public Province createProvince(String name, String country, Polygon boundary) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Название провинции не может быть пустым");
        }

        if (boundary == null) {
            throw new IllegalArgumentException("Границы провинции не могут быть null");
        }

        if (!boundary.isValid()) {
            throw new IllegalArgumentException("Границы провинции невалидны (возможно самопересечение)");
        }

        if (provinceRepository.existsByName(name)) {
            throw new IllegalArgumentException("Провинция с названием '" + name + "' уже существует");
        }

        Province province = new Province(name, country, boundary);
        return provinceRepository.save(province);
    }

    /**
     * Находит провинцию по ID.
     */
    public Optional<Province> getProvince(Long id) {
        if (id == null) return Optional.empty();
        return provinceRepository.findById(id);
    }

    /**
     * Находит провинцию по названию (без учёта регистра).
     */
    public Optional<Province> getProvinceByName(String name) {
        if (name == null || name.isBlank()) return Optional.empty();
        return provinceRepository.findByName(name);
    }

    /**
     * Находит провинцию, в которой находятся указанные координаты.
     *
     * @param location координаты (JTS Point)
     * @return провинция, содержащая точку, или empty если точка вне провинций
     * @throws IllegalArgumentException если location null
     */
    public Optional<Province> getProvinceByLocation(Point location) {
        if (location == null) {
            throw new IllegalArgumentException("Координаты не могут быть null");
        }
        return provinceRepository.findByLocation(location);
    }

    /**
     * Возвращает все провинции.
     */
    public List<Province> getAllProvinces() {
        return provinceRepository.findAll();
    }

    /**
     * Возвращает все провинции указанной страны (без учёта регистра).
     */
    public List<Province> getProvincesByCountry(String country) {
        if (country == null || country.isBlank()) return List.of();
        return provinceRepository.findByCountry(country);
    }
    public List<Province> getAllProvincesWithAllRelations() {
        return provinceRepository.findAllWithAllRelations();
    }
    /**
     * Возвращает все провинции указанного государства.
     */
    public List<Province> getProvincesByState(Long stateId) {
        return stateRepository.findById(stateId)
                .map(provinceRepository::findByState)
                .orElse(List.of());
    }

    /**
     * Возвращает все провинции без государства.
     */
    public List<Province> getProvincesWithoutState() {
        return provinceRepository.findWithoutState();
    }

    /**
     * Возвращает все провинции без города.
     */
    public List<Province> getProvincesWithoutCity() {
        return provinceRepository.findWithoutCity();
    }

    /**
     * Присоединяет провинцию к государству.
     * Корректно синхронизирует обе стороны двусторонней связи.
     *
     * @param provinceId ID провинции
     * @param stateId ID государства
     * @throws IllegalArgumentException если провинция или государство не найдены
     * @throws IllegalStateException если провинция уже входит в это государство
     */
    public void joinState(Long provinceId, Long stateId) {
        if (provinceId == null || stateId == null) {
            throw new IllegalArgumentException("ID провинции и государства не могут быть null");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);
        Optional<State> stateOpt = stateRepository.findById(stateId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        if (stateOpt.isEmpty()) {
            throw new IllegalArgumentException("Государство с ID " + stateId + " не найдено");
        }

        Province province = provinceOpt.get();
        State state = stateOpt.get();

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
     * Отсоединяет провинцию от государства.
     *
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если провинция не найдена
     * @throws IllegalStateException если провинция не входит в государство
     */
    public void leaveState(Long provinceId) {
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

        province.setState(null);
        provinceRepository.save(province);
    }

    /**
     * Назначает город провинции (OneToOne связь).
     * Если у города уже была другая провинция — связь разрывается.
     * Если у провинции уже был другой город — связь также заменяется.
     *
     * @param provinceId ID провинции
     * @param cityId ID города
     * @throws IllegalArgumentException если провинция или город не найдены
     * @throws IllegalStateException если провинция уже связана с этим городом
     */
    public void setCity(Long provinceId, Long cityId) {
        if (provinceId == null || cityId == null) {
            throw new IllegalArgumentException("ID провинции и города не могут быть null");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);
        Optional<City> cityOpt = cityRepository.findById(cityId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        if (cityOpt.isEmpty()) {
            throw new IllegalArgumentException("Город с ID " + cityId + " не найден");
        }

        Province province = provinceOpt.get();
        City city = cityOpt.get();

        if (province.getCity() != null && province.getCity().getId().equals(cityId)) {
            throw new IllegalStateException("Провинция уже связана с этим городом");
        }

        provinceRepository.findByCity(city).ifPresent(existingProvince -> {
            existingProvince.setCity(null);
            provinceRepository.save(existingProvince);
        });

        province.setCity(city);
        city.setProvince(province);

        provinceRepository.save(province);
        cityRepository.save(city);
    }

    /**
     * Удаляет город из провинции.
     *
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если провинция не найдена
     * @throws IllegalStateException если провинция не связана с городом
     */
    public void removeCity(Long provinceId) {
        if (provinceId == null) {
            throw new IllegalArgumentException("ID провинции не может быть null");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        Province province = provinceOpt.get();

        if (province.getCity() == null) {
            throw new IllegalStateException("Провинция не связана с городом");
        }

        City city = province.getCity();

        province.setCity(null);
        city.setProvince(null);

        provinceRepository.save(province);
        cityRepository.save(city);
    }

    /**
     * Находит провинцию, в которой находится город (по объекту City).
     */
    public Optional<Province> getProvinceByCity(City city) {
        if (city == null) return Optional.empty();
        return provinceRepository.findByCity(city);
    }

    /**
     * Находит провинцию, в которой находится город (по ID города).
     * Более эффективный вариант — не загружает сущность City из БД.
     */
    public Optional<Province> getProvinceByCityId(Long cityId) {
        if (cityId == null) return Optional.empty();
        return provinceRepository.findByCityId(cityId);
    }

    /**
     * Переименовывает провинцию.
     *
     * @param provinceId ID провинции
     * @param newName новое название
     * @throws IllegalArgumentException если провинция не найдена или название пустое/занятое
     */
    public void renameProvince(Long provinceId, String newName) {
        if (provinceId == null) {
            throw new IllegalArgumentException("ID провинции не может быть null");
        }

        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("Название провинции не может быть пустым");
        }

        if (provinceRepository.existsByName(newName)) {
            throw new IllegalArgumentException("Провинция с названием '" + newName + "' уже существует");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        Province province = provinceOpt.get();
        province.setName(newName);
        provinceRepository.save(province);
    }

    /**
     * Обновляет границы провинции.
     *
     * @param provinceId ID провинции
     * @param newBoundary новые границы (JTS Polygon)
     * @throws IllegalArgumentException если провинция не найдена или границы null/невалидны
     */
    public void updateBoundary(Long provinceId, Polygon newBoundary) {
        if (provinceId == null) {
            throw new IllegalArgumentException("ID провинции не может быть null");
        }

        if (newBoundary == null) {
            throw new IllegalArgumentException("Границы провинции не могут быть null");
        }

        if (!newBoundary.isValid()) {
            throw new IllegalArgumentException("Границы провинции невалидны (возможно самопересечение)");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        Province province = provinceOpt.get();
        province.setBoundary(newBoundary);
        provinceRepository.save(province);
    }

    /**
     * Удаляет провинцию.
     *
     * @param provinceId ID провинции
     * @throws IllegalArgumentException если провинция не найдена
     * @throws IllegalStateException если провинция входит в государство или связана с городом
     */
    public void deleteProvince(Long provinceId) {
        if (provinceId == null) {
            throw new IllegalArgumentException("ID провинции не может быть null");
        }

        Optional<Province> provinceOpt = provinceRepository.findById(provinceId);

        if (provinceOpt.isEmpty()) {
            throw new IllegalArgumentException("Провинция с ID " + provinceId + " не найдена");
        }

        Province province = provinceOpt.get();

        if (province.getState() != null) {
            throw new IllegalStateException("Нельзя удалить провинцию, входящую в государство. Сначала отсоедините её");
        }

        if (province.getCity() != null) {
            throw new IllegalStateException("Нельзя удалить провинцию, связанную с городом. Сначала удалите город или разорвите связь");
        }

        provinceRepository.delete(provinceId);
    }

    /**
     * Проверяет, существует ли провинция с таким названием.
     */
    public boolean provinceExists(String name) {
        if (name == null || name.isBlank()) return false;
        return provinceRepository.existsByName(name);
    }

    /**
     * Возвращает количество провинций.
     */
    public long getProvincesCount() {
        return provinceRepository.count();
    }
}