package gui;

import controller.InsuranceManager;
import model.Agent;
import model.Client;
import model.InsuranceType;
import model.Policy;

import javax.swing.*;
import java.awt.*;
import java.util.List;

// Вкладка "Запити"
// Шість кнопок і область для виведення результату
public class RequestsPanel extends JPanel {
    private final InsuranceManager manager;
    private final JTextArea resultArea = new JTextArea();

    public RequestsPanel(InsuranceManager manager) {
        this.manager = manager;

        setLayout(new BorderLayout(5, 5));

        JButton clientsButton = new JButton("1. Список клієнтів");
        clientsButton.addActionListener(e -> showClients());

        JButton countButton = new JButton("2. Кількість полісів");
        countButton.addActionListener(e -> showPolicyCount());

        JButton expensiveButton = new JButton("3. Найдорожчий поліс");
        expensiveButton.addActionListener(e -> showMostExpensive());

        JButton averageButton = new JButton("4. Середня вартість страхування");
        averageButton.addActionListener(e -> showAverageCost());

        JButton agentsButton = new JButton("5. Агент з найбільшою кількістю клієнтів");
        agentsButton.addActionListener(e -> showTopAgents());

        JButton typesButton = new JButton("6. Найпопулярніший тип страхування");
        typesButton.addActionListener(e -> showTopTypes());

        JPanel buttons = new JPanel(new GridLayout(2, 3, 5, 5));
        buttons.add(clientsButton);
        buttons.add(countButton);
        buttons.add(expensiveButton);
        buttons.add(averageButton);
        buttons.add(agentsButton);
        buttons.add(typesButton);
        add(buttons, BorderLayout.NORTH);

        resultArea.setFont(new Font(resultArea.getFont().getName(), Font.PLAIN, 16));
        resultArea.setEditable(false);
        resultArea.setLineWrap(true);
        resultArea.setWrapStyleWord(true);
        add(new JScrollPane(resultArea), BorderLayout.CENTER);

        setBorder(BorderFactory.createEmptyBorder(13, 13, 13, 13));
    }

    // Очищає результат, щоб після зміни даних не лишався застарілий вивід
    public void refresh() {
        resultArea.setText("");
    }

    // Запит 1: список клієнтів
    private void showClients() {
        List<Client> clients = manager.getClients();
        if (clients.isEmpty()) {
            resultArea.setText("Список клієнтів порожній.");
            return;
        }
        StringBuilder sb = new StringBuilder("Список клієнтів:\n");
        for (Client c : clients) {
            sb.append(c.getId()).append(" - ").append(c.getFullName())
                    .append(", тел. ").append(c.getPhoneNumber()).append("\n");
        }
        resultArea.setText(sb.toString());
    }

    // Запит 2: кількість полісів
    private void showPolicyCount() {
        int count = manager.getPolicyCount();
        if (count == 0) {
            resultArea.setText("Полісів ще не створено.");
            return;
        }
        resultArea.setText("Загальна кількість полісів: " + count);
    }

    // Запит 3: найдорожчий поліс
    private void showMostExpensive() {
        Policy policy = manager.getMostExpensivePolicy();
        if (policy == null) {
            resultArea.setText("Дані для визначення найдорожчого полісу відсутні: полісів немає.");
            return;
        }
        resultArea.setText("Найдорожчий поліс:\n\n" + policy);
    }

    // Запит 4: середня вартість страхування
    private void showAverageCost() {
        if (manager.getPolicyCount() == 0) {
            resultArea.setText("Розрахунок неможливий: полісів немає.");
            return;
        }
        resultArea.setText(String.format("Середня вартість страхування: %.2f грн",
                manager.getAverageInsuranceCost()));
    }

    // Запит 5: агенти з найбільшою кількістю унікальних клієнтів
    private void showTopAgents() {
        List<Agent> agents = manager.getAgentsWithMostClients();
        if (agents.isEmpty()) {
            resultArea.setText("Дані для визначення агента з найбільшою кількістю унікальних клієнтів відсутні: полісів немає.");
            return;
        }
        int count = manager.getUniqueClientCount(agents.getFirst());
        StringBuilder sb = new StringBuilder();
        sb.append(agents.size() == 1 ? "Агент з найбільшою кількістю клієнтів:\n" :
                "Агенти з найбільшою кількістю клієнтів (кількість збігається):\n");

        for (Agent a : agents) {
            sb.append(a.getId()).append(" - ").append(a.getFullName())
                    .append(", тел. ").append(a.getPhoneNumber()).append("\n");
        }

        sb.append("Найбільша кількість унікальних клієнтів: " + count + "\n");
        resultArea.setText(sb.toString());
    }

    // Запит 6: типи страхування з найбільшим попитом
    private void showTopTypes() {
        List<InsuranceType> types = manager.getMostPopularInsuranceTypes();
        if (types.isEmpty()) {
            resultArea.setText("Дані для визначення типа страхування з найбільшим попитом відсутні: полісів немає.");
            return;
        }
        int count = manager.getPolicyCountByType(types.getFirst());
        StringBuilder sb = new StringBuilder();
        sb.append(types.size() == 1 ? "Найпопулярніший тип:\n" : "Найпопулярніші типи (кількість збігається):\n");

        for (InsuranceType t : types) {
            sb.append(t).append("\n");
        }

        sb.append(types.size() == 1 ? "Кількість полісів цього типу: " + count + "\n" :
                "Кількість полісів цих типів: " + count + "\n");
        resultArea.setText(sb.toString());
    }
}
