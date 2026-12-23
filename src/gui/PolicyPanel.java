package gui;

import controller.DataStorage;
import controller.InsuranceManager;
import model.Agent;
import model.Client;
import model.InsuranceType;
import model.Policy;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;

// Вкладка "Поліси"
// Клієнта й агента існуючого поліса змінити не можна
public class PolicyPanel extends JPanel {
    private final InsuranceManager manager;
    private final MainFrame owner;

    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JList<String> list = new JList<>(listModel);

    // Об'єкти, які відповідають рядкам списку й комбобоксів
    private final List<Policy> shownPolicies = new ArrayList<>();
    private final List<Agent> shownAgents = new ArrayList<>();
    private final List<Client> shownClients = new ArrayList<>();

    private final JComboBox<InsuranceType> typeCombo = new JComboBox<>(InsuranceType.values());
    private final JComboBox<String> agentCombo = new JComboBox<>();
    private final JComboBox<String> clientCombo = new JComboBox<>();
    private final JTextField eventField = new JTextField();
    private final JTextField costField = new JTextField();
    private final JTextField startField = new JTextField();
    private final JTextField endField = new JTextField();

    public PolicyPanel(InsuranceManager manager, MainFrame owner) {
        this.manager = manager;
        this.owner = owner;

        setLayout(new BorderLayout(5, 5));

        JLabel hintLabel = new JLabel("Під час зміни поліса клієнта й агента змінити не можна (для нового поліса натисніть «Очистити»)");
        hintLabel.setForeground(Color.BLACK);
        add(hintLabel, BorderLayout.NORTH);

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFieldsFromSelection();
            }
        });
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel form = new JPanel(new GridLayout(4, 4, 5, 5));
        form.add(new JLabel("Агент:"));
        form.add(agentCombo);
        form.add(new JLabel("Клієнт:"));
        form.add(clientCombo);
        form.add(new JLabel("Тип страхування:"));
        form.add(typeCombo);
        form.add(new JLabel("Страховий випадок:"));
        form.add(eventField);
        form.add(new JLabel("Початок (рррр-мм-дд):"));
        form.add(startField);
        form.add(new JLabel("Завершення (рррр-мм-дд):"));
        form.add(endField);
        form.add(new JLabel("Вартість, грн:"));
        form.add(costField);

        JButton addButton = new JButton("Додати");
        addButton.addActionListener(e -> addPolicy());

        JButton editButton = new JButton("Змінити");
        editButton.addActionListener(e -> editPolicy());

        JButton deleteButton = new JButton("Видалити");
        deleteButton.addActionListener(e -> deletePolicy());

        JButton clearButton = new JButton("Очистити");
        clearButton.addActionListener(e -> clearFields());

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(form, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(13, 13, 13, 13));
    }

    // Один рядок списку для поліса
    private String describe(Policy p) {
        return p.getId() + ": " + p.getInsuranceType()
                + " (\"" + p.getInsuredEvent() + "\") · "
                + p.getCost() + " грн (" + p.getPeriod() + ") · клієнт: "
                + p.getClient().getFullName() + ", агент: "
                + p.getAgent().getFullName();
    }

    // Перечитує поліси, агентів і клієнтів (для комбобоксів) із менеджера
    public void refresh() {
        listModel.clear();
        shownPolicies.clear();
        for (Policy p : manager.getPolicies()) {
            shownPolicies.add(p);
            listModel.addElement(describe(p));
        }

        shownAgents.clear();
        agentCombo.removeAllItems();
        for (Agent a : manager.getAgents()) {
            shownAgents.add(a);
            agentCombo.addItem(a.getId() + " - " + a.getFullName());
        }

        shownClients.clear();
        clientCombo.removeAllItems();
        for (Client c : manager.getClients()) {
            shownClients.add(c);
            clientCombo.addItem(c.getId() + " - " + c.getFullName());
        }
        clearFields();
    }

    private void clearFields() {
        list.clearSelection();
        typeCombo.setSelectedIndex(0);
        if (agentCombo.getItemCount() > 0) {
            agentCombo.setSelectedIndex(0);
        }
        if (clientCombo.getItemCount() > 0) {
            clientCombo.setSelectedIndex(0);
        }
        eventField.setText("");
        costField.setText("");
        startField.setText("");
        endField.setText("");
        agentCombo.setEnabled(true);
        clientCombo.setEnabled(true);
    }

    private void fillFieldsFromSelection() {
        int index = list.getSelectedIndex();
        if (index < 0) {
            return;
        }
        Policy p = shownPolicies.get(index);
        typeCombo.setSelectedItem(p.getInsuranceType());
        agentCombo.setSelectedIndex(shownAgents.indexOf(p.getAgent()));
        clientCombo.setSelectedIndex(shownClients.indexOf(p.getClient()));
        eventField.setText(p.getInsuredEvent());
        costField.setText(String.valueOf(p.getCost()));
        startField.setText(p.getPeriod().getStartDate().toString());
        endField.setText(p.getPeriod().getEndDate().toString());
        // Клієнта й агента вже створеного поліса змінити не можна
        agentCombo.setEnabled(false);
        clientCombo.setEnabled(false);
    }

    private double parseCost(String text) {
        try {
            double value = Double.parseDouble(text.strip().replace(',', '.'));
            if (!Double.isFinite(value)) {
                throw new IllegalArgumentException();
            }
            return value;
        } catch (IllegalArgumentException _) {
            throw new IllegalArgumentException("Вартість має бути числом, наприклад 1500 або 1500.50");
        }
    }

    private LocalDate parseDate(String text, String fieldName) {
        try {
            return LocalDate.parse(text.strip());
        } catch (DateTimeParseException _) {
            throw new IllegalArgumentException(fieldName + " має бути у форматі рррр-мм-дд, наприклад 2026-03-15");
        }
    }

    private void addPolicy() {
        if (list.getSelectedIndex() >= 0) {
            showError("Щоб створити новий поліс, спочатку натисніть «Очистити»");
            return;
        }
        if (shownAgents.isEmpty()) {
            showError("Спочатку додайте хоча б одного агента");
            return;
        }
        if (shownClients.isEmpty()) {
            showError("Спочатку додайте хоча б одного клієнта");
            return;
        }
        try {
            InsuranceType type = (InsuranceType) typeCombo.getSelectedItem();
            String event = eventField.getText().strip();
            DataStorage.checkText("Страховий випадок", event);
            double cost = parseCost(costField.getText());
            LocalDate start = parseDate(startField.getText(), "Дата початку");
            LocalDate end = parseDate(endField.getText(), "Дата завершення");
            Agent agent = shownAgents.get(agentCombo.getSelectedIndex());
            Client client = shownClients.get(clientCombo.getSelectedIndex());
            manager.createPolicy(type, event, cost, client, agent, start, end);
            owner.dataChanged();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void editPolicy() {
        int index = list.getSelectedIndex();
        if (index < 0) {
            showError("Виберіть у списку поліс, який потрібно змінити");
            return;
        }
        Policy selected = shownPolicies.get(index);
        try {
            InsuranceType type = (InsuranceType) typeCombo.getSelectedItem();
            String event = eventField.getText().strip();
            DataStorage.checkText("Страховий випадок", event);
            double cost = parseCost(costField.getText());
            LocalDate start = parseDate(startField.getText(), "Дата початку");
            LocalDate end = parseDate(endField.getText(), "Дата завершення");

            // Спочатку перевіряємо всі нові значення
            validateNewValues(type, event, cost, selected.getClient(), selected.getAgent(), start, end);

            selected.setInsuranceType(type);
            selected.setInsuredEvent(event);
            selected.setCost(cost);
            selected.setPeriod(start, end);
            owner.dataChanged();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void deletePolicy() {
        int index = list.getSelectedIndex();
        if (index < 0) {
            showError("Виберіть у списку поліс, який потрібно видалити");
            return;
        }
        Policy selected = shownPolicies.get(index);
        int answer = JOptionPane.showConfirmDialog(this,
                "Видалити поліс?\n" + describe(selected), "Підтвердження", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            manager.removePolicy(selected);
            owner.dataChanged();
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void validateNewValues(InsuranceType type, String event, double cost,
                                   Client client, Agent agent, LocalDate start, LocalDate end) {
        new Policy("tmp", type, event, cost, client, agent, start, end);
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Помилка", JOptionPane.ERROR_MESSAGE);
    }
}
