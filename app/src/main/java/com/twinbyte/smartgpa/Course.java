package com.twinbyte.smartgpa;

public class Course {
    public String name;
    public double gradeValue;
    public int creditHours;
    public boolean usesGradePoints;

    public Course(String name, double gradeValue, int creditHours, boolean usesGradePoints) {
        this.name = name;
        this.gradeValue = gradeValue;
        this.creditHours = creditHours;
        this.usesGradePoints = usesGradePoints;
    }
}
