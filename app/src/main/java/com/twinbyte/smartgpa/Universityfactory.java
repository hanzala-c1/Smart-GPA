package com.twinbyte.smartgpa;

public class Universityfactory {

    private static final double[][] COMSATS_SCALE = {
            {85, 100, 3.67, 4.00},
            {80, 84.99, 3.34, 3.66},
            {75, 79.99, 3.01, 3.33},
            {71, 74.99, 2.67, 3.00},
            {68, 70.99, 2.34, 2.66},
            {64, 67.99, 2.01, 2.33},
            {61, 63.99, 1.67, 2.00},
            {58, 60.99, 1.31, 1.66},
            {54, 57.99, 1.01, 1.30},
            {50, 53.99, 0.10, 1.00},
            {0, 49.99, 0.00, 0.00}
    };

    private static final double[][] RIPHAH_SCALE = {
            {90, 100, 4.00, 4.00},
            {80, 89.99, 4.00, 4.00},
            {78, 79.99, 3.80, 3.90},
            {74, 77.99, 3.40, 3.70},
            {70, 73.99, 3.00, 3.30},
            {68, 69.99, 2.80, 2.90},
            {64, 67.99, 2.40, 2.70},
            {60, 63.99, 2.00, 2.30},
            {0, 59.99, 0.00, 0.00}
    };

    public static University[] getAllUniversities() {
        return new University[]{

                new University("COMSATS", new ProportionalPolicy(COMSATS_SCALE)),

                new University("NUML", new ProportionalPolicy()),

                new University("BZU (IMS)", new Percentagepolicy(new Graderule[]{
                        new Graderule(80, 100, 4.0),
                        new Graderule(78, 79, 3.9),
                        new Graderule(77, 77, 3.8),
                        new Graderule(75, 76, 3.7),
                        new Graderule(74, 74, 3.6),
                        new Graderule(72, 73, 3.5),
                        new Graderule(71, 71, 3.4),
                        new Graderule(69, 70, 3.3),
                        new Graderule(68, 68, 3.2),
                        new Graderule(66, 67, 3.1),
                        new Graderule(65, 65, 3.0),
                        new Graderule(63, 64, 2.9),
                        new Graderule(62, 62, 2.8),
                        new Graderule(60, 61, 2.7),
                        new Graderule(59, 59, 2.6),
                        new Graderule(57, 58, 2.5),
                        new Graderule(56, 56, 2.4),
                        new Graderule(54, 55, 2.3),
                        new Graderule(53, 53, 2.2),
                        new Graderule(51, 52, 2.1),
                        new Graderule(50, 50, 2.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("SZABIST", new Percentagepolicy(new Graderule[]{
                        new Graderule(90, 100, 4.0),
                        new Graderule(85, 89, 3.75),
                        new Graderule(80, 84, 3.50),
                        new Graderule(75, 79, 3.25),
                        new Graderule(70, 74, 3.0),
                        new Graderule(66, 69, 2.75),
                        new Graderule(63, 65, 2.50),
                        new Graderule(60, 62, 2.0),
                        new Graderule(55, 59, 1.50),
                        new Graderule(0, 54, 0.0)
                })),

                new University("UOL", new Percentagepolicy(new Graderule[]{
                        new Graderule(85, 100, 4.0),
                        new Graderule(80, 84, 3.75),
                        new Graderule(75, 79, 3.50),
                        new Graderule(70, 74, 3.0),
                        new Graderule(65, 69, 2.50),
                        new Graderule(60, 64, 2.0),
                        new Graderule(55, 59, 1.50),
                        new Graderule(50, 54, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("UET", new Percentagepolicy(new Graderule[]{})),

                new University("PU", new Percentagepolicy(new Graderule[]{
                        new Graderule(85, 100, 4.0),
                        new Graderule(80, 84, 3.7),
                        new Graderule(75, 79, 3.3),
                        new Graderule(70, 74, 3.0),
                        new Graderule(65, 69, 2.7),
                        new Graderule(61, 64, 2.3),
                        new Graderule(58, 60, 2.0),
                        new Graderule(55, 57, 1.7),
                        new Graderule(50, 54, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("Bahria", new Percentagepolicy(new Graderule[]{
                        new Graderule(85, 100, 4.0),
                        new Graderule(80, 84, 3.67),
                        new Graderule(75, 79, 3.33),
                        new Graderule(71, 74, 3.0),
                        new Graderule(68, 70, 2.67),
                        new Graderule(64, 67, 2.33),
                        new Graderule(60, 63, 2.0),
                        new Graderule(57, 59, 1.67),
                        new Graderule(53, 56, 1.33),
                        new Graderule(50, 52, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("QAU", new Percentagepolicy(new Graderule[]{
                        new Graderule(80, 100, 4.0),
                        new Graderule(76, 79, 3.8),
                        new Graderule(72, 75, 3.5),
                        new Graderule(68, 71, 3.0),
                        new Graderule(64, 67, 2.8),
                        new Graderule(60, 63, 2.5),
                        new Graderule(55, 59, 2.0),
                        new Graderule(50, 54, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("NED", new Percentagepolicy(new Graderule[]{
                        new Graderule(94, 100, 4.0),
                        new Graderule(85, 93, 4.0),
                        new Graderule(80, 84, 3.7),
                        new Graderule(75, 79, 3.4),
                        new Graderule(70, 74, 3.0),
                        new Graderule(67, 69, 2.7),
                        new Graderule(64, 66, 2.4),
                        new Graderule(60, 63, 2.0),
                        new Graderule(57, 59, 1.7),
                        new Graderule(54, 56, 1.4),
                        new Graderule(50, 53, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("Air University", new Percentagepolicy(new Graderule[]{})),

                new University("IIUI", new Percentagepolicy(new Graderule[]{
                        new Graderule(80, 100, 4.0),
                        new Graderule(75, 79, 3.5),
                        new Graderule(70, 74, 3.0),
                        new Graderule(65, 69, 2.5),
                        new Graderule(60, 64, 2.0),
                        new Graderule(55, 59, 1.5),
                        new Graderule(50, 54, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("UCP", new Percentagepolicy(new Graderule[]{
                        new Graderule(86, 100, 4.0),
                        new Graderule(82, 85, 3.67),
                        new Graderule(78, 81, 3.33),
                        new Graderule(74, 77, 3.0),
                        new Graderule(70, 73, 2.67),
                        new Graderule(66, 69, 2.33),
                        new Graderule(62, 65, 2.0),
                        new Graderule(58, 61, 1.67),
                        new Graderule(54, 57, 1.33),
                        new Graderule(50, 53, 1.0),
                        new Graderule(0, 49, 0.0)
                })),

                new University("Riphah", new ProportionalPolicy(RIPHAH_SCALE))

        };
    }

    public static University getUniversity(String name) {
        for (University uni : getAllUniversities()) {
            if (uni.name.equalsIgnoreCase(name)) return uni;
        }
        return null;
    }
}
