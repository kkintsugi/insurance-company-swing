package gui;

import controller.DataStorage;
import controller.InsuranceManager;
import model.Agent;
import model.Client;
import model.Person;

import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

// Одна панель для двох вкладок "Агенти" і "Клієнти"
public class PersonPanel extends JPanel {
    private final InsuranceManager manager;
    private final MainFrame owner;
    private final boolean forAgents; // Визначає, з ким працює панель (з агентами чи з клієнтами)

    private final DefaultListModel<Person> listModel = new DefaultListModel<>();
    private final JList<Person> list = new JList<>(listModel);
    private final JTextField nameField = new JTextField();
    private final JTextField phoneField = new JTextField();

    public PersonPanel(InsuranceManager manager, MainFrame owner, boolean forAgents) {
        this.manager = manager;
        this.owner = owner;
        this.forAgents = forAgents;

        setLayout(new BorderLayout(5, 5));

        list.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        list.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                fillFieldsFromSelection();
            }
        });
        add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel fields = new JPanel(new GridLayout(2, 2, 5, 5));
        fields.add(new JLabel("ПІБ:"));
        fields.add(nameField);
        fields.add(new JLabel("Телефон (10 цифр):"));
        fields.add(phoneField);

        JButton addButton = new JButton("Додати");
        addButton.addActionListener(e -> addPerson());

        JButton editButton = new JButton("Змінити");
        editButton.addActionListener(e -> editPerson());

        JButton deleteButton = new JButton("Видалити");
        deleteButton.addActionListener(e -> deletePerson());

        JButton clearButton = new JButton("Очистити");
        clearButton.addActionListener(e -> clearFields());

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(addButton);
        buttons.add(editButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        JPanel bottom = new JPanel(new BorderLayout(5, 5));
        bottom.add(fields, BorderLayout.NORTH);
        bottom.add(buttons, BorderLayout.SOUTH);
        add(bottom, BorderLayout.SOUTH);

        setBorder(BorderFactory.createEmptyBorder(13, 13, 13, 13));
    }

    public void refresh() {
        listModel.clear();
        if (forAgents) {
            for (Agent a : manager.getAgents()) {
                listModel.addElement(a);
            }
        } else {
            for (Client c : manager.getClients()) {
                listModel.addElement(c);
            }
        }
    }

    private void clearFields() {
        nameField.setText("");
        phoneField.setText("");
        list.clearSelection();
    }

    private void fillFieldsFromSelection() {
        Person selected = list.getSelectedValue();
        if (selected != null) {
            nameField.setText(selected.getFullName());
            phoneField.setText(selected.getPhoneNumber());
        }
    }

    private void addPerson() {
        String name = nameField.getText().strip();
        String phone = phoneField.getText().strip();
        try {
            DataStorage.checkText("ПІБ", name);
            if (forAgents) {
                manager.createAgent(name, phone);
            } else {
                manager.createClient(name, phone);
            }
            owner.dataChanged();
            clearFields();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editPerson() {
        Person selected = list.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Виберіть у списку запис, який потрібно змінити",
                    "Помилка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String name = nameField.getText().strip();
        String phone = phoneField.getText().strip();
        try {
            DataStorage.checkText("ПІБ", name);
            if (forAgents) {
                manager.updateAgent((Agent) selected, name, phone);
            } else {
                manager.updateClient((Client) selected, name, phone);
            }
            owner.dataChanged();
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
        }

    }

    private void deletePerson() {
        Person selected = list.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Виберіть у списку запис, який потрібно видалити",
                    "Помилка", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int answer = JOptionPane.showConfirmDialog(this,
                "Видалити запис?\n" + selected, "Підтвердження", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            if (forAgents) {
                manager.removeAgent((Agent) selected);
            } else {
                manager.removeClient((Client) selected);
            }
            owner.dataChanged();
            clearFields();
        } catch (IllegalStateException e) {
            // Є поліси, які посилаються на цей запис
            JOptionPane.showMessageDialog(this, e.getMessage(), "Видалення неможливе",
                    JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Помилка", JOptionPane.ERROR_MESSAGE);
        }
    }
}
