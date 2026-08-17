package ru.calvian.totalcraft.utils;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.jetbrains.annotations.NotNull;
import ru.calvian.totalcraft.model.City;
import ru.calvian.totalcraft.model.GamePlayer;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.model.State;

import java.util.Properties;

public class HibernateUtil {

    private static SessionFactory sessionFactory;

    public static void init() {

        Properties settings = getProperties();

        StandardServiceRegistry registry = new StandardServiceRegistryBuilder()
                .applySettings(settings)
                .build();

        sessionFactory = new MetadataSources(registry)
                .addAnnotatedClass(Province.class)
                .addAnnotatedClass(State.class)
                .addAnnotatedClass(City.class)
                .addAnnotatedClass(GamePlayer.class)
                .buildMetadata()
                .buildSessionFactory();
    }

    private static @NotNull Properties getProperties() {
        Properties settings = new Properties();

        settings.put("hibernate.connection.driver_class", "org.postgresql.Driver");
        settings.put("hibernate.connection.url", "jdbc:postgresql://localhost:5432/totalcraft");
        settings.put("hibernate.connection.username", "postgres");
        settings.put("hibernate.connection.password", "123");

        settings.put("hibernate.dialect",
                "org.hibernate.dialect.PostgreSQLDialect");
        settings.put("hibernate.hbm2ddl.auto", "update");
        settings.put("hibernate.show_sql", "false");
        return settings;
    }

    public static SessionFactory getSessionFactory() {
        return sessionFactory;
    }
}