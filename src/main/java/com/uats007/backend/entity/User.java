package com.uats007.backend.entity;

import jakarta.persistence.*;
import java.time.LocalTime;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true)
    private String email;

    @Column(nullable = false, unique = true)
    private String sub;

    private String locale;
    private String theme;
    private LocalTime dayStart;
    private LocalTime dayEnd;
    private Integer rolloverHour;
    private Integer waterGoal;

    public User() {}

    public User(String sub, String email) {
        this.sub = sub;
        this.email = email;
    }

    public Long getId() {
        return id;
    }

    public String getSub() {
        return sub;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getEmail() {
        return email;
    }

    public String getLocale() {
        return locale;
    }

    public void setLocale(String locale) {
        this.locale = locale;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public LocalTime getDayStart() {
        return dayStart;
    }

    public void setDayStart(LocalTime dayStart) {
        this.dayStart = dayStart;
    }

    public LocalTime getDayEnd() {
        return dayEnd;
    }

    public void setDayEnd(LocalTime dayEnd) {
        this.dayEnd = dayEnd;
    }

    public Integer getRolloverHour() {
        return rolloverHour;
    }

    public void setRolloverHour(Integer rolloverHour) {
        this.rolloverHour = rolloverHour;
    }

    public Integer getWaterGoal() {
        return waterGoal;
    }

    public void setWaterGoal(Integer waterGoal) {
        this.waterGoal = waterGoal;
    }
}
