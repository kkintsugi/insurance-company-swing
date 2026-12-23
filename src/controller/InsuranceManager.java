package controller;

import model.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// Контролер: зберігає колекції та виконує шість запитів
public class InsuranceManager {
    private final List<Agent> agents = new ArrayList<>();
    private final List<Client> clients = new ArrayList<>();
    private final List<Policy> policies = new ArrayList<>();

    // Лічильники для генерації ідентифікаторів (A-1, C-1, P-1...)
    private int nextAgentIDNumber = 1;
    private int nextClientIDNumber = 1;
    private int nextPolicyIDNumber = 1;

    // Методи додавання
    public void addAgent(Agent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("Агент не може бути null");
        }
        for (Agent a : agents) {
            if (a.getId().equals(agent.getId())) {
                throw new IllegalArgumentException("Агент з таким ID вже існує");
            }
        }
        for (Agent a : agents) {
            if (a.getPhoneNumber().equals(agent.getPhoneNumber())) {
                throw new IllegalArgumentException("Телефон " + agent.getPhoneNumber()
                        + " вже зареєстровано: " + a.getFullName());
            }
        }
        agents.add(agent);
        int num = parseIdNumber(agent.getId(), "A-");
        if (num >= nextAgentIDNumber) { // Якщо номер ID вже більше або дорівнює лічильнику, то збільшуємо його на один
            nextAgentIDNumber = num + 1;
        }
    }

    public void addClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Клієнт не може бути null");
        }
        for (Client c : clients) {
            if (c.getId().equals(client.getId())) {
                throw new IllegalArgumentException("Клієнт з таким ID вже існує");
            }
        }
        for (Client c : clients) {
            if (c.getPhoneNumber().equals(client.getPhoneNumber())) {
                throw new IllegalArgumentException("Телефон " + client.getPhoneNumber()
                        + " вже зареєстровано: " + c.getFullName());
            }
        }
        clients.add(client);
        int num = parseIdNumber(client.getId(), "C-");
        if (num >= nextClientIDNumber) {
            nextClientIDNumber = num + 1;
        }
    }

    public void addPolicy(Policy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Поліс не може бути null");
        }
        if (!agents.contains(policy.getAgent())) {
            throw new IllegalArgumentException("Агента поліса немає в колекції менеджера");
        }
        if (!clients.contains(policy.getClient())) {
            throw new IllegalArgumentException("Клієнта поліса немає в колекції менеджера");
        }
        for (Policy p : policies) {
            if (p.getId().equals(policy.getId())) {
                throw new IllegalArgumentException("Поліс з таким ID вже існує");
            }
        }
        policies.add(policy);
        int num = parseIdNumber(policy.getId(), "P-");
        if (num >= nextPolicyIDNumber) {
            nextPolicyIDNumber = num + 1;
        }

    }

    // Допоміжний метод для методів додавання об'єктів до колекцій.
    // Наприклад номер з ID "A-5" повертає 5. Якщо ID не за форматом - метод повертає 0.
    private static int parseIdNumber(String id, String prefix) {
        if (id != null && id.startsWith(prefix)) {
            try {
                return Integer.parseInt(id.substring(prefix.length()));
            } catch (NumberFormatException _) {
                // ID не за форматом "A-N"
            }
        }
        return 0;
    }

    // Методи створення об'єктів та додавання їх до колекцій
    public Agent createAgent(String fullName, String phoneNumber) {
        Agent agent = new Agent("A-" + nextAgentIDNumber, fullName, phoneNumber);
        addAgent(agent);
        return agent;
    }

    public Client createClient(String fullName, String phoneNumber) {
        Client client = new Client("C-" + nextClientIDNumber, fullName, phoneNumber);
        addClient(client);
        return client;
    }

    public Policy createPolicy(InsuranceType type, String insuredEvent, double cost,
                               Client client, Agent agent, LocalDate startDate, LocalDate endDate) {
        Policy policy = new Policy("P-" + nextPolicyIDNumber, type, insuredEvent, cost,
                client, agent, startDate, endDate);
        addPolicy(policy);
        return policy;
    }

    // Методи пошуку за ID
    public Agent findAgentById(String id) {
        for (Agent a : agents) {
            if (a.getId().equals(id)) {
                return a;
            }
        }
        return null;
    }

    public Client findClientById(String id) {
        for (Client c : clients) {
            if (c.getId().equals(id)) {
                return c;
            }
        }
        return null;
    }

    public Policy findPolicyById(String id) {
        for (Policy p : policies) {
            if (p.getId().equals(id)) {
                return p;
            }
        }
        return null;
    }

    // Методи видалення об'єктів
    // Агента, на якого оформлено поліси, видаляти не можна, так як поліс втратив би посилання
    public void removeAgent(Agent agent) {
        if (agent == null) {
            throw new IllegalArgumentException("Агент не може бути null");
        }
        boolean isInPolicies = false;
        for (Policy p : policies) {
            if (p.getAgent().getId().equals(agent.getId())) {
                isInPolicies = true;
                break;
            }
        }
        if (isInPolicies) {
            throw new IllegalStateException("Агента \"" + agent.getFullName()
                    + "\" не можна видалити, так як на нього оформлено поліси." + "\nСпочатку видаліть ці поліси.");
        }
        if (!agents.remove(agent)) {
            throw new IllegalArgumentException("Такого агента немає в системі");
        }
    }

    // Клієнта з полісами теж видаляти не можна
    public void removeClient(Client client) {
        if (client == null) {
            throw new IllegalArgumentException("Клієнт не може бути null");
        }
        boolean isInPolicies = false;
        for (Policy p : policies) {
            if (p.getClient().getId().equals(client.getId())) {
                isInPolicies = true;
                break;
            }
        }
        if (isInPolicies) {
            throw new IllegalStateException("Клієнта \"" + client.getFullName()
                    + "\" не можна видалити, так як на нього оформлено поліси." + "\nСпочатку видаліть ці поліси.");
        }
        if (!clients.remove(client)) {
            throw new IllegalArgumentException("Такого клієнта немає в системі");
        }

    }

    // На поліс не посилаються інші об'єкти, тому його можна видаляти
    public void removePolicy(Policy policy) {
        if (policy == null) {
            throw new IllegalArgumentException("Поліс не може бути null");
        }
        if (!policies.remove(policy)) {
            throw new IllegalArgumentException("Такого поліса немає в системі");
        }
    }

    public void updateAgent(Agent agent, String fullName, String phone) {
        if (agent == null || !agents.contains(agent)) {
            throw new IllegalArgumentException("Такого агента немає в системі");
        }
        Agent test = new Agent(agent.getId(), fullName, phone); // Тимчасовий об'єкт для перевірки формату
        for (Agent a : agents) {
            // Перевіряємо, чи не належить телефон іншому агенту
            if (!a.getId().equals(agent.getId())
                    && a.getPhoneNumber().equals(test.getPhoneNumber())) {
                throw new IllegalArgumentException("Телефон " + phone
                        + " вже зареєстровано: " + a.getFullName());
            }
        }
        agent.setFullName(test.getFullName());
        agent.setPhoneNumber(test.getPhoneNumber());
    }

    public void updateClient(Client client, String fullName, String phone) {
        if (client == null || !clients.contains(client)) {
            throw new IllegalArgumentException("Такого клієнта немає в системі");
        }
        Client test = new Client(client.getId(), fullName, phone);
        for (Client c : clients) {
            if (!c.getId().equals(client.getId())
                    && c.getPhoneNumber().equals(test.getPhoneNumber())) {
                throw new IllegalArgumentException("Телефон " + phone
                        + " вже зареєстровано: " + c.getFullName());
            }
        }
        client.setFullName(test.getFullName());
        client.setPhoneNumber(test.getPhoneNumber());
    }

    // Методи для завантаження з файлу
    // Замінює всі дані цього менеджера даними іншого (використовується після успішного читання файлу).
    public void replaceDataWith(InsuranceManager otherManager) {
        if (otherManager == null || otherManager == this) {
            return;
        }
        agents.clear();
        agents.addAll(otherManager.agents);
        clients.clear();
        clients.addAll(otherManager.clients);
        policies.clear();
        policies.addAll(otherManager.policies);
        nextAgentIDNumber = otherManager.nextAgentIDNumber;
        nextClientIDNumber = otherManager.nextClientIDNumber;
        nextPolicyIDNumber = otherManager.nextPolicyIDNumber;
    }

    // Гетери повертають копії, щоб колекції змінювалися лише через методи менеджера
    // Методи отримання списків
    public List<Agent> getAgents() {
        return new ArrayList<>(agents);
    }

    public List<Policy> getPolicies() {
        return new ArrayList<>(policies);
    }

    // Запит 1: список клієнтів
    public List<Client> getClients() {
        return new ArrayList<>(clients);
    }

    // Запит 2: кількість полісів
    public int getPolicyCount() {
        return policies.size();
    }

    // Запит 3: найдорожчий поліс (при однаковій вартості передаємо перший знайдений)
    public Policy getMostExpensivePolicy() {
        if (policies.isEmpty()) {
            return null;
        }
        Policy mostExpensive = policies.getFirst();
        for (Policy p : policies) {
            if (p.getCost() > mostExpensive.getCost()) {
                mostExpensive = p;
            }
        }
        return mostExpensive;
    }

    // Запит 4: середня вартість страхування
    public double getAverageInsuranceCost() {
        if (policies.isEmpty()) {
            return 0.0;
        }
        double sum = 0;
        for (Policy p : policies) {
            sum += p.getCost();
        }
        return sum / policies.size();
    }

    // Запит 5: усі агенти з максимальною кількістю унікальних клієнтів
    public List<Agent> getAgentsWithMostClients() {
        List<Agent> result = new ArrayList<>();
        int maxCount = 0;

        for (Agent agent : agents) {
            int count = getUniqueClientCount(agent);

            if (count > maxCount) {
                maxCount = count;
                result.clear();
                result.add(agent);
            } else if (count == maxCount && count > 0) { // count > 0, щоб об'єкт без жодного поліса не потрапив до результату
                result.add(agent);
            }
        }
        return result;
    }

    // Метод отримання кількості унікальних клієнтів для переданого агента
    public int getUniqueClientCount(Agent agent) {
        Set<String> clientIds = new HashSet<>();
        for (Policy p : policies) {
            if (p.getAgent().getId().equals(agent.getId())) {
                clientIds.add(p.getClient().getId());
            }
        }
        return clientIds.size();
    }

    // Запит 6: усі типи страхування з максимальним попитом
    public List<InsuranceType> getMostPopularInsuranceTypes() {
        List<InsuranceType> result = new ArrayList<>();
        int maxCount = 0;

        for (InsuranceType type : InsuranceType.values()) {
            int count = getPolicyCountByType(type);
            if (count > maxCount) {
                maxCount = count;
                result.clear();
                result.add(type);
            } else if (count == maxCount && count > 0) { // count > 0, щоб об'єкт без жодного поліса не потрапив до результату
                result.add(type);
            }
        }
        return result;
    }

    // Метод отримання кількості полісів заданого типу
    public int getPolicyCountByType(InsuranceType type) {
        int count = 0;
        for (Policy p : policies) {
            if (p.getInsuranceType() == type) {
                count++;
            }
        }
        return count;
    }
}