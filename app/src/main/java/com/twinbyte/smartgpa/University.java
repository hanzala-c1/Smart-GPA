package com.twinbyte.smartgpa;

public class University {
    public String name;
    public GradePolicy policy;

    public University(String name, GradePolicy policy) {
        this.name = name;
        this.policy = policy;
    }

    public GradePolicy getGradePolicy() {
        return policy;
    }
}