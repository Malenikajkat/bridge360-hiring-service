package ru.bridge360.domain;

public enum VacancyStatus {
    OPEN,
    CLOSED;

    public String dbValue() {
        return name().toLowerCase();
    }

    public static VacancyStatus fromDb(String value) {
        return valueOf(value.toUpperCase());
    }
}
