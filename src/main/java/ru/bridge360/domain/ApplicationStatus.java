package ru.bridge360.domain;

public enum ApplicationStatus {
    PROPOSED,
    ACCEPTED,
    REJECTED,
    OFFER_CONFIRMED,
    STARTED;

    public boolean canTransitionTo(ApplicationStatus target) {
        return switch (this) {
            case PROPOSED -> target == ACCEPTED || target == REJECTED;
            case ACCEPTED -> target == OFFER_CONFIRMED;
            case OFFER_CONFIRMED -> target == STARTED;
            case REJECTED, STARTED -> false;
        };
    }

    public String dbValue() {
        return name().toLowerCase();
    }

    public static ApplicationStatus fromDb(String value) {
        return valueOf(value.toUpperCase());
    }
}
