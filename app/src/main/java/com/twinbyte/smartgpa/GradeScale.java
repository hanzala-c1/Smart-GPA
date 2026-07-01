package com.twinbyte.smartgpa;

/**
 * Model class for storing a single grading range.
 */
public class GradeScale {
    public int min;
    public int max;
    public double gradePoints;

    public GradeScale(int min, int max, double gradePoints) {
        this.min = min;
        this.max = max;
        this.gradePoints = gradePoints;
    }
}