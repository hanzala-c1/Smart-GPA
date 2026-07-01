package com.twinbyte.smartgpa;

public class BreakdownItem {
    public final String courseName;
    public final String inputLabel;
    public final int credits;
    public final double gradePoint;
    public final double finalPoints;

    public BreakdownItem(String courseName, String inputLabel, int credits, double gradePoint, double finalPoints) {
        this.courseName = courseName;
        this.inputLabel = inputLabel;
        this.credits = credits;
        this.gradePoint = gradePoint;
        this.finalPoints = finalPoints;
    }
}
