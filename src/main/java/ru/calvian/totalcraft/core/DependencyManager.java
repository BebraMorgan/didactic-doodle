package ru.calvian.totalcraft.core;

import lombok.Getter;
import org.hibernate.SessionFactory;
import ru.calvian.totalcraft.lib.repository.*;
import ru.calvian.totalcraft.repository.*;
import ru.calvian.totalcraft.service.*;
import ru.calvian.totalcraft.utils.HibernateUtil;

@Getter
public class DependencyManager {

    private final SessionFactory sessionFactory;

    // Репозитории
    private final ProvinceRepository provinceRepository;
    private final CityRepository cityRepository;
    private final StateRepository stateRepository;
    private final GamePlayerRepository gamePlayerRepository;

    // Сервисы
    private final ProvinceService provinceService;
    private final CityService cityService;
    private final StateService stateService;
    private final GamePlayerService gamePlayerService;

    public DependencyManager() {
        this.sessionFactory = HibernateUtil.getSessionFactory();

        // 1. Инициализация репозиториев
        this.provinceRepository = new ProvinceRepositoryImpl(sessionFactory);
        this.cityRepository = new CityRepositoryImpl(sessionFactory);
        this.stateRepository = new StateRepositoryImpl(sessionFactory);
        this.gamePlayerRepository = new GamePlayerRepositoryImpl(sessionFactory);

        // 2. Инициализация сервисов (внедрение зависимостей)
        this.provinceService = new ProvinceService(provinceRepository, stateRepository, cityRepository);
        this.cityService = new CityService(cityRepository, gamePlayerRepository, stateRepository, provinceRepository);
        this.stateService = new StateService(stateRepository, cityRepository, provinceRepository);
        this.gamePlayerService = new GamePlayerService(gamePlayerRepository, cityRepository, stateRepository);
    }


    public void shutdown() {
        if (sessionFactory != null && !sessionFactory.isClosed()) {
            sessionFactory.close();
        }
    }
}