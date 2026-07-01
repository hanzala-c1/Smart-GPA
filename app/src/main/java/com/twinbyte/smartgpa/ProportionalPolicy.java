package com.twinbyte.smartgpa;

public class ProportionalPolicy implements GradePolicy {

    private static final double[][] NUML_SCALE = {
            {90, 100,   4.00, 4.00},
            {80, 89.99, 4.00, 4.00},
            {75, 79.99, 3.50, 3.99},
            {70, 74.99, 3.00, 3.49},
            {65, 69.99, 2.50, 2.99},
            {60, 64.99, 2.00, 2.49},
            {55, 59.99, 1.50, 1.99},
            {50, 54.99, 1.00, 1.49},
            {0,  49.99, 0.00, 0.00}
    };

    private final double[][] scale;

    public ProportionalPolicy() {
        this(NUML_SCALE);
    }

    public ProportionalPolicy(double[][] scale) {
        this.scale = scale;
    }

    @Override
    public double getGradePoint(double marks) {
        for (double[] range : scale) {
            double minMarks  = range[0];
            double maxMarks  = range[1];
            double minPoints = range[2];
            double maxPoints = range[3];

            if (marks >= minMarks && marks <= maxMarks) {
                if (minPoints == maxPoints) return minPoints;

                return minPoints + ((marks - minMarks) / (maxMarks - minMarks))
                        * (maxPoints - minPoints);
            }
        }
        return 0.0;
    }
}
