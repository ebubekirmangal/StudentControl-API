package com.example.security_demo.entities.enums;

public enum LessonDuration {

    MINUTES_30(30),
    MINUTES_40(40),
    MINUTES_50(50),
    MINUTES_60(60);

    private final int minutes;

    LessonDuration(int minutes) {
        this.minutes = minutes;
    }

    public int getMinutes() {
        return minutes;
    }
}
