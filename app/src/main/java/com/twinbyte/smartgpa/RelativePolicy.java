package com.twinbyte.smartgpa;

public class RelativePolicy implements GradePolicy {
    private double mean;
    private double sd;

    public RelativePolicy(double mean, double sd) {
        this.mean = mean;
        this.sd = sd;
    }

    @Override
    public double getGradePoint(double marks) {
        if (sd == 0) return 0.0;

        // Step 1: Calculate Z-score
        double z = (marks - mean) / sd;

        // Step 2: Map Z-score to letter grade
        // then return NUST official fixed grade points
        if (z >= 1.5) return 4.00;   // A
        if (z >= 1.0) return 3.67;   // A-
        if (z >= 0.5) return 3.33;   // B+
        if (z >= 0.0) return 3.00;   // B
        if (z >= -0.5) return 2.67;  // B-
        if (z >= -1.0) return 2.33;  // C+
        if (z >= -1.5) return 2.00;  // C
        if (z >= -2.0) return 1.50;  // D+
        if (z >= -2.5) return 1.00;  // D
        return 0.00;                  // F
    }
}