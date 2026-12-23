package model;

import java.time.LocalDate;

// Період дії поліса, існує лише разом із полісом
public class InsurancePeriod {
    private final LocalDate startDate;
    private final LocalDate endDate;

    public InsurancePeriod(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null) {
            throw new IllegalArgumentException("Дати не можуть бути порожніми");
        }
        if (endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Дата завершення не може бути раніше дати початку");
        }
        this.startDate = startDate;
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    @Override
    public String toString() {
        return "з " + startDate + " по " + endDate;
    }
}
