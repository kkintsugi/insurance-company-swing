package model;

// Допустимі типи страхування
public enum InsuranceType {
    AUTO("Автоцивілка"),
    MEDICAL("Медичне"),
    PROPERTY("Майнове"),
    LIFE("Страхування життя"),
    TRAVEL("Туристичне");

    private final String displayName;

    InsuranceType(String displayName) {
        this.displayName = displayName;
    }

    // Повертає назву для інтерфейсу
    @Override
    public String toString() {
        return displayName;
    }
}