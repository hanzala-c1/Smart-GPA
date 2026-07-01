package com.twinbyte.smartgpa;

public class Percentagepolicy implements GradePolicy {

    private Graderule[] rules;

    public Percentagepolicy(Graderule[] rules) {
        this.rules = rules;
    }

    public Graderule[] getRules() {
        return rules;
    }

    @Override
    public double getGradePoint(double marks) {
        for (Graderule r : rules) {
            if (r.matches(marks)) {
                return r.gradePoint;
            }
        }
        return 0.0; // default if out of range
    }
}
