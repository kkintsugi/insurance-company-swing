package model;

import java.time.LocalDate;

// Договір страхування
// Посилається на клієнта й агента, містить термін дії
public class Policy {
    private final String id;
    private InsuranceType insuranceType;
    private String insuredEvent;
    private double cost;
    // Клієнта й агента після створення поліса змінити не можна
    private final Client client;
    private final Agent agent;
    private InsurancePeriod period;

    // Спільна для всіх полісів назва компанії
    public static final String COMPANY_NAME = "Страхова компанія «Ява»";

    public Policy(String id, InsuranceType insuranceType, String insuredEvent,
                  double cost, Client client, Agent agent,
                  LocalDate startDate, LocalDate endDate) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Ідентифікатор поліса не може бути порожнім");
        }
        if (client == null) {
            throw new IllegalArgumentException("Клієнт не може бути відсутнім");
        }
        if (agent == null) {
            throw new IllegalArgumentException("Агент не може бути відсутнім");
        }

        this.id = id;
        setInsuranceType(insuranceType);
        setInsuredEvent(insuredEvent);
        setCost(cost);
        this.client = client;
        this.agent = agent;
        this.period = new InsurancePeriod(startDate, endDate);
    }

    public String getId() {
        return id;
    }

    public InsuranceType getInsuranceType() {
        return insuranceType;
    }

    public String getInsuredEvent() {
        return insuredEvent;
    }

    public double getCost() {
        return cost;
    }

    public Client getClient() {
        return client;
    }

    public Agent getAgent() {
        return agent;
    }

    public InsurancePeriod getPeriod() {
        return period;
    }

    public void setInsuranceType(InsuranceType insuranceType) {
        if (insuranceType == null) {
            throw new IllegalArgumentException("Тип страхування не може бути порожнім");
        }
        this.insuranceType = insuranceType;
    }

    public void setInsuredEvent(String insuredEvent) {
        if (insuredEvent == null || insuredEvent.isBlank()) {
            throw new IllegalArgumentException("Опис страхового випадку не може бути порожнім");
        }
        this.insuredEvent = insuredEvent;
    }

    public void setCost(double cost) {
        if (!Double.isFinite(cost)) {
            throw new IllegalArgumentException("Вартість поліса має бути скінченним числом");
        }
        if (cost < 0) {
            throw new IllegalArgumentException("Вартість поліса не може бути від'ємною");
        }
        this.cost = cost;
    }

    // Період незмінний, тому створюється новий об'єкт замість зміни полів періода
    public void setPeriod(LocalDate startDate, LocalDate endDate) {
        this.period = new InsurancePeriod(startDate, endDate);
    }

    @Override
    public String toString() {
        return "Поліс № " + id + " (" + COMPANY_NAME + ")\n" +
                " Тип: " + insuranceType + "\n" +
                " Страховий випадок: " + insuredEvent + "\n" +
                " Вартість: " + cost + " грн\n" +
                " Період: " + period + "\n" +
                " Клієнт: " + client.getFullName() + "\n" +
                " Агент: " + agent.getFullName();
    }
}