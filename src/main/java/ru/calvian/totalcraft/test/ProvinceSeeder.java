package ru.calvian.totalcraft.test;

import org.hibernate.Session;
import ru.calvian.totalcraft.model.Province;
import ru.calvian.totalcraft.utils.GeometryUtil;
import ru.calvian.totalcraft.utils.HibernateUtil;

public class ProvinceSeeder {

    public static void create() {
        Session session = HibernateUtil.getSessionFactory().openSession();
        session.beginTransaction();

        // Province_1 (Face 1)
        Province p1 = new Province(
                "Province_1",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {9, -211},
                        {37, -196},
                        {55, -132},
                        {-3, -163},
                        {9, -211}
                })
        );

        // Province_2 (Face 2)
        Province p2 = new Province(
                "Province_2",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {9, -211},
                        {-3, -163},
                        {-49, -143},
                        {-89, -147},
                        {-54, -192},
                        {-13, -202},
                        {9, -211}
                })
        );

        // Province_3 (Face 3)
        Province p3 = new Province(
                "Province_3",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {89, -197},
                        {114, -161},
                        {135, -129},
                        {55, -132},
                        {37, -196},
                        {89, -197}
                })
        );

        // Province_4 (Face 4)
        Province p4 = new Province(
                "Province_4",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-3, -163},
                        {55, -132},
                        {16, -90},
                        {-40, -98},
                        {-76, -109},
                        {-49, -143},
                        {-3, -163}
                })
        );

        // Province_5 (Face 5)
        Province p5 = new Province(
                "Province_5",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {55, -132},
                        {135, -129},
                        {104, -100},
                        {74, -83},
                        {16, -90},
                        {55, -132}
                })
        );

        // Province_6 (Face 6)
        Province p6 = new Province(
                "Province_6",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-158, -116},
                        {-76, -109},
                        {-78, -69},
                        {-97, -21},
                        {-151, -19},
                        {-181, -34},
                        {-184, -85},
                        {-158, -116}
                })
        );

        // Province_7 (Face 7)
        Province p7 = new Province(
                "Province_7",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-76, -109},
                        {-40, -98},
                        {-34, -26},
                        {-64, 26},
                        {-110, 43},
                        {-138, 48},
                        {-163, 43},
                        {-133, 19.15},
                        {-124, -5},
                        {-97, -21},
                        {-78, -69},
                        {-76, -109}
                })
        );

        // Province_8 (Face 8)
        Province p8 = new Province(
                "Province_8",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-40, -98},
                        {16, -90},
                        {35.84, -25.16},
                        {-34, -26},
                        {-40, -98}
                })
        );

        // Province_9 (Face 9)
        Province p9 = new Province(
                "Province_9",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {16, -90},
                        {74, -83},
                        {85, -33},
                        {35.84, -25.16},
                        {16, -90}
                })
        );

        // Province_10 (Face 10)
        Province p10 = new Province(
                "Province_10",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {85, -33},
                        {95, 9},
                        {81, 42},
                        {35, 12.15},
                        {35.84, -25.16},
                        {85, -33}
                })
        );

        // Province_11 (Face 11)
        Province p11 = new Province(
                "Province_11",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-34, -26},
                        {35.84, -25.16},
                        {35, 12.15},
                        {-4, 39},
                        {-64, 26},
                        {-34, -26}
                })
        );

        // Province_12 (Face 12)
        Province p12 = new Province(
                "Province_12",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {35, 12.15},
                        {81, 42},
                        {71, 76},
                        {6, 83},
                        {-4, 39},
                        {35, 12.15}
                })
        );

        // Province_13 (Face 13)
        Province p13 = new Province(
                "Province_13",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-64, 26},
                        {-4, 39},
                        {6, 83},
                        {-39, 110},
                        {-71, 73},
                        {-110, 43},
                        {-64, 26}
                })
        );

        // Province_14 (Face 14)
        Province p14 = new Province(
                "Province_14",
                "TC",
                GeometryUtil.polygon(new double[][]{
                        {-163, 43},
                        {-138, 48},
                        {-110, 43},
                        {-71, 73},
                        {-39, 110},
                        {-94, 133},
                        {-155, 141},
                        {-132, 119},
                        {-175, 129},
                        {-142, 105},
                        {-194, 107},
                        {-155, 83},
                        {-202, 81},
                        {-163, 43}
                })
        );

        session.persist(p1);
        session.persist(p2);
        session.persist(p3);
        session.persist(p4);
        session.persist(p5);
        session.persist(p6);
        session.persist(p7);
        session.persist(p8);
        session.persist(p9);
        session.persist(p10);
        session.persist(p11);
        session.persist(p12);
        session.persist(p13);
        session.persist(p14);

        session.getTransaction().commit();
        session.close();
    }
}
