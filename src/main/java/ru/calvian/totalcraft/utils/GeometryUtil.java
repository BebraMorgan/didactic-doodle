package ru.calvian.totalcraft.utils;

import lombok.Getter;
import org.locationtech.jts.geom.*;

/**
 * Утилитный класс для работы с геометрическими объектами JTS.
 * Все координаты используют SRID 4326 (WGS 84).
 * <p>
 * ВАЖНО: Порядок координат - [X, Y], то есть [долгота, широта].
 * Например, для Москвы: [37.61, 55.75]
 */
public class GeometryUtil {

    /**
     * -- GETTER --
     *  Возвращает GeometryFactory для создания других геометрических объектов.
     */
    @Getter
    private static final GeometryFactory factory =
            new GeometryFactory(new PrecisionModel(), 4326);

    /**
     * Создает полигон из массива координат.
     * Полигон автоматически замыкается (первая точка добавляется в конец).
     *
     * @param points массив координат в формате [x, y] (долгота, широта).
     *               Минимум 3 точки для создания валидного полигона.
     * @return валидный полигон
     * @throws IllegalArgumentException если points null, содержит менее 3 точек,
     *                                  или координаты некорректны
     * @throws IllegalStateException если созданный полигон невалиден (самопересечение)
     */
    public static Polygon polygon(double[][] points) {
        if (points == null) {
            throw new IllegalArgumentException("Массив координат не может быть null");
        }

        if (points.length < 3) {
            throw new IllegalArgumentException(
                    "Для создания полигона необходимо минимум 3 точки, получено: " + points.length
            );
        }

        Coordinate[] coords = new Coordinate[points.length + 1];

        for (int i = 0; i < points.length; i++) {
            if (points[i] == null || points[i].length < 2) {
                throw new IllegalArgumentException(
                        "Координата на позиции " + i + " некорректна. Ожидается [x, y]"
                );
            }

            double x = points[i][0];
            double y = points[i][1];

            // Валидация диапазона координат для WGS 84
            if (x < -180 || x > 180 || y < -90 || y > 90) {
                throw new IllegalArgumentException(
                        "Координаты на позиции " + i + " вне диапазона WGS 84: [" + x + ", " + y + "]"
                );
            }

            coords[i] = new Coordinate(x, y);
        }

        // Замыкаем полигон
        coords[points.length] = coords[0];

        LinearRing ring = factory.createLinearRing(coords);
        Polygon polygon = factory.createPolygon(ring);

        // Проверяем валидность полигона
        if (!polygon.isValid()) {
            throw new IllegalStateException(
                    "Созданный полигон невалиден (возможно самопересечение). " +
                            "Проверьте порядок и расположение точек."
            );
        }

        return polygon;
    }

    /**
     * Создает точку по координатам.
     *
     * @param x долгота (X)
     * @param y широта (Y)
     * @return точка
     * @throws IllegalArgumentException если координаты вне диапазона WGS 84
     */
    public static Point point(double x, double y) {
        if (x < -180 || x > 180 || y < -90 || y > 90) {
            throw new IllegalArgumentException(
                    "Координаты вне диапазона WGS 84: [" + x + ", " + y + "]"
            );
        }
        return factory.createPoint(new Coordinate(x, y));
    }

    /**
     * Создает линию из массива координат.
     *
     * @param points массив координат в формате [x, y]. Минимум 2 точки.
     * @return линия
     * @throws IllegalArgumentException если points null или содержит менее 2 точек
     */
    public static LineString lineString(double[][] points) {
        if (points == null || points.length < 2) {
            throw new IllegalArgumentException(
                    "Для создания линии необходимо минимум 2 точки"
            );
        }

        Coordinate[] coords = new Coordinate[points.length];
        for (int i = 0; i < points.length; i++) {
            if (points[i] == null || points[i].length < 2) {
                throw new IllegalArgumentException(
                        "Координата на позиции " + i + " некорректна"
                );
            }
            coords[i] = new Coordinate(points[i][0], points[i][1]);
        }

        return factory.createLineString(coords);
    }

    /**
     * Создает полигон с отверстиями (например, озеро внутри территории).
     *
     * @param outerBoundary внешняя граница (массив координат)
     * @param holes массив отверстий (каждое отверстие - массив координат)
     * @return полигон с отверстиями
     */
    public static Polygon polygonWithHoles(double[][] outerBoundary, double[][][] holes) {
        if (outerBoundary == null || outerBoundary.length < 3) {
            throw new IllegalArgumentException("Внешняя граница должна содержать минимум 3 точки");
        }

        // Создаем внешнюю границу
        Coordinate[] outerCoords = createCoordinates(outerBoundary);
        LinearRing outerRing = factory.createLinearRing(outerCoords);

        // Создаем отверстия
        LinearRing[] holeRings = null;
        if (holes != null && holes.length > 0) {
            holeRings = new LinearRing[holes.length];
            for (int i = 0; i < holes.length; i++) {
                if (holes[i] == null || holes[i].length < 3) {
                    throw new IllegalArgumentException(
                            "Отверстие на позиции " + i + " должно содержать минимум 3 точки"
                    );
                }
                Coordinate[] holeCoords = createCoordinates(holes[i]);
                holeRings[i] = factory.createLinearRing(holeCoords);
            }
        }

        Polygon polygon = factory.createPolygon(outerRing, holeRings);

        if (!polygon.isValid()) {
            throw new IllegalStateException("Созданный полигон с отверстиями невалиден");
        }

        return polygon;
    }

    /**
     * Вспомогательный метод для создания массива Coordinate с замыканием.
     */
    private static Coordinate[] createCoordinates(double[][] points) {
        Coordinate[] coords = new Coordinate[points.length + 1];
        for (int i = 0; i < points.length; i++) {
            if (points[i] == null || points[i].length < 2) {
                throw new IllegalArgumentException("Некорректная координата на позиции " + i);
            }
            coords[i] = new Coordinate(points[i][0], points[i][1]);
        }
        coords[points.length] = coords[0]; // Замыкаем
        return coords;
    }

}