package com.twinbyte.smartgpa;

public class Graderule {
    public double min;
    public double max;
    public double gradePoint;

    public Graderule(double min, double max, double gradePoint) {
        this.min = min;
        this.max = max;
        this.gradePoint = gradePoint;
    }

    public boolean matches(double value) {
        return value >= min && value <= max;
    }
}